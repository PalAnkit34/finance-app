package com.finfree.app.presentation.screens.security

import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finfree.app.presentation.theme.*
import kotlinx.coroutines.delay

/**
 * PIN Setup Screen — User creates a 4-digit PIN and confirms it.
 * Two phases: Enter PIN → Confirm PIN.
 */
@Composable
fun PinSetupScreen(
    onBack: () -> Unit = {},
    onPinCreated: (pin: String) -> Unit = {}
) {
    var phase by remember { mutableStateOf(PinPhase.CREATE) }
    var firstPin by remember { mutableStateOf("") }
    var currentPin by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isShaking by remember { mutableStateOf(false) }

    val title = when (phase) {
        PinPhase.CREATE -> "Create your PIN"
        PinPhase.CONFIRM -> "Confirm your PIN"
    }
    val subtitle = when (phase) {
        PinPhase.CREATE -> "Choose a 4-digit PIN to secure your app"
        PinPhase.CONFIRM -> "Enter the same PIN again to confirm"
    }

    LaunchedEffect(currentPin) {
        if (currentPin.length == 4) {
            delay(200) // brief visual feedback
            when (phase) {
                PinPhase.CREATE -> {
                    firstPin = currentPin
                    currentPin = ""
                    phase = PinPhase.CONFIRM
                    errorMessage = null
                }
                PinPhase.CONFIRM -> {
                    if (currentPin == firstPin) {
                        onPinCreated(currentPin)
                    } else {
                        errorMessage = "PINs don't match. Try again."
                        isShaking = true
                        delay(400)
                        isShaking = false
                        currentPin = ""
                        phase = PinPhase.CREATE
                        firstPin = ""
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(DarkBackground, DarkSurface)))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
            }
            Text("Security Setup", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }

        Spacer(modifier = Modifier.weight(0.5f))

        // Lock icon
        Text("🔒", fontSize = 48.sp)
        Spacer(modifier = Modifier.height(16.dp))

        Text(title, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(modifier = Modifier.height(8.dp))
        Text(subtitle, fontSize = 14.sp, color = TextSecondary, textAlign = TextAlign.Center)

        Spacer(modifier = Modifier.height(32.dp))

        // PIN dots
        PinDots(length = currentPin.length)

        // Error message
        if (errorMessage != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(errorMessage!!, color = StatusError, fontSize = 13.sp)
        }

        Spacer(modifier = Modifier.weight(1f))

        // Number pad
        NumberPad(
            onDigit = { digit ->
                if (currentPin.length < 4) {
                    currentPin += digit
                    errorMessage = null
                }
            },
            onDelete = {
                if (currentPin.isNotEmpty()) {
                    currentPin = currentPin.dropLast(1)
                }
            }
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}

/**
 * App Lock Screen — Shown every time the app opens.
 * User enters PIN or uses biometric to unlock.
 */
@Composable
fun AppLockScreen(
    onPinVerified: () -> Unit = {},
    onVerifyPin: suspend (String) -> Boolean = { false },
    biometricEnabled: Boolean = false,
    onBiometricRequest: () -> Unit = {}
) {
    var currentPin by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var attempts by remember { mutableIntStateOf(0) }

    // Auto-trigger biometric on launch
    LaunchedEffect(biometricEnabled) {
        if (biometricEnabled) {
            onBiometricRequest()
        }
    }

    LaunchedEffect(currentPin) {
        if (currentPin.length == 4) {
            delay(200)
            val isValid = onVerifyPin(currentPin)
            if (isValid) {
                onPinVerified()
            } else {
                attempts++
                errorMessage = if (attempts >= 5)
                    "Too many attempts. Please wait."
                else
                    "Incorrect PIN. Try again."
                currentPin = ""
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(DarkBackground, DarkSurface)))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.weight(0.5f))

        // App logo / lock icon
        Text("🔐", fontSize = 56.sp)
        Spacer(modifier = Modifier.height(16.dp))
        Text("FinFree", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = EmeraldPrimary)
        Spacer(modifier = Modifier.height(8.dp))
        Text("Enter your PIN to unlock", fontSize = 15.sp, color = TextSecondary)

        Spacer(modifier = Modifier.height(32.dp))

        // PIN dots
        PinDots(length = currentPin.length)

        // Error
        if (errorMessage != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(errorMessage!!, color = StatusError, fontSize = 13.sp)
        }

        Spacer(modifier = Modifier.weight(1f))

        // Number pad
        NumberPad(
            onDigit = { digit ->
                if (currentPin.length < 4 && attempts < 5) {
                    currentPin += digit
                    errorMessage = null
                }
            },
            onDelete = {
                if (currentPin.isNotEmpty()) {
                    currentPin = currentPin.dropLast(1)
                }
            }
        )

        // Biometric button
        if (biometricEnabled) {
            Spacer(modifier = Modifier.height(12.dp))
            TextButton(onClick = onBiometricRequest) {
                Text("Use Fingerprint 👆", color = EmeraldPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

// ===== SHARED COMPONENTS =====

@Composable
private fun PinDots(length: Int) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(4) { index ->
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .then(
                        if (index < length)
                            Modifier.background(EmeraldPrimary)
                        else
                            Modifier.border(2.dp, TextSecondary.copy(alpha = 0.5f), CircleShape)
                    )
            )
        }
    }
}

@Composable
private fun NumberPad(
    onDigit: (String) -> Unit,
    onDelete: () -> Unit
) {
    val rows = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf("", "0", "⌫")
    )

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        rows.forEach { row ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                row.forEach { key ->
                    if (key.isEmpty()) {
                        Spacer(modifier = Modifier.size(72.dp))
                    } else if (key == "⌫") {
                        Surface(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .clickable { onDelete() },
                            shape = CircleShape,
                            color = DarkSurfaceVariant.copy(alpha = 0.4f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.AutoMirrored.Filled.Backspace,
                                    "Delete",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    } else {
                        Surface(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .clickable { onDigit(key) },
                            shape = CircleShape,
                            color = DarkSurfaceVariant.copy(alpha = 0.4f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    key,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private enum class PinPhase {
    CREATE, CONFIRM
}
