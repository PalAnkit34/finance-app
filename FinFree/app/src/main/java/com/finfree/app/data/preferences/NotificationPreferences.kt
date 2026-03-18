package com.finfree.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.notificationDataStore: DataStore<Preferences> by preferencesDataStore("notification_prefs")

/**
 * NotificationPreferences — Persists the user's notification settings.
 */
@Singleton
class NotificationPreferences @Inject constructor(
    private val context: Context
) {
    companion object {
        private val PUSH_NOTIFS_KEY = booleanPreferencesKey("push_notifications")
        private val BILL_REMINDERS_KEY = booleanPreferencesKey("bill_reminders")
        private val DAILY_TIP_KEY = booleanPreferencesKey("daily_tip")
    }

    val pushNotificationsEnabled: Flow<Boolean> = context.notificationDataStore.data.map { prefs ->
        prefs[PUSH_NOTIFS_KEY] ?: true // Default true
    }
    
    val billRemindersEnabled: Flow<Boolean> = context.notificationDataStore.data.map { prefs ->
        prefs[BILL_REMINDERS_KEY] ?: true // Default true
    }
    
    val dailyTipEnabled: Flow<Boolean> = context.notificationDataStore.data.map { prefs ->
        prefs[DAILY_TIP_KEY] ?: true // Default true
    }

    suspend fun setPushNotificationsEnabled(enabled: Boolean) {
        context.notificationDataStore.edit { prefs ->
            prefs[PUSH_NOTIFS_KEY] = enabled
        }
    }
    
    suspend fun setBillRemindersEnabled(enabled: Boolean) {
        context.notificationDataStore.edit { prefs ->
            prefs[BILL_REMINDERS_KEY] = enabled
        }
    }
    
    suspend fun setDailyTipEnabled(enabled: Boolean) {
        context.notificationDataStore.edit { prefs ->
            prefs[DAILY_TIP_KEY] = enabled
        }
    }
}
