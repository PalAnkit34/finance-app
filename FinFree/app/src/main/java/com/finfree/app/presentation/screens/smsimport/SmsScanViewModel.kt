package com.finfree.app.presentation.screens.smsimport

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finfree.app.data.local.dao.AccountDao
import com.finfree.app.data.local.entity.AccountEntity
import com.finfree.app.data.repository.TransactionRepository
import com.finfree.app.data.sms.BankSmsParser
import com.finfree.app.data.sms.DetectedBank
import com.finfree.app.data.sms.SmsScannerRepository
import com.finfree.app.data.sms.TransactionType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for the SMS Scan & Bank Detection screen.
 *
 * Manages:
 * 1. SMS inbox scanning with progress state
 * 2. Splitting results into Linked vs Unlinked banks
 * 3. Transaction sync for linked banks (Phase 4)
 */
@HiltViewModel
class SmsScanViewModel @Inject constructor(
    private val smsScannerRepository: SmsScannerRepository,
    private val transactionRepository: TransactionRepository,
    private val accountDao: AccountDao
) : ViewModel() {

    // --- UI State ---
    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _linkedBanks = MutableStateFlow<List<DetectedBank>>(emptyList())
    val linkedBanks: StateFlow<List<DetectedBank>> = _linkedBanks.asStateFlow()

    private val _unlinkedBanks = MutableStateFlow<List<DetectedBank>>(emptyList())
    val unlinkedBanks: StateFlow<List<DetectedBank>> = _unlinkedBanks.asStateFlow()

    private val _syncingBankId = MutableStateFlow<String?>(null)
    val syncingBankId: StateFlow<String?> = _syncingBankId.asStateFlow()

    private val _syncResult = MutableStateFlow<SyncResult?>(null)
    val syncResult: StateFlow<SyncResult?> = _syncResult.asStateFlow()

    private val _scanComplete = MutableStateFlow(false)
    val scanComplete: StateFlow<Boolean> = _scanComplete.asStateFlow()

    init {
        startScan()
    }

    /**
     * Starts the SMS inbox scan.
     */
    fun startScan() {
        viewModelScope.launch {
            _isScanning.value = true
            _scanComplete.value = false

            val (linked, unlinked) = smsScannerRepository.scanSmsInbox()

            _linkedBanks.value = linked
            _unlinkedBanks.value = unlinked
            _isScanning.value = false
            _scanComplete.value = true
        }
    }

    /**
     * Syncs transactions for a linked bank by reading its SMS messages,
     * parsing them, and saving to the database via TransactionRepository
     * (which handles deduplication internally).
     */
    fun syncTransactions(bank: DetectedBank) {
        val accountId = bank.linkedAccountId ?: return

        viewModelScope.launch {
            _syncingBankId.value = bank.bankName

            try {
                // 1. Get the linked account
                val accounts = accountDao.getAllAccounts().first()
                val account = accounts.find { it.id == accountId } ?: run {
                    _syncResult.value = SyncResult(bank.bankName, 0, "Account not found")
                    _syncingBankId.value = null
                    return@launch
                }

                // 2. Read all SMS for this bank's sender IDs
                val messages = smsScannerRepository.getSmsBySenderIds(bank.senderIds)

                // 3. Parse + save (TransactionRepository handles dedup internally)
                var synced = 0

                for (message in messages) {
                    val parsed = BankSmsParser.parse(message) ?: continue

                    try {
                        transactionRepository.processTransactionForAccount(
                            amount = parsed.amount,
                            type = parsed.type,
                            account = account,
                            rawMessage = message,
                            availableBalance = parsed.availableBalance
                        )
                        synced++
                    } catch (_: Exception) {
                        // Skip duplicates or errors for individual messages
                    }
                }

                _syncResult.value = SyncResult(
                    bankName = bank.bankName,
                    syncedCount = synced,
                    message = if (synced > 0) "\u2705 $synced transactions synced" else "All transactions already synced"
                )

            } catch (e: Exception) {
                _syncResult.value = SyncResult(
                    bankName = bank.bankName,
                    syncedCount = 0,
                    message = "Sync failed: ${e.message}"
                )
            }

            _syncingBankId.value = null
        }
    }

    fun clearSyncResult() {
        _syncResult.value = null
    }
}

data class SyncResult(
    val bankName: String,
    val syncedCount: Int,
    val message: String
)
