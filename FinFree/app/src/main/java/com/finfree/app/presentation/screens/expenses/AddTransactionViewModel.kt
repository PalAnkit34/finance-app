package com.finfree.app.presentation.screens.expenses

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finfree.app.data.local.dao.AccountDao
import com.finfree.app.data.local.dao.ExpenseDao
import com.finfree.app.data.local.dao.SplitExpenseDao
import com.finfree.app.data.local.dao.TransactionDao
import com.finfree.app.data.local.entity.AccountEntity
import com.finfree.app.data.local.entity.BankTransactionEntity
import com.finfree.app.data.local.entity.ExpenseEntity
import com.finfree.app.data.local.entity.SplitExpenseEntity
import com.finfree.app.data.local.entity.SplitParticipantEntity
import com.finfree.app.data.notifications.EngagementTracker
import com.finfree.app.data.sync.SyncManager
import com.finfree.app.data.sync.SyncPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID
import javax.inject.Inject

/**
 * AddTransactionViewModel — Manages state for the unified Add Transaction screen.
 *
 * Provides:
 * - User accounts list for account selector
 * - Save expense/income to Room DB
 * - Save split expense with participants
 * - Cloud sync if enabled
 */
@HiltViewModel
class AddTransactionViewModel @Inject constructor(
    private val expenseDao: ExpenseDao,
    private val accountDao: AccountDao,
    private val splitExpenseDao: SplitExpenseDao,
    private val transactionDao: TransactionDao,
    private val syncManager: SyncManager,
    private val syncPreferences: SyncPreferences
) : ViewModel() {

    // Use "current_user" to match AddAccountViewModel's save behavior
    private val userId: String = "current_user"

    private val userName: String
        get() = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.displayName ?: "You"

    /** All user accounts for the account selector */
    val accounts: StateFlow<List<AccountEntity>> = accountDao.getAllAccounts(userId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /**
     * Save a new expense to Room. If cloud sync enabled, also push to Supabase.
     */
    fun saveExpense(
        amount: Int,
        category: String,
        note: String,
        paymentMethod: String,
        accountId: String? = null,
        lat: Double? = null,
        lng: Double? = null,
        locationName: String? = null
    ) {
        viewModelScope.launch {
            val expenseId = UUID.randomUUID().toString()
            val expense = ExpenseEntity(
                id = expenseId,
                userId = userId,
                amount = amount,
                category = category,
                note = note,
                date = LocalDate.now().toString(),
                paymentMethod = paymentMethod,
                source = "manual",
                createdAt = LocalDateTime.now().toString(),
                isSynced = false,
                latitude = lat,
                longitude = lng,
                locationName = locationName
            )
            expenseDao.insertExpense(expense)
            
            // Link to Bank Account if selected
            if (accountId != null) {
                // Deduct balance
                accountDao.adjustBalance(accountId, -(amount.toDouble()))
                
                val bankName = accounts.value.find { it.id == accountId }?.name ?: "Unknown"
                val df = java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy")
                val tf = java.time.format.DateTimeFormatter.ofPattern("hh:mm a")
                val nowdt = LocalDateTime.now()
                val bankTx = BankTransactionEntity(
                    id = expenseId,
                    amount = amount.toDouble(),
                    type = "EXPENSE",
                    bankName = bankName,
                    rawMessage = "Manual Entry: $note",
                    date = nowdt.format(df),
                    time = nowdt.format(tf),
                    createdAt = nowdt.toString(),
                    source = "manual"
                )
                transactionDao.insertTransaction(bankTx)
            }

            // Track engagement event
            EngagementTracker.trackExpenseAdded(amount.toDouble(), category)

            // Sync to cloud if enabled
            if (syncPreferences.isCloudSyncEnabled.first()) {
                syncManager.syncExpenses()
            }
        }
    }

    /**
     * Save a new income to Room. Uses type="income" to distinguish from expenses.
     */
    fun saveIncome(
        amount: Int,
        category: String,
        note: String,
        paymentMethod: String,
        accountId: String? = null
    ) {
        viewModelScope.launch {
            val incomeId = UUID.randomUUID().toString()
            val income = ExpenseEntity(
                id = incomeId,
                userId = userId,
                amount = amount,
                category = category,
                note = note,
                date = LocalDate.now().toString(),
                paymentMethod = paymentMethod,
                source = "manual",
                type = "income",
                createdAt = LocalDateTime.now().toString(),
                isSynced = false
            )
            expenseDao.insertExpense(income)

            // Link to Bank Account if selected
            if (accountId != null) {
                // Add to balance
                accountDao.adjustBalance(accountId, amount.toDouble())
                
                val bankName = accounts.value.find { it.id == accountId }?.name ?: "Unknown"
                val df = java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy")
                val tf = java.time.format.DateTimeFormatter.ofPattern("hh:mm a")
                val nowdt = LocalDateTime.now()
                val bankTx = BankTransactionEntity(
                    id = incomeId,
                    amount = amount.toDouble(),
                    type = "INCOME",
                    bankName = bankName,
                    rawMessage = "Manual Entry: $note",
                    date = nowdt.format(df),
                    time = nowdt.format(tf),
                    createdAt = nowdt.toString(),
                    source = "manual"
                )
                transactionDao.insertTransaction(bankTx)
            }

            // Track engagement event
            EngagementTracker.trackIncomeAdded(amount.toDouble(), category)

            if (syncPreferences.isCloudSyncEnabled.first()) {
                syncManager.syncExpenses()
            }
        }
    }

    /**
     * Save expense + split records when user splits with friends.
     *
     * Flow:
     * 1. Save the full expense to Room (as normal)
     * 2. Create a SplitExpenseEntity (parent record)
     * 3. Create SplitParticipantEntity for each friend (+ the creator as payer)
     * 4. Amount is split equally among (friends + creator)
     */
    fun saveExpenseWithSplit(
        amount: Int,
        category: String,
        note: String,
        paymentMethod: String,
        lat: Double? = null,
        lng: Double? = null,
        locationName: String? = null,
        participants: List<SplitContact>
    ) {
        viewModelScope.launch {
            val expenseId = UUID.randomUUID().toString()
            val splitId = UUID.randomUUID().toString()
            val now = LocalDateTime.now().toString()
            val totalParticipants = participants.size + 1 // +1 for creator
            val perPerson = amount / totalParticipants
            val remainder = amount % totalParticipants

            // 1. Save the original expense
            val expense = ExpenseEntity(
                id = expenseId,
                userId = userId,
                amount = amount,
                category = category,
                note = if (note.isNotBlank()) "$note (Split with ${participants.size} friends)" else "Split with ${participants.size} friends",
                date = LocalDate.now().toString(),
                paymentMethod = paymentMethod,
                source = "manual",
                createdAt = now,
                isSynced = false,
                latitude = lat,
                longitude = lng,
                locationName = locationName
            )
            expenseDao.insertExpense(expense)

            // 2. Create split expense parent record
            val splitExpense = SplitExpenseEntity(
                id = splitId,
                expenseId = expenseId,
                creatorId = userId,
                creatorName = userName,
                totalAmount = amount,
                category = category,
                note = note,
                splitType = "equal",
                participantCount = totalParticipants,
                status = "active",
                createdAt = now,
                isSynced = false
            )
            splitExpenseDao.insertSplitExpense(splitExpense)

            // 3. Create participant records
            val participantEntities = mutableListOf<SplitParticipantEntity>()

            // Creator (payer) — gets the remainder
            participantEntities.add(
                SplitParticipantEntity(
                    id = UUID.randomUUID().toString(),
                    splitExpenseId = splitId,
                    phone = "",  // Creator's phone not needed
                    name = userName,
                    userId = userId,
                    amount = perPerson + remainder,
                    status = "accepted",  // Creator auto-accepts
                    isPayer = true,
                    isSynced = false
                )
            )

            // Friends
            participants.forEach { friend ->
                participantEntities.add(
                    SplitParticipantEntity(
                        id = UUID.randomUUID().toString(),
                        splitExpenseId = splitId,
                        phone = friend.phone,
                        name = friend.name,
                        userId = friend.userId,
                        amount = perPerson,
                        status = "pending",
                        isPayer = false,
                        isSynced = false
                    )
                )
            }

            splitExpenseDao.insertParticipants(participantEntities)

            // Track engagement
            EngagementTracker.trackExpenseAdded(amount.toDouble(), category)

            // Sync to cloud if enabled
            if (syncPreferences.isCloudSyncEnabled.first()) {
                syncManager.syncExpenses()
            }
        }
    }
}
