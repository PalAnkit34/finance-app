package com.finfree.app

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.fragment.app.FragmentActivity
import androidx.activity.compose.setContent
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.finfree.app.data.security.SecurityPreferences
import com.finfree.app.presentation.navigation.AppNavGraph
import com.finfree.app.presentation.screens.security.AppLockScreen
import com.finfree.app.presentation.theme.FinFreeTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : FragmentActivity() {

    companion object {
        /** Deep link screen route from notification tap. Consumed once by AppNavGraph. */
        var pendingDeepLinkScreen: String? = null
            private set

        fun consumeDeepLink(): String? {
            val screen = pendingDeepLinkScreen
            pendingDeepLinkScreen = null
            return screen
        }
    }

    @Inject
    lateinit var securityPreferences: SecurityPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Check for deep link from notification
        handleDeepLinkIntent(intent)

        setContent {
            FinFreeTheme {
                // Check if security is enabled
                val isSecurityEnabled by securityPreferences.isSecurityEnabled
                    .collectAsState(initial = false)
                val isBiometricEnabled by securityPreferences.isBiometricEnabled
                    .collectAsState(initial = false)
                var isUnlocked by remember { mutableStateOf(false) }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (isSecurityEnabled && !isUnlocked) {
                        // Show lock screen
                        AppLockScreen(
                            onPinVerified = { isUnlocked = true },
                            onVerifyPin = { pin -> securityPreferences.verifyPin(pin) },
                            biometricEnabled = isBiometricEnabled && isBiometricAvailable(),
                            onBiometricRequest = {
                                showBiometricPrompt { isUnlocked = true }
                            }
                        )
                    } else {
                        AppNavGraph(
                            deepLinkScreen = consumeDeepLink()
                        )
                    }
                }
            }
        }
    }

    /**
     * Check if device supports biometric authentication.
     */
    private fun isBiometricAvailable(): Boolean {
        val biometricManager = BiometricManager.from(this)
        return biometricManager.canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_STRONG or
                    BiometricManager.Authenticators.BIOMETRIC_WEAK
        ) == BiometricManager.BIOMETRIC_SUCCESS
    }

    /**
     * Show the system biometric prompt (fingerprint / face).
     */
    private fun showBiometricPrompt(onSuccess: () -> Unit) {
        val executor = ContextCompat.getMainExecutor(this)

        val biometricPrompt = BiometricPrompt(
            this,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    onSuccess()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    // User can still use PIN
                }

                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                    Toast.makeText(this@MainActivity, "Fingerprint not recognized", Toast.LENGTH_SHORT).show()
                }
            }
        )

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Unlock FinFree")
            .setSubtitle("Use your fingerprint to unlock")
            .setNegativeButtonText("Use PIN instead")
            .build()

        biometricPrompt.authenticate(promptInfo)
    }

    /**
     * Handle deep link from notification tap.
     * Reads "deep_link_screen" extra and stores for navigation.
     */
    private fun handleDeepLinkIntent(intent: Intent?) {
        val screen = intent?.getStringExtra("deep_link_screen")
        if (!screen.isNullOrEmpty()) {
            pendingDeepLinkScreen = screen
        }
    }

    /**
     * Handle when app is already open and a new notification is tapped.
     */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleDeepLinkIntent(intent)
    }
}
