package com.finfree.app.data.sync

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

/**
 * DataStore for cloud sync preferences.
 *
 * DEFAULT: Cloud sync OFF — data saved locally in Room only.
 * When user enables "Save data in account" in Profile → also syncs to Supabase.
 */
private val Context.syncDataStore: DataStore<Preferences> by preferencesDataStore(name = "sync_prefs")

@Singleton
class SyncPreferences @Inject constructor(
    private val context: Context
) {
    companion object {
        private val CLOUD_SYNC_ENABLED = booleanPreferencesKey("cloud_sync_enabled")
    }

    /** Flow: whether cloud sync is enabled. Default = false (local only). */
    val isCloudSyncEnabled: Flow<Boolean> = context.syncDataStore.data
        .map { prefs -> prefs[CLOUD_SYNC_ENABLED] ?: false }

    /** Toggle cloud sync on/off. */
    suspend fun setCloudSyncEnabled(enabled: Boolean) {
        context.syncDataStore.edit { prefs ->
            prefs[CLOUD_SYNC_ENABLED] = enabled
        }
    }
}
