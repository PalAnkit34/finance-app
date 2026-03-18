package com.finfree.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

private val Context.familyDataStore: DataStore<Preferences> by preferencesDataStore(name = "family_prefs")

/**
 * FamilyPreferences — Manages family and user identity preferences.
 *
 * Keys:
 *  - USER_TYPE       : "individual" or "family"
 *  - FAMILY_ID       : UUID for the family group
 *  - USER_UNIQUE_CODE: Fixed 8-char alphanumeric code unique to this user.
 *                      Generated ONCE on first access, never changes.
 *                      Shown on Profile screen so others can invite this user.
 */
@Singleton
class FamilyPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private val USER_TYPE_KEY        = stringPreferencesKey("user_type")
        private val FAMILY_ID_KEY        = stringPreferencesKey("family_id")
        private val USER_UNIQUE_CODE_KEY = stringPreferencesKey("user_unique_code")
        private val USER_PHONE_KEY       = stringPreferencesKey("user_phone")
        private val USER_NAME_KEY        = stringPreferencesKey("user_name")
        private val USER_AVATAR_KEY      = stringPreferencesKey("user_avatar")  // avatar icon key
        private val USER_AVATAR_URI_KEY  = stringPreferencesKey("user_avatar_uri") // gallery photo URI

        private val ALLOWED_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789" // no 0/O/1/I ambiguity
    }

    // --- User Type ---

    val userTypeFlow: Flow<String> = context.familyDataStore.data
        .map { prefs -> prefs[USER_TYPE_KEY] ?: "individual" }

    suspend fun setUserType(type: String) {   // "individual" | "family"
        context.familyDataStore.edit { it[USER_TYPE_KEY] = type }
    }

    // --- Family ID ---

    val familyIdFlow: Flow<String> = context.familyDataStore.data
        .map { prefs -> prefs[FAMILY_ID_KEY] ?: "" }

    suspend fun ensureFamilyId(): String {
        var id = ""
        context.familyDataStore.edit { prefs ->
            id = prefs[FAMILY_ID_KEY] ?: run {
                val newId = UUID.randomUUID().toString()
                prefs[FAMILY_ID_KEY] = newId
                newId
            }
        }
        return id
    }

    // --- User Unique Code (fixed, permanent) ---

    val userUniqueCodeFlow: Flow<String> = context.familyDataStore.data
        .map { prefs -> prefs[USER_UNIQUE_CODE_KEY] ?: "" }

    /**
     * Returns the user's fixed unique code.
     * Generates and persists it on first call; subsequent calls return the same value.
     * Format: "FINFXXXX" (8 chars, uppercase, no ambiguous chars)
     */
    suspend fun getUserUniqueCode(): String {
        var code = ""
        context.familyDataStore.edit { prefs ->
            code = prefs[USER_UNIQUE_CODE_KEY] ?: run {
                val generated = "FINF" + (1..4).map { ALLOWED_CHARS.random() }.joinToString("")
                prefs[USER_UNIQUE_CODE_KEY] = generated
                generated
            }
        }
        return code
    }

    // --- User Phone (saved after login for FCM lookup) ---

    val userPhoneFlow: Flow<String> = context.familyDataStore.data
        .map { prefs -> prefs[USER_PHONE_KEY] ?: "" }

    suspend fun setUserPhone(phone: String) {
        context.familyDataStore.edit { it[USER_PHONE_KEY] = phone }
    }

    // --- User Name (set during onboarding) ---

    val userNameFlow: Flow<String> = context.familyDataStore.data
        .map { prefs -> prefs[USER_NAME_KEY] ?: "" }

    suspend fun setUserName(name: String) {
        context.familyDataStore.edit { it[USER_NAME_KEY] = name }
    }

    // --- User Avatar Icon Key (set during onboarding) ---

    val userAvatarFlow: Flow<String> = context.familyDataStore.data
        .map { prefs -> prefs[USER_AVATAR_KEY] ?: "person" }

    suspend fun setUserAvatar(avatarKey: String) {
        context.familyDataStore.edit { it[USER_AVATAR_KEY] = avatarKey }
    }

    // --- User Avatar Photo URI (gallery-picked image) ---

    val userAvatarUriFlow: Flow<String> = context.familyDataStore.data
        .map { prefs -> prefs[USER_AVATAR_URI_KEY] ?: "" }

    suspend fun setUserAvatarUri(uriString: String) {
        context.familyDataStore.edit { it[USER_AVATAR_URI_KEY] = uriString }
    }
}
