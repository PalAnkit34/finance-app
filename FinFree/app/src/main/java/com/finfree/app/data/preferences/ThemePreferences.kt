package com.finfree.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.themeDataStore: DataStore<Preferences> by preferencesDataStore("theme_prefs")

/**
 * ThemePreferences — Persists the selected app theme (Emerald, Rose, Ocean, Monochrome).
 */
@Singleton
class ThemePreferences @Inject constructor(
    private val context: Context
) {
    companion object {
        private val THEME_KEY = stringPreferencesKey("selected_theme")
    }

    val selectedTheme: Flow<String> = context.themeDataStore.data.map { prefs ->
        prefs[THEME_KEY] ?: "emerald" // Default theme
    }

    suspend fun setTheme(theme: String) {
        context.themeDataStore.edit { prefs ->
            prefs[THEME_KEY] = theme
        }
    }
}
