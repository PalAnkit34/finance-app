package com.finfree.app.data.security

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton

private val Context.securityDataStore by preferencesDataStore(name = "security_prefs")

/**
 * SecurityPreferences — DataStore wrapper for app lock settings.
 *
 * Stores:
 * - PIN hash (SHA-256, never plain text)
 * - Biometric enabled toggle
 * - Security enabled master toggle
 */
@Singleton
class SecurityPreferences @Inject constructor(
    private val context: Context
) {
    companion object {
        private val PIN_HASH_KEY = stringPreferencesKey("pin_hash")
        private val BIOMETRIC_ENABLED_KEY = booleanPreferencesKey("biometric_enabled")
        private val SECURITY_ENABLED_KEY = booleanPreferencesKey("security_enabled")
    }

    /** Whether app lock is enabled. */
    val isSecurityEnabled: Flow<Boolean> = context.securityDataStore.data
        .map { it[SECURITY_ENABLED_KEY] ?: false }

    /** Whether biometric (fingerprint) is enabled. */
    val isBiometricEnabled: Flow<Boolean> = context.securityDataStore.data
        .map { it[BIOMETRIC_ENABLED_KEY] ?: false }

    /** Whether a PIN has been set. */
    val hasPinSet: Flow<Boolean> = context.securityDataStore.data
        .map { (it[PIN_HASH_KEY] ?: "").isNotBlank() }

    /** Save a new PIN (stored as SHA-256 hash). */
    suspend fun savePin(pin: String) {
        val hash = hashPin(pin)
        context.securityDataStore.edit { prefs ->
            prefs[PIN_HASH_KEY] = hash
            prefs[SECURITY_ENABLED_KEY] = true
        }
    }

    /** Verify entered PIN against stored hash. */
    suspend fun verifyPin(pin: String): Boolean {
        val storedHash = context.securityDataStore.data.first()[PIN_HASH_KEY] ?: return false
        return hashPin(pin) == storedHash
    }

    /** Enable/disable biometric unlock. */
    suspend fun setBiometricEnabled(enabled: Boolean) {
        context.securityDataStore.edit { prefs ->
            prefs[BIOMETRIC_ENABLED_KEY] = enabled
        }
    }

    /** Enable/disable security entirely. */
    suspend fun setSecurityEnabled(enabled: Boolean) {
        context.securityDataStore.edit { prefs ->
            prefs[SECURITY_ENABLED_KEY] = enabled
        }
    }

    /** Clear PIN and disable security. */
    suspend fun clearSecurity() {
        context.securityDataStore.edit { prefs ->
            prefs.remove(PIN_HASH_KEY)
            prefs[SECURITY_ENABLED_KEY] = false
            prefs[BIOMETRIC_ENABLED_KEY] = false
        }
    }

    /** SHA-256 hash a PIN string. */
    private fun hashPin(pin: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(pin.toByteArray())
        return hash.joinToString("") { "%02x".format(it) }
    }
}
