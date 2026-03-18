package com.finfree.app.data.repository

import androidx.room.Transaction
import com.finfree.app.data.local.dao.BankBalanceDao
import com.finfree.app.data.local.dao.TransactionDao
import com.finfree.app.data.local.dao.AccountDao
import com.finfree.app.data.local.dao.ExpenseDao
import com.finfree.app.data.local.entity.BankBalanceEntity
import com.finfree.app.data.local.entity.BankTransactionEntity
import com.finfree.app.data.local.entity.AccountEntity
import com.finfree.app.data.local.entity.ExpenseEntity
import com.finfree.app.data.sms.AutoCategorizer
import com.finfree.app.data.sms.TransactionType
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * TransactionRepository — Handles all bank transaction operations.
 *
 * Responsibilities:
 * 1. Insert new transactions parsed from SMS notifications.
 * 2. Update the bank's running balance, totalIncome, and totalExpense atomically.
 * 3. Bridge auto-detected transactions to the expenses table for global budget sync.
 * 4. Provide Flow-based observation for the UI layer.
 */
@Singleton
class TransactionRepository @Inject constructor(
    private val transactionDao: TransactionDao,
    private val bankBalanceDao: BankBalanceDao,
    private val accountDao: AccountDao,
    private val expenseDao: ExpenseDao
) {

    companion object {
        private val DATE_FORMATTER = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH)
        private val TIME_FORMATTER = DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH)
    }

    /**
     * Records a parsed transaction and updates the bank balance atomically.
     * Also saves EXPENSE transactions to the expenses table for budget tracking.
     */
    @Transaction
    suspend fun processTransactionForAccount(
        amount: Double,
        type: TransactionType,
        account: AccountEntity,
        rawMessage: String,
        availableBalance: Double? = null
    ) {
        // Prevent generic double-logging from SMS Broadcast receiver duplicate intents
        val isDuplicate = transactionDao.isDuplicateTransaction(
            amount = amount,
            bankName = account.name,
            rawMessage = rawMessage
        )
        if (isDuplicate) {
            return
        }

        val now = LocalDateTime.now()

        // Step 1: Create transaction entity (link it by using account.name for backward compatibility)
        val transaction = BankTransactionEntity(
            id = UUID.randomUUID().toString(),
            amount = amount,
            type = type.name,
            bankName = account.name,
            rawMessage = rawMessage,
            availableBalance = availableBalance,
            date = now.format(DATE_FORMATTER),
            time = now.format(TIME_FORMATTER),
            createdAt = now.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
        )

        // Step 2: Insert transaction
        transactionDao.insertTransaction(transaction)

        // Step 3: Calculate new values
        val newBalance = when (type) {
            TransactionType.EXPENSE -> account.balance - amount
            TransactionType.INCOME  -> account.balance + amount
            TransactionType.MANDATE -> account.balance  // mandate doesn't change balance immediately
        }

        // Step 4: Update the new AccountEntity table
        accountDao.updateBalance(account.id, newBalance)

        // Step 5 (NEW): Bridge to expenses table for global budget sync
        if (type == TransactionType.EXPENSE) {
            val merchantName = AutoCategorizer.extractMerchantName(rawMessage) ?: account.name
            val upiId = AutoCategorizer.extractUpiId(rawMessage)
            val category = AutoCategorizer.categorize(merchantName, upiId)

            val expense = ExpenseEntity(
                id = UUID.randomUUID().toString(),
                userId = "current_user",
                amount = amount.toInt(),
                category = category,
                note = merchantName,
                date = LocalDate.now().format(DateTimeFormatter.ISO_DATE),
                paymentMethod = if (upiId != null) "UPI" else "Bank",
                source = "auto_detected",
                type = "expense",
                createdAt = now.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
            )
            expenseDao.insertExpense(expense)
        }
    }

    /**
     * Records a parsed transaction and updates the legacy bank balance atomically.
     */
    @Transaction
    suspend fun processTransaction(
        amount: Double,
        type: TransactionType,
        bankName: String,
        rawMessage: String,
        availableBalance: Double? = null
    ) {
        val now = LocalDateTime.now()

        // Step 1: Create transaction entity
        val transaction = BankTransactionEntity(
            id = UUID.randomUUID().toString(),
            amount = amount,
            type = type.name,
            bankName = bankName,
            rawMessage = rawMessage,
            availableBalance = availableBalance,
            date = now.format(DATE_FORMATTER),             // "01 Mar 2026"
            time = now.format(TIME_FORMATTER),             // "10:30 PM"
            createdAt = now.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
        )

        // Step 2: Insert transaction
        transactionDao.insertTransaction(transaction)

        // Step 3: Read current balance (or create defaults)
        val currentBalance = bankBalanceDao.getBalanceSync(bankName)
            ?: BankBalanceEntity(
                bankName = bankName,
                balance = 0.0,
                totalIncome = 0.0,
                totalExpense = 0.0,
                lastUpdated = System.currentTimeMillis()
            )

        // Step 4: Calculate new values
        val newBalance = when (type) {
            TransactionType.EXPENSE -> currentBalance.balance - amount
            TransactionType.INCOME  -> currentBalance.balance + amount
            TransactionType.MANDATE -> currentBalance.balance
        }
        val newTotalIncome = when (type) {
            TransactionType.INCOME  -> currentBalance.totalIncome + amount
            TransactionType.EXPENSE,
            TransactionType.MANDATE -> currentBalance.totalIncome
        }
        val newTotalExpense = when (type) {
            TransactionType.EXPENSE -> currentBalance.totalExpense + amount
            TransactionType.INCOME,
            TransactionType.MANDATE -> currentBalance.totalExpense
        }

        // Step 5: Upsert updated balance
        bankBalanceDao.insertBalance(
            currentBalance.copy(
                balance = newBalance,
                totalIncome = newTotalIncome,
                totalExpense = newTotalExpense,
                lastUpdated = System.currentTimeMillis()
            )
        )
    }

    /**
     * Sets the initial balance for a bank.
     * Called when user first selects a bank and enters their starting balance.
     */
    suspend fun setInitialBalance(bankName: String, balance: Double) {
        bankBalanceDao.insertBalance(
            BankBalanceEntity(
                bankName = bankName,
                balance = balance,
                totalIncome = 0.0,
                totalExpense = 0.0,
                lastUpdated = System.currentTimeMillis()
            )
        )
    }

    /** Observe all transactions as a Flow (newest first). */
    fun getAllTransactions(): Flow<List<BankTransactionEntity>> =
        transactionDao.getAllTransactions()

    /** Observe transactions filtered by type. */
    fun getTransactionsByType(type: TransactionType): Flow<List<BankTransactionEntity>> =
        transactionDao.getTransactionsByType(type.name)

    /** Observe transactions for a specific bank. */
    fun getTransactionsByBank(bankName: String): Flow<List<BankTransactionEntity>> =
        transactionDao.getTransactionsByBank(bankName)

    /** Observe the balance for a specific bank. */
    fun getBankBalance(bankName: String): Flow<BankBalanceEntity?> =
        bankBalanceDao.getBalance(bankName)

    /** Observe all bank balances. */
    fun getAllBankBalances(): Flow<List<BankBalanceEntity>> =
        bankBalanceDao.getAllBankBalances()

    /** Delete a transaction by ID. */
    suspend fun deleteTransaction(id: String) {
        transactionDao.deleteTransactionById(id)
    }

    /** Get total expenses for a bank in a date range. */
    suspend fun getTotalExpenses(bankName: String, startDate: String, endDate: String): Double =
        transactionDao.getTotalExpenses(bankName, startDate, endDate) ?: 0.0

    /** Get total income for a bank in a date range. */
    suspend fun getTotalIncome(bankName: String, startDate: String, endDate: String): Double =
        transactionDao.getTotalIncome(bankName, startDate, endDate) ?: 0.0
}
