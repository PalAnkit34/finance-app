package com.finfree.app.data.auth

import android.app.Activity
import android.util.Log
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Firebase Phone Auth Service — Replaces Twilio for OTP verification.
 *
 * Flow:
 * 1. Call startVerification("+91XXXXXXXXXX", activity, callback)
 *    → Firebase sends SMS automatically
 * 2. On onCodeSent: store verificationId, navigate to OTP screen
 *    On onVerificationCompleted: auto sign-in (no OTP needed)
 * 3. Call verifyCode(verificationId, userEnteredCode)
 *    → Signs in with Firebase credential
 */
@Singleton
class FirebasePhoneAuthService @Inject constructor() {

    companion object {
        private const val TAG = "FirebasePhoneAuth"
        private const val TIMEOUT_SECONDS = 60L
    }

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    // Store for resend token (used when re-sending OTP)
    private var resendToken: PhoneAuthProvider.ForceResendingToken? = null

    /**
     * Start phone number verification.
     * Firebase will send an SMS OTP to the phone number.
     *
     * @param phoneNumber Phone in E.164 format (+91XXXXXXXXXX)
     * @param activity Current activity (required for reCAPTCHA fallback)
     * @param onCodeSent Called when OTP SMS is sent → (verificationId: String)
     * @param onVerificationCompleted Called when auto-verification succeeds (skip OTP screen)
     * @param onVerificationFailed Called on error → (errorMessage: String)
     */
    fun startVerification(
        phoneNumber: String,
        activity: Activity,
        onCodeSent: (verificationId: String) -> Unit,
        onVerificationCompleted: () -> Unit,
        onVerificationFailed: (errorMessage: String) -> Unit,
        isResend: Boolean = false
    ) {
        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                // Auto-verification succeeded (SMS Retriever or instant verification)
                val smsCode = credential.smsCode
                Log.d(TAG, "onVerificationCompleted: auto-verify, smsCode=$smsCode")
                auth.signInWithCredential(credential)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            Log.d(TAG, "Auto sign-in success")
                            onVerificationCompleted()
                        } else {
                            Log.e(TAG, "Auto sign-in failed", task.exception)
                            onVerificationFailed("Auto-verification failed: ${task.exception?.message}")
                        }
                    }
            }

            override fun onVerificationFailed(e: FirebaseException) {
                Log.e(TAG, "onVerificationFailed", e)
                val msg = when {
                    e.message?.contains("quota", ignoreCase = true) == true ->
                        "SMS quota exceeded. Please try again later."
                    e.message?.contains("invalid", ignoreCase = true) == true ->
                        "Invalid phone number. Please check and try again."
                    e.message?.contains("blocked", ignoreCase = true) == true ->
                        "This phone number has been blocked due to unusual activity."
                    else -> e.message ?: "Verification failed. Please try again."
                }
                onVerificationFailed(msg)
            }

            override fun onCodeSent(
                verificationId: String,
                token: PhoneAuthProvider.ForceResendingToken
            ) {
                Log.d(TAG, "onCodeSent: verificationId=$verificationId")
                resendToken = token
                onCodeSent(verificationId)
            }
        }

        val optionsBuilder = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(phoneNumber)
            .setTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)

        // Use resend token if this is a resend
        if (isResend && resendToken != null) {
            optionsBuilder.setForceResendingToken(resendToken!!)
        }

        PhoneAuthProvider.verifyPhoneNumber(optionsBuilder.build())
    }

    /**
     * Verify the OTP code entered by user.
     * Creates a PhoneAuthCredential and signs in with Firebase.
     *
     * @param verificationId The ID received in onCodeSent callback
     * @param code The 6-digit OTP entered by user
     * @return Result.success(true) if verification succeeded
     */
    suspend fun verifyCode(verificationId: String, code: String): Result<Boolean> {
        return try {
            val credential = PhoneAuthProvider.getCredential(verificationId, code)
            val result = auth.signInWithCredential(credential).await()
            if (result.user != null) {
                Log.d(TAG, "verifyCode: sign-in success, user=${result.user?.uid}")
                Result.success(true)
            } else {
                Result.failure(Exception("Sign-in failed. Please try again."))
            }
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            Log.e(TAG, "Invalid OTP code", e)
            Result.failure(Exception("Invalid OTP code. Please check and try again."))
        } catch (e: Exception) {
            Log.e(TAG, "verifyCode error", e)
            Result.failure(Exception("Verification failed: ${e.message}"))
        }
    }
}
