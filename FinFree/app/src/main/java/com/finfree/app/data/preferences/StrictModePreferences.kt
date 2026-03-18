package com.finfree.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.strictModeDataStore: DataStore<Preferences> by preferencesDataStore(name = "strict_mode_prefs")

/**
 * DataStore-based preferences for quick Strict Mode reads in services.
 * This mirrors the Room entity for fast access without DB queries in the overlay service.
 */
class StrictModePreferences(private val context: Context) {

    companion object {
        private val KEY_ENABLED = booleanPreferencesKey("strict_mode_enabled")
        private val KEY_LIVES = intPreferencesKey("strict_mode_lives")
        private val KEY_THRESHOLD = intPreferencesKey("strict_mode_threshold")
        private val KEY_UNBLOCK_UNTIL = longPreferencesKey("strict_mode_unblock_until")
        private val KEY_USER_GOAL = stringPreferencesKey("user_goal") // "follow_budget" or "strict_mode"
    }

    val isEnabled: Flow<Boolean> = context.strictModeDataStore.data.map { it[KEY_ENABLED] ?: false }
    val livesRemaining: Flow<Int> = context.strictModeDataStore.data.map { it[KEY_LIVES] ?: 3 }
    val threshold: Flow<Int> = context.strictModeDataStore.data.map { it[KEY_THRESHOLD] ?: 80 }
    val unblockUntil: Flow<Long> = context.strictModeDataStore.data.map { it[KEY_UNBLOCK_UNTIL] ?: 0L }
    val userGoal: Flow<String> = context.strictModeDataStore.data.map { it[KEY_USER_GOAL] ?: "follow_budget" }

    suspend fun setEnabled(enabled: Boolean) {
        context.strictModeDataStore.edit { it[KEY_ENABLED] = enabled }
    }

    suspend fun setLives(lives: Int) {
        context.strictModeDataStore.edit { it[KEY_LIVES] = lives }
    }

    suspend fun setThreshold(threshold: Int) {
        context.strictModeDataStore.edit { it[KEY_THRESHOLD] = threshold }
    }

    suspend fun setUnblockUntil(until: Long) {
        context.strictModeDataStore.edit { it[KEY_UNBLOCK_UNTIL] = until }
    }

    suspend fun setUserGoal(goal: String) {
        context.strictModeDataStore.edit { it[KEY_USER_GOAL] = goal }
    }

    suspend fun useOneLife() {
        context.strictModeDataStore.edit { prefs ->
            val current = prefs[KEY_LIVES] ?: 3
            if (current > 0) prefs[KEY_LIVES] = current - 1
        }
    }

    suspend fun resetLives() {
        context.strictModeDataStore.edit { it[KEY_LIVES] = 3 }
    }
}
