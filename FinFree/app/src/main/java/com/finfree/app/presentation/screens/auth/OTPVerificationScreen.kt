package com.finfree.app.presentation.screens.auth

import android.content.IntentFilter
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.finfree.app.data.auth.FirebasePhoneAuthService
import com.finfree.app.data.auth.SmsBroadcastReceiverOtp
import com.finfree.app.presentation.theme.*
import com.google.android.gms.auth.api.phone.SmsRetriever
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun OTPVerificationScreen(
    phoneNumber: String = "",
    verificationId: String = "",
    onBack: () -> Unit = {},
    onVerifySuccess: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val firebasePhoneAuth = remember { FirebasePhoneAuthService() }

    var otpValue by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var resendTimer by remember { mutableIntStateOf(30) }
    var canResend by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val focusRequester = remember { FocusRequester() }

    // Track current verificationId (may change on resend)
    var currentVerificationId by remember { mutableStateOf(verificationId) }

    // Handle phone number that may already include +91 prefix
    val fullPhone = if (phoneNumber.startsWith("+")) phoneNumber else "+91$phoneNumber"

    // ─── SMS Retriever API — auto-read OTP (Primary method) ──────────
    val smsReceiver = remember { SmsBroadcastReceiverOtp() }

    // SMS User Consent API — fallback for Android 12+ / when hash mismatch
    val userConsentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val smsText = result.data?.getStringExtra(SmsRetriever.EXTRA_SMS_MESSAGE)
        if (smsText != null) {
            val otp = Regex("\\d{6}").find(smsText)?.value
            if (otp != null) {
                Log.d("OTPScreen", "User Consent OTP: $otp")
                otpValue = otp
                scope.launch {
                    isLoading = true
                    val result2 = firebasePhoneAuth.verifyCode(currentVerificationId, otp)
                    result2.fold(
                        onSuccess = { isLoading = false; onVerifySuccess() },
                        onFailure = { isLoading = false; errorMessage = it.message }
                    )
                }
            }
        }
    }

    DisposableEffect(Unit) {
        val client = SmsRetriever.getClient(context)

        // Primary: SmsRetriever (works with Firebase app hash, no user interaction)
        client.startSmsRetriever()
            .addOnSuccessListener { Log.d("OTPScreen", "SMS Retriever started") }
            .addOnFailureListener { Log.e("OTPScreen", "SMS Retriever failed", it) }

        // Fallback: User Consent API (shows system dialog, no hash needed)
        client.startSmsUserConsent(null)
            .addOnSuccessListener { Log.d("OTPScreen", "SMS User Consent started") }
            .addOnFailureListener { Log.w("OTPScreen", "SMS User Consent failed", it) }

        // Set callback — auto-fill OTP when SMS is intercepted via SmsRetriever
        smsReceiver.onOtpReceived = { otp ->
            Log.d("OTPScreen", "Auto-received OTP: $otp")
            otpValue = otp

            // Auto-verify immediately after receiving OTP
            scope.launch {
                isLoading = true
                val result = firebasePhoneAuth.verifyCode(currentVerificationId, otp)
                result.fold(
                    onSuccess = {
                        isLoading = false
                        Toast.makeText(context, "Phone verified automatically! ✅", Toast.LENGTH_SHORT).show()
                        onVerifySuccess()
                    },
                    onFailure = {
                        isLoading = false
                        errorMessage = it.message ?: "Auto-verification failed"
                    }
                )
            }
        }

        // SmsRetriever.SMS_RETRIEVED_ACTION handles BOTH intents on Android 12+
        // Register with RECEIVER_EXPORTED so system can deliver it
        val filter = IntentFilter().apply {
            addAction(SmsRetriever.SMS_RETRIEVED_ACTION)
        }
        ContextCompat.registerReceiver(
            context,
            smsReceiver,
            filter,
            ContextCompat.RECEIVER_EXPORTED
        )

        // Also register a second receiver for User Consent broadcast (consent dialog result)
        val userConsentReceiver = object : android.content.BroadcastReceiver() {
            override fun onReceive(ctx: android.content.Context, intent: android.content.Intent) {
                if (SmsRetriever.SMS_RETRIEVED_ACTION == intent.action) {
                    val extras = intent.extras ?: return
                    val smsStatus = extras.get(SmsRetriever.EXTRA_STATUS)
                            as? com.google.android.gms.common.api.Status ?: return
                    if (smsStatus.statusCode == com.google.android.gms.common.api.CommonStatusCodes.SUCCESS) {
                        val consentIntent = extras.getParcelable<android.content.Intent>(SmsRetriever.EXTRA_CONSENT_INTENT)
                        consentIntent?.let { userConsentLauncher.launch(it) }
                    }
                }
            }
        }
        val consentFilter = IntentFilter(SmsRetriever.SMS_RETRIEVED_ACTION)
        ContextCompat.registerReceiver(
            context, userConsentReceiver, consentFilter, ContextCompat.RECEIVER_EXPORTED
        )

        onDispose {
            try { context.unregisterReceiver(smsReceiver) } catch (e: Exception) {}
            try { context.unregisterReceiver(userConsentReceiver) } catch (e: Exception) {}
        }
    }

    // Countdown timer
    LaunchedEffect(resendTimer) {
        if (resendTimer > 0) {
            delay(1000)
            resendTimer--
        } else {
            canResend = true
        }
    }

    // Auto-focus
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(DarkBackground, DarkSurface)))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top bar
        Row(modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Verify Your Number",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Enter the 6-digit code sent to\n$fullPhone",
            fontSize = 16.sp,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )

        // Auto-fill hint text
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "⚡ OTP will be detected automatically",
            fontSize = 12.sp,
            color = EmeraldPrimary.copy(alpha = 0.7f),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        // OTP Boxes
        BasicTextField(
            value = TextFieldValue(otpValue, TextRange(otpValue.length)),
            onValueChange = {
                if (it.text.length <= 6 && it.text.all { c -> c.isDigit() }) {
                    otpValue = it.text
                    errorMessage = null
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.focusRequester(focusRequester)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(6) { index ->
                    val char = otpValue.getOrNull(index)?.toString() ?: ""
                    val isFocused = otpValue.length == index

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(DarkSurfaceVariant.copy(alpha = 0.5f))
                            .border(
                                width = if (isFocused) 2.dp else 1.dp,
                                color = if (errorMessage != null) StatusError
                                else if (isFocused) EmeraldPrimary
                                else if (char.isNotEmpty()) EmeraldPrimary.copy(alpha = 0.5f)
                                else DarkSurfaceVariant,
                                shape = RoundedCornerShape(12.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = char,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Error message
        if (errorMessage != null) {
            Text(
                text = errorMessage!!,
                color = StatusError,
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        // Resend timer
        if (canResend) {
            TextButton(onClick = {
                canResend = false
                resendTimer = 30
                errorMessage = null

                // Restart SMS Retriever for the new OTP
                SmsRetriever.getClient(context).startSmsRetriever()

                // Resend OTP via Firebase
                firebasePhoneAuth.startVerification(
                    phoneNumber = fullPhone,
                    activity = context as android.app.Activity,
                    onCodeSent = { newVerificationId ->
                        currentVerificationId = newVerificationId
                        Toast.makeText(context, "OTP resent!", Toast.LENGTH_SHORT).show()
                    },
                    onVerificationCompleted = {
                        Toast.makeText(context, "Phone verified automatically! ✅", Toast.LENGTH_SHORT).show()
                        onVerifySuccess()
                    },
                    onVerificationFailed = { msg ->
                        errorMessage = "Failed to resend: $msg"
                    },
                    isResend = true
                )
            }) {
                Text("Resend OTP", color = EmeraldPrimary, fontWeight = FontWeight.SemiBold)
            }
        } else {
            Text(
                text = "Resend code in ${resendTimer}s",
                color = TextSecondary,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        // Verify button
        Button(
            onClick = {
                isLoading = true
                errorMessage = null
                scope.launch {
                    val result = firebasePhoneAuth.verifyCode(currentVerificationId, otpValue)
                    result.fold(
                        onSuccess = {
                            isLoading = false
                            Toast.makeText(context, "Phone verified! ✅", Toast.LENGTH_SHORT).show()
                            onVerifySuccess()
                        },
                        onFailure = {
                            isLoading = false
                            errorMessage = it.message ?: "Verification failed"
                            Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
                        }
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
            enabled = otpValue.length == 6 && !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Text("Verify", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
