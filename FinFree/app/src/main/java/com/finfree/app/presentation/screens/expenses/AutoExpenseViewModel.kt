package com.finfree.app.presentation.screens.expenses

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finfree.app.data.local.entity.BankBalanceEntity
import com.finfree.app.data.local.entity.BankTransactionEntity
import com.finfree.app.data.repository.TransactionRepository
import com.finfree.app.data.sms.BankNotificationListener
import com.finfree.app.data.sms.BankPreferences
import com.finfree.app.data.sms.BankSenderRegistry
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * UI state for the auto expense tracking dashboard.
 *
 * @property isNotificationPermissionGranted Whether notification listener is active.
 * @property selectedBankName The currently selected bank (or empty).
 * @property isSetupComplete True if a bank has been selected and balance set.
 */
data class DashboardUiState(
    val isNotificationPermissionGranted: Boolean = false,
    val selectedBankName: String = "",
    val isSetupComplete: Boolean = false
)

/**
 * AutoExpenseViewModel — MVVM ViewModel for the automated expense tracking feature.
 *
 * Provides:
 * - Bank selection and initial balance setup
 * - Real-time transaction list (via Flow → StateFlow)
 * - Real-time bank balance with totalIncome/totalExpense
 * - Dashboard UI state combining multiple data sources
 * - Notification listener permission status check
 */
@HiltViewModel
class AutoExpenseViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val bankPreferences: BankPreferences
) : ViewModel() {

    /** All banks from the sender registry. */
    val registeredBanks = BankSenderRegistry.allBanks

    /** Currently selected bank name from DataStore. */
    val selectedBank: StateFlow<String?> = bankPreferences.selectedBank
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    /** All auto-captured transactions for the selected bank, newest first. */
    val transactions: StateFlow<List<BankTransactionEntity>> =
        bankPreferences.selectedBank
            .flatMapLatest { bank ->
                if (bank.isNullOrBlank()) flowOf(emptyList())
                else transactionRepository.getTransactionsByBank(bank)
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** Current bank balance with income/expense totals (reactive). */
    val bankBalance: StateFlow<BankBalanceEntity?> =
        bankPreferences.selectedBank
            .flatMapLatest { bank ->
                if (bank.isNullOrBlank()) flowOf(null)
                else transactionRepository.getBankBalance(bank)
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _isSetupComplete = MutableStateFlow(false)

    /** Whether bank selection setup is complete. */
    val isSetupComplete: StateFlow<Boolean> = _isSetupComplete.asStateFlow()

    /** Combined UI state for the dashboard. */
    val uiState: StateFlow<DashboardUiState> = combine(
        bankPreferences.selectedBank,
        _isSetupComplete
    ) { bank, setup ->
        DashboardUiState(
            selectedBankName = bank ?: "",
            isSetupComplete = setup
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        DashboardUiState()
    )

    init {
        // Check if setup is already complete
        viewModelScope.launch {
            bankPreferences.selectedBank.collect { bank ->
                _isSetupComplete.value = !bank.isNullOrBlank()
            }
        }
    }

    /**
     * Saves the selected bank, its sender IDs, and initial balance.
     * Called when the user completes the bank selection setup.
     *
     * @param bankName The full bank name (e.g., "HDFC Bank Limited").
     * @param initialBalance The user's current bank balance.
     */
    fun setupBank(bankName: String, initialBalance: Double) {
        viewModelScope.launch {
            // Save bank name
            bankPreferences.saveSelectedBank(bankName)

            // Find and save sender IDs from registry
            val bankInfo = BankSenderRegistry.allBanks.find { it.bankName == bankName }
            val senderIds = bankInfo?.senderIds?.toSet() ?: emptySet()
            bankPreferences.saveSelectedBankSenderIds(senderIds)

            // Save initial balance
            bankPreferences.saveInitialBalance(initialBalance)
            transactionRepository.setInitialBalance(bankName, initialBalance)
        }
    }

    /**
     * Checks if the NotificationListenerService is enabled.
     * The user must grant this in Android Settings.
     */
    fun isNotificationListenerEnabled(context: Context): Boolean {
        val enabledListeners = Settings.Secure.getString(
            context.contentResolver,
            "enabled_notification_listeners"
        ) ?: return false

        val componentName = ComponentName(context, BankNotificationListener::class.java)
        return enabledListeners.contains(componentName.flattenToString())
    }

    /**
     * Opens the system Settings page where the user can enable
     * NotificationListenerService access for this app.
     */
    fun openNotificationListenerSettings(context: Context) {
        val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    /**
     * Resets the bank selection (e.g., to switch to a different bank).
     */
    fun resetBankSelection() {
        viewModelScope.launch {
            bankPreferences.clear()
        }
    }
}
