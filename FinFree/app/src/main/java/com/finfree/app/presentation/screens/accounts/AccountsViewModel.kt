package com.finfree.app.presentation.screens.accounts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finfree.app.data.local.dao.AccountDao
import com.finfree.app.data.local.dao.TransactionDao
import com.finfree.app.data.local.entity.AccountEntity
import com.finfree.app.data.local.entity.BankTransactionEntity
import com.finfree.app.data.local.entity.FamilyMemberEntity
import com.finfree.app.data.repository.FamilyRepository
import com.finfree.app.data.utils.BankLogoMapper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * AccountsViewModel — Loads all user accounts from Room and
 * maps them into BankCard objects for the carousel UI.
 * Now loads real SMS transactions from bank_transactions table.
 */
@HiltViewModel
class AccountsViewModel @Inject constructor(
    private val accountDao: AccountDao,
    private val transactionDao: TransactionDao,
    private val familyRepository: FamilyRepository
) : ViewModel() {

    // ── User type (individual / family) & family data ──
    val userType: StateFlow<String> = familyRepository.userTypeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "individual")

    fun setUserType(type: String) {
        viewModelScope.launch { familyRepository.setUserType(type) }
    }

    private val familyId: StateFlow<String> = familyRepository.familyIdFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    val familyMembers: StateFlow<List<FamilyMemberEntity>> = familyId
        .flatMapLatest { id ->
            if (id.isBlank()) kotlinx.coroutines.flow.flowOf(emptyList())
            else familyRepository.getMembersFlow(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** All saved accounts as entities */
    val accounts: StateFlow<List<AccountEntity>> = accountDao.getAllAccounts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** All bank transactions (newest first) */
    private val allTransactions: StateFlow<List<BankTransactionEntity>> =
        transactionDao.getAllTransactions()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** Mapped to BankCard with real transactions for the carousel */
    val bankCards: StateFlow<List<BankCard>> = combine(accounts, allTransactions) { accountList, txnList ->
        accountList.map { entity ->
            // Find transactions matching this account by bank name
            val accountTxns = txnList.filter { it.bankName == entity.name }
                .take(10)  // Keep latest 10
                .map { txn ->
                    CardTransaction(
                        title = if (txn.type == "EXPENSE") "Debited" else "Credited",
                        amount = txn.amount,
                        type = if (txn.type == "INCOME") "credit" else "debit",
                        time = "${txn.date} • ${txn.time}"
                    )
                }
            entity.toBankCard(accountTxns)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** Total balance across all accounts */
    val totalBalance: StateFlow<Double> = accounts.map { list ->
        list.sumOf { it.balance }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val todayIncome: StateFlow<Double> = allTransactions.map { list ->
        val todayStr = java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy").format(java.time.LocalDate.now())
        list.filter { it.date == todayStr && it.type == "INCOME" }.sumOf { it.amount }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val todaySpent: StateFlow<Double> = allTransactions.map { list ->
        val todayStr = java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy").format(java.time.LocalDate.now())
        list.filter { it.date == todayStr && it.type == "EXPENSE" }.sumOf { it.amount }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val thisMonthTxnCount: StateFlow<Int> = allTransactions.map { list ->
        val monthStr = java.time.format.DateTimeFormatter.ofPattern("MMM yyyy").format(java.time.LocalDate.now())
        list.count { it.date.contains(monthStr) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val recentTransactions: StateFlow<List<TransactionNotification>> = allTransactions.map { list ->
        list.take(20).map { txn ->
            TransactionNotification(
                id = txn.id,
                title = if (txn.type == "INCOME") "Money Credited" else "Money Debited",
                amount = txn.amount,
                type = if (txn.type == "INCOME") "credit" else "debit",
                time = "${txn.date} • ${txn.time}",
                bank = txn.bankName
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** Delete an account */
    fun deleteAccount(accountId: String) {
        viewModelScope.launch {
            accountDao.deleteAccountById(accountId)
        }
    }

    /** Toggle auto-tracking for an account */
    fun toggleAutoTracking(accountId: String, enabled: Boolean) {
        viewModelScope.launch {
            accountDao.updateAutoTracking(accountId, enabled)
        }
    }
}

// ===== MAPPING EXTENSION =====

private fun AccountEntity.toBankCard(transactions: List<CardTransaction> = emptyList()): BankCard {
    val extraJson = try { org.json.JSONObject(extraDetails) } catch (_: Exception) { org.json.JSONObject() }

    // Get bank-specific gradient colors from BankLogoMapper
    val gradientColors = BankLogoMapper.getGradient(name, type)

    // Get logo path
    val logoPath = BankLogoMapper.getLogoPath(name, type, extraDetails)

    // Get card network icon (for Credit Card type)
    val networkIconPath = if (type == "Credit Card") {
        BankLogoMapper.getNetworkIconPath(extraDetails)
    } else null

    // Display type
    val subType = extraJson.optString("bankSubType", "")
    val displayType = when (type) {
        "Bank" -> if (subType.isNotBlank()) "$subType Account" else "Bank Account"
        "Credit Card" -> "Credit Card"
        "Cash" -> "Cash"
        "UPI" -> "UPI"
        "Wallet" -> extraJson.optString("walletProvider", "Wallet")
        else -> type
    }

    // Build account number display
    val last4 = extraJson.optString("last4Digits", "")
    val accountNumberDisplay = if (last4.isNotBlank()) "•••• $last4" else ""

    return BankCard(
        id = id,
        bankName = name,
        logoPath = logoPath,
        networkIconPath = networkIconPath,
        accountNumber = accountNumberDisplay,
        balance = balance,
        type = displayType,
        gradientColors = gradientColors,
        transactions = transactions,
        autoTracking = autoTracking,
        senderIds = senderIds
    )
}
