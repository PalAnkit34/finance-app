package com.finfree.app.data.auth

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.util.Log
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Firebase Auth helper for Google Sign-In, Email/Password, and Phone OTP.
 */
@Singleton
class FirebaseAuthHelper @Inject constructor() {

    companion object {
        private const val TAG = "FirebaseAuth"
        // Web Client ID (type 3) from google-services.json
        const val WEB_CLIENT_ID = "572347809756-n4l2npkv9s78qtm2gepk3uqoodvnf2tr.apps.googleusercontent.com"
    }

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    val currentUser: FirebaseUser? get() = auth.currentUser
    val isLoggedIn: Boolean get() = auth.currentUser != null

    // Stored verification ID from Firebase Phone Auth
    var storedVerificationId: String? = null
        private set
    var resendToken: PhoneAuthProvider.ForceResendingToken? = null
        private set

    /**
     * Build Google Sign-In client for the activity.
     */
    fun getGoogleSignInClient(context: Context): GoogleSignInClient {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(WEB_CLIENT_ID)
            .requestEmail()
            .build()
        return GoogleSignIn.getClient(context, gso)
    }

    /**
     * Get the sign-in intent to launch.
     */
    fun getSignInIntent(context: Context): Intent {
        return getGoogleSignInClient(context).signInIntent
    }

    /**
     * Handle the sign-in result from the activity.
     */
    suspend fun handleGoogleSignInResult(data: Intent?): Result<FirebaseUser> {
        return try {
            val task = GoogleSignIn.getSignedInAccountFromIntent(data)
            val account = task.getResult(ApiException::class.java)
            val idToken = account?.idToken

            if (idToken != null) {
                val credential = GoogleAuthProvider.getCredential(idToken, null)
                val authResult = auth.signInWithCredential(credential).await()
                val user = authResult.user
                if (user != null) {
                    Log.d(TAG, "Google sign-in success: ${user.email}")
                    Result.success(user)
                } else {
                    Result.failure(Exception("User is null after sign-in"))
                }
            } else {
                Result.failure(Exception("Google ID token is null"))
            }
        } catch (e: ApiException) {
            Log.e(TAG, "Google sign-in failed: ${e.statusCode}", e)
            Result.failure(Exception("Google Sign-In failed (code: ${e.statusCode})"))
        } catch (e: Exception) {
            Log.e(TAG, "Auth error", e)
            Result.failure(e)
        }
    }

    /**
     * Sign in with email and password (existing users only).
     */
    suspend fun signInWithEmail(email: String, password: String): Result<FirebaseUser> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val user = result.user
            if (user != null) {
                Log.d(TAG, "Email sign-in success: ${user.email}")
                Result.success(user)
            } else {
                Result.failure(Exception("User is null after sign-in"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Email sign-in failed", e)
            Result.failure(Exception(e.message ?: "Invalid email or password"))
        }
    }

    /**
     * Create a new account with email and password.
     */
    suspend fun signUpWithEmail(email: String, password: String): Result<FirebaseUser> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val user = result.user
            if (user != null) {
                Log.d(TAG, "Email sign-up success: ${user.email}")
                Result.success(user)
            } else {
                Result.failure(Exception("Failed to create user"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Email sign-up failed", e)
            Result.failure(Exception(e.message ?: "Sign-up failed"))
        }
    }

    // ===================== PHONE AUTH (Firebase) =====================

    /**
     * Send OTP to phone number using Firebase Phone Auth.
     * Call this from an Activity context.
     */
    fun sendPhoneOTP(
        phoneNumber: String,
        activity: Activity,
        onCodeSent: () -> Unit,
        onAutoVerified: (FirebaseUser) -> Unit,
        onError: (String) -> Unit
    ) {
        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                // Auto-verification (instant verification or auto-retrieval)
                Log.d(TAG, "Phone auto-verified")
                auth.signInWithCredential(credential)
                    .addOnSuccessListener { result ->
                        result.user?.let { onAutoVerified(it) }
                    }
                    .addOnFailureListener { e ->
                        onError(e.message ?: "Auto verification failed")
                    }
            }

            override fun onVerificationFailed(e: com.google.firebase.FirebaseException) {
                Log.e(TAG, "Phone verification failed", e)
                onError(e.message ?: "Verification failed. Please try again.")
            }

            override fun onCodeSent(
                verificationId: String,
                token: PhoneAuthProvider.ForceResendingToken
            ) {
                Log.d(TAG, "OTP code sent to $phoneNumber")
                storedVerificationId = verificationId
                resendToken = token
                onCodeSent()
            }
        }

        val optionsBuilder = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(phoneNumber)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)

        // Use resend token if available
        resendToken?.let { optionsBuilder.setForceResendingToken(it) }

        PhoneAuthProvider.verifyPhoneNumber(optionsBuilder.build())
    }

    /**
     * Verify the OTP code entered by the user.
     */
    suspend fun verifyPhoneOTP(otpCode: String): Result<FirebaseUser> {
        val verificationId = storedVerificationId
            ?: return Result.failure(Exception("No verification ID. Please request OTP first."))

        return try {
            val credential = PhoneAuthProvider.getCredential(verificationId, otpCode)
            val result = auth.signInWithCredential(credential).await()
            val user = result.user
            if (user != null) {
                Log.d(TAG, "Phone auth success: ${user.phoneNumber}")
                Result.success(user)
            } else {
                Result.failure(Exception("User is null after phone auth"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Phone OTP verification failed", e)
            Result.failure(Exception(e.message ?: "Invalid OTP code"))
        }
    }

    /**
     * Sign out.
     */
    fun signOut(context: Context) {
        auth.signOut()
        getGoogleSignInClient(context).signOut()
        storedVerificationId = null
        resendToken = null
    }
}
