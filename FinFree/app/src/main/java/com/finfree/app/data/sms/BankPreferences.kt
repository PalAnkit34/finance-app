package com.finfree.app.data.sms

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Extension property to create a singleton DataStore instance on Context.
 * File stored at: /data/data/com.finfree.app/files/datastore/bank_prefs.preferences_pb
 */
private val Context.bankDataStore: DataStore<Preferences> by preferencesDataStore(name = "bank_prefs")

/**
 * BankPreferences — Jetpack DataStore wrapper for persisting the user's
 * selected bank, its sender IDs, and initial balance.
 *
 * Usage:
 *   - Call [saveSelectedBank] when the user picks a bank from the UI.
 *   - Call [saveSelectedBankSenderIds] to store the bank's sender IDs for matching.
 *   - Observe [selectedBank] / [selectedBankSenderIds] for reactive updates.
 *   - The [BankNotificationListener] reads sender IDs to filter incoming notifications.
 */
@Singleton
class BankPreferences @Inject constructor(
    private val context: Context
) {
    companion object {
        private val SELECTED_BANK_KEY = stringPreferencesKey("selected_bank")
        private val INITIAL_BALANCE_KEY = doublePreferencesKey("initial_balance")
        private val SENDER_IDS_KEY = stringSetPreferencesKey("selected_bank_sender_ids")
    }

    /**
     * Flow emitting the currently selected bank name (e.g., "HDFC Bank Limited").
     * Emits null if no bank is selected yet.
     */
    val selectedBank: Flow<String?> = context.bankDataStore.data
        .map { prefs -> prefs[SELECTED_BANK_KEY] }

    /**
     * Flow emitting the initial balance set by the user.
     */
    val initialBalance: Flow<Double> = context.bankDataStore.data
        .map { prefs -> prefs[INITIAL_BALANCE_KEY] ?: 0.0 }

    /**
     * Flow emitting the sender IDs for the selected bank.
     * Used by [BankNotificationListener] to match incoming SMS notifications.
     */
    val selectedBankSenderIds: Flow<Set<String>> = context.bankDataStore.data
        .map { prefs -> prefs[SENDER_IDS_KEY] ?: emptySet() }

    /**
     * Saves the user's selected bank name to DataStore.
     * @param bankName The bank name (e.g., "HDFC Bank Limited").
     */
    suspend fun saveSelectedBank(bankName: String) {
        context.bankDataStore.edit { prefs ->
            prefs[SELECTED_BANK_KEY] = bankName
        }
    }

    /**
     * Saves the sender IDs for the selected bank.
     * @param senderIds The set of sender IDs (e.g., {"AX-HDFCBK", "AD-HDFCBK"}).
     */
    suspend fun saveSelectedBankSenderIds(senderIds: Set<String>) {
        context.bankDataStore.edit { prefs ->
            prefs[SENDER_IDS_KEY] = senderIds
        }
    }

    /**
     * Saves the user's initial bank balance.
     * @param balance The starting balance amount.
     */
    suspend fun saveInitialBalance(balance: Double) {
        context.bankDataStore.edit { prefs ->
            prefs[INITIAL_BALANCE_KEY] = balance
        }
    }

    /**
     * Clears all bank preferences (e.g., when user switches bank).
     */
    suspend fun clear() {
        context.bankDataStore.edit { prefs ->
            prefs.clear()
        }
    }
}
