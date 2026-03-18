package com.finfree.app.presentation.screens.auth

import android.app.Activity
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finfree.app.data.auth.FirebaseAuthHelper
import com.finfree.app.data.auth.FirebasePhoneAuthService
import com.finfree.app.presentation.theme.*
import com.google.android.gms.auth.api.identity.GetPhoneNumberHintIntentRequest
import com.google.android.gms.auth.api.identity.Identity
import kotlinx.coroutines.launch

enum class AuthMethod { PHONE, EMAIL }
enum class EmailMode { SIGN_IN, SIGN_UP }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    onNavigateBack: () -> Unit = {},
    onLoginSuccess: () -> Unit = {},
    onNavigateToOtp: (String, String) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val firebaseAuth = remember { FirebaseAuthHelper() }
    val firebasePhoneAuth = remember { FirebasePhoneAuthService() }

    var authMethod by remember { mutableStateOf(AuthMethod.PHONE) }
    var emailMode by remember { mutableStateOf(EmailMode.SIGN_IN) }
    var phoneNumber by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // ─── Google Sign-In launcher ─────────────────────────────────────
    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            scope.launch {
                isLoading = true
                val authResult = firebaseAuth.handleGoogleSignInResult(result.data)
                authResult.fold(
                    onSuccess = {
                        isLoading = false
                        Toast.makeText(context, "Welcome, ${it.displayName}!", Toast.LENGTH_SHORT).show()
                        onLoginSuccess()
                    },
                    onFailure = {
                        isLoading = false
                        errorMessage = it.message ?: "Google Sign-In failed"
                        Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
                    }
                )
            }
        } else {
            isLoading = false
            errorMessage = "Google Sign-In was cancelled"
        }
    }

    // ─── Phone Number Hint API launcher (Google Identity Services) ───
    val phoneNumberHintLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            try {
                val selectedNumber = Identity.getSignInClient(context)
                    .getPhoneNumberFromIntent(result.data)
                // Strip country code (+91) to match our 10-digit input format
                phoneNumber = selectedNumber
                    .removePrefix("+91")
                    .removePrefix("91")
                    .take(10)
                Log.d("LoginScreen", "Phone number hint selected: $selectedNumber → $phoneNumber")
            } catch (e: Exception) {
                Log.e("LoginScreen", "Failed to get phone number from hint", e)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DarkBackground, DarkSurface)
                )
            )
            .padding(24.dp)
    ) {
        // Top bar
        IconButton(onClick = onNavigateBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = Color.White
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Welcome Back!",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Login to continue tracking your finances",
            fontSize = 16.sp,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Auth method toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AuthMethodChip(
                label = "Phone",
                selected = authMethod == AuthMethod.PHONE,
                onClick = { authMethod = AuthMethod.PHONE; errorMessage = null },
                modifier = Modifier.weight(1f)
            )
            AuthMethodChip(
                label = "Email",
                selected = authMethod == AuthMethod.EMAIL,
                onClick = { authMethod = AuthMethod.EMAIL; errorMessage = null },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        when (authMethod) {
            AuthMethod.PHONE -> {
                OutlinedTextField(
                    value = phoneNumber,
                    onValueChange = { if (it.length <= 10) phoneNumber = it },
                    label = { Text("Phone Number") },
                    placeholder = { Text("Enter 10-digit number") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    leadingIcon = {
                        Text(
                            text = "+91",
                            color = EmeraldPrimary,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(start = 12.dp)
                        )
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EmeraldPrimary,
                        unfocusedBorderColor = DarkSurfaceVariant,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        cursorColor = EmeraldPrimary,
                        focusedLabelColor = EmeraldPrimary,
                        unfocusedLabelColor = TextSecondary
                    )
                )

                // ─── Phone Number Hint button (auto-fill from device) ───
                Spacer(modifier = Modifier.height(12.dp))
                TextButton(
                    onClick = {
                        val request = GetPhoneNumberHintIntentRequest.builder().build()
                        Identity.getSignInClient(context)
                            .getPhoneNumberHintIntent(request)
                            .addOnSuccessListener { pendingIntent ->
                                phoneNumberHintLauncher.launch(
                                    IntentSenderRequest.Builder(pendingIntent.intentSender).build()
                                )
                            }
                            .addOnFailureListener { e ->
                                Log.e("LoginScreen", "Phone Number Hint failed", e)
                                // Silently fail — user can still type manually
                            }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.PhoneAndroid,
                        contentDescription = null,
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Use number from this device",
                        color = EmeraldPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                }
            }
            AuthMethod.EMAIL -> {
                // Sign In / Sign Up toggle for email
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AuthMethodChip(
                        label = "Sign In",
                        selected = emailMode == EmailMode.SIGN_IN,
                        onClick = { emailMode = EmailMode.SIGN_IN; errorMessage = null },
                        modifier = Modifier.weight(1f)
                    )
                    AuthMethodChip(
                        label = "Sign Up",
                        selected = emailMode == EmailMode.SIGN_UP,
                        onClick = { emailMode = EmailMode.SIGN_UP; errorMessage = null },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    placeholder = { Text("yourname@email.com") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EmeraldPrimary,
                        unfocusedBorderColor = DarkSurfaceVariant,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        cursorColor = EmeraldPrimary,
                        focusedLabelColor = EmeraldPrimary,
                        unfocusedLabelColor = TextSecondary
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    placeholder = { Text(if (emailMode == EmailMode.SIGN_UP) "Min 6 characters" else "Enter password") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EmeraldPrimary,
                        unfocusedBorderColor = DarkSurfaceVariant,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        cursorColor = EmeraldPrimary,
                        focusedLabelColor = EmeraldPrimary,
                        unfocusedLabelColor = TextSecondary
                    )
                )
            }
        }

        // Error message
        if (errorMessage != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = errorMessage!!,
                color = StatusError,
                fontSize = 13.sp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Login / Send OTP button
        Button(
            onClick = {
                errorMessage = null
                when (authMethod) {
                    AuthMethod.PHONE -> {
                        if (phoneNumber.length != 10) {
                            errorMessage = "Please enter a valid 10-digit phone number"
                            return@Button
                        }
                        isLoading = true
                        val fullPhone = "+91$phoneNumber"
                        firebasePhoneAuth.startVerification(
                            phoneNumber = fullPhone,
                            activity = context as Activity,
                            onCodeSent = { verificationId ->
                                isLoading = false
                                onNavigateToOtp(phoneNumber, verificationId)
                            },
                            onVerificationCompleted = {
                                isLoading = false
                                Toast.makeText(context, "Phone verified automatically! ✅", Toast.LENGTH_SHORT).show()
                                onLoginSuccess()
                            },
                            onVerificationFailed = { msg ->
                                isLoading = false
                                errorMessage = msg
                                Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                            }
                        )
                    }
                    AuthMethod.EMAIL -> {
                        // Validate email format
                        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                            errorMessage = "Please enter a valid email address"
                            return@Button
                        }
                        // Validate password length
                        if (password.length < 6) {
                            errorMessage = "Password must be at least 6 characters"
                            return@Button
                        }
                        isLoading = true
                        scope.launch {
                            val result = when (emailMode) {
                                EmailMode.SIGN_IN -> firebaseAuth.signInWithEmail(email, password)
                                EmailMode.SIGN_UP -> firebaseAuth.signUpWithEmail(email, password)
                            }
                            result.fold(
                                onSuccess = {
                                    isLoading = false
                                    val msg = if (emailMode == EmailMode.SIGN_UP) "Account created!" else "Welcome!"
                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                    onLoginSuccess()
                                },
                                onFailure = {
                                    isLoading = false
                                    errorMessage = it.message ?: "Authentication failed"
                                    Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
                                }
                            )
                        }
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
            enabled = when (authMethod) {
                AuthMethod.PHONE -> phoneNumber.length == 10
                AuthMethod.EMAIL -> email.isNotEmpty() && password.isNotEmpty()
            } && !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = when (authMethod) {
                        AuthMethod.PHONE -> "Send OTP"
                        AuthMethod.EMAIL -> if (emailMode == EmailMode.SIGN_UP) "Sign Up" else "Sign In"
                    },
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Divider
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HorizontalDivider(
                modifier = Modifier.weight(1f),
                color = DarkSurfaceVariant
            )
            Text(
                text = "  or continue with  ",
                color = TextSecondary,
                fontSize = 13.sp
            )
            HorizontalDivider(
                modifier = Modifier.weight(1f),
                color = DarkSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Google Sign-In button
        OutlinedButton(
            onClick = {
                isLoading = true
                errorMessage = null
                val signInIntent = firebaseAuth.getSignInIntent(context)
                googleSignInLauncher.launch(signInIntent)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, DarkSurfaceVariant),
            enabled = !isLoading
        ) {
            Text(text = "🔵  Continue with Google", color = Color.White, fontSize = 16.sp)
        }
    }
}

@Composable
fun AuthMethodChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(44.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        color = if (selected) EmeraldPrimary.copy(alpha = 0.15f) else Color.Transparent,
        border = if (selected)
            androidx.compose.foundation.BorderStroke(1.5.dp, EmeraldPrimary)
        else
            androidx.compose.foundation.BorderStroke(1.dp, DarkSurfaceVariant)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                color = if (selected) EmeraldPrimary else TextSecondary,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                fontSize = 15.sp
            )
        }
    }
}
