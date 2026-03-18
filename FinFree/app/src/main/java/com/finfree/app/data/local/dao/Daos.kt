package com.finfree.app.data.local.dao

import androidx.room.*
import com.finfree.app.data.local.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses WHERE userId = :userId ORDER BY date DESC, createdAt DESC")
    fun getExpenses(userId: String): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses WHERE userId = :userId AND date BETWEEN :startDate AND :endDate ORDER BY date DESC")
    fun getExpensesByDateRange(userId: String, startDate: String, endDate: String): Flow<List<ExpenseEntity>>

    @Query("SELECT SUM(amount) FROM expenses WHERE userId = :userId AND date BETWEEN :startDate AND :endDate")
    suspend fun getTotalSpent(userId: String, startDate: String, endDate: String): Int?

    @Query("SELECT category, SUM(amount) as total FROM expenses WHERE userId = :userId AND date BETWEEN :startDate AND :endDate GROUP BY category")
    suspend fun getSpendingByCategory(userId: String, startDate: String, endDate: String): List<CategorySpending>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: ExpenseEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpenses(expenses: List<ExpenseEntity>)

    @Delete
    suspend fun deleteExpense(expense: ExpenseEntity)

    @Query("SELECT * FROM expenses WHERE isSynced = 0")
    suspend fun getUnsyncedExpenses(): List<ExpenseEntity>

    @Query("UPDATE expenses SET isSynced = 1 WHERE id = :id")
    suspend fun markSynced(id: String)

    @Query("SELECT SUM(amount) FROM expenses WHERE userId = :userId AND category = :category AND date BETWEEN :startDate AND :endDate")
    suspend fun getTotalSpentByCategory(userId: String, category: String, startDate: String, endDate: String): Int?

    @Query("SELECT * FROM expenses WHERE userId = :userId AND date BETWEEN :startDate AND :endDate ORDER BY date DESC")
    suspend fun getExpensesByDateRangeSync(userId: String, startDate: String, endDate: String): List<ExpenseEntity>

    @Query("SELECT * FROM expenses WHERE id = :id")
    suspend fun getExpenseById(id: String): ExpenseEntity?
}

data class CategorySpending(
    val category: String,
    val total: Int
)

@Dao
interface BudgetDao {
    @Query("SELECT * FROM budgets WHERE userId = :userId AND month = :month")
    fun getBudgets(userId: String, month: String): Flow<List<BudgetEntity>>

    @Query("SELECT * FROM budgets WHERE id = :id")
    suspend fun getBudgetById(id: String): BudgetEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBudget(budget: BudgetEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBudgets(budgets: List<BudgetEntity>)

    @Delete
    suspend fun deleteBudget(budget: BudgetEntity)

    @Query("SELECT * FROM budgets WHERE isSynced = 0")
    suspend fun getUnsyncedBudgets(): List<BudgetEntity>

    @Query("UPDATE budgets SET isSynced = 1 WHERE id = :id")
    suspend fun markSynced(id: String)

    @Query("SELECT * FROM budgets WHERE userId = :userId AND month = :month")
    suspend fun getBudgetsSync(userId: String, month: String): List<BudgetEntity>
}

@Dao
interface GoalDao {
    @Query("SELECT * FROM goals WHERE userId = :userId ORDER BY status ASC")
    fun getGoals(userId: String): Flow<List<GoalEntity>>

    @Query("SELECT * FROM goals WHERE id = :id")
    suspend fun getGoalById(id: String): GoalEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: GoalEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoals(goals: List<GoalEntity>)

    @Delete
    suspend fun deleteGoal(goal: GoalEntity)

    @Query("SELECT * FROM goals WHERE isSynced = 0")
    suspend fun getUnsyncedGoals(): List<GoalEntity>

    @Query("UPDATE goals SET isSynced = 1 WHERE id = :id")
    suspend fun markSynced(id: String)

    @Query("SELECT * FROM goals WHERE userId = :userId ORDER BY status ASC")
    suspend fun getGoalsSync(userId: String): List<GoalEntity>
}

@Dao
interface BillDao {
    @Query("SELECT * FROM bills WHERE userId = :userId ORDER BY dueDate ASC")
    fun getBills(userId: String): Flow<List<BillEntity>>

    @Query("SELECT * FROM bills WHERE userId = :userId AND isPaid = 0 ORDER BY dueDate ASC")
    fun getUpcomingBills(userId: String): Flow<List<BillEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBill(bill: BillEntity)

    @Query("UPDATE bills SET isPaid = :isPaid WHERE id = :id")
    suspend fun markPaid(id: String, isPaid: Boolean = true)

    @Delete
    suspend fun deleteBill(bill: BillEntity)

    @Query("SELECT * FROM bills WHERE userId = :userId AND isPaid = 0 ORDER BY dueDate ASC")
    suspend fun getUpcomingBillsSync(userId: String): List<BillEntity>
}

@Dao
interface LessonProgressDao {
    @Query("SELECT * FROM lesson_progress WHERE userId = :userId")
    fun getProgress(userId: String): Flow<List<LessonProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgress(progress: LessonProgressEntity)

    @Query("SELECT SUM(xpEarned) FROM lesson_progress WHERE userId = :userId")
    suspend fun getTotalXP(userId: String): Int?

    @Query("SELECT COUNT(*) FROM lesson_progress WHERE userId = :userId AND completed = 1")
    suspend fun getCompletedCount(userId: String): Int
}

/**
 * DAO for bank transactions auto-captured from SMS notifications.
 */
@Dao
interface TransactionDao {
    /** Get all transactions ordered by newest first. */
    @Query("SELECT * FROM bank_transactions ORDER BY createdAt DESC")
    fun getAllTransactions(): Flow<List<BankTransactionEntity>>

    /** Get transactions filtered by type ("EXPENSE" or "INCOME"). */
    @Query("SELECT * FROM bank_transactions WHERE type = :type ORDER BY createdAt DESC")
    fun getTransactionsByType(type: String): Flow<List<BankTransactionEntity>>

    /** Get transactions within a date range. */
    @Query("SELECT * FROM bank_transactions WHERE date BETWEEN :startDate AND :endDate ORDER BY date DESC")
    fun getTransactionsByDateRange(startDate: String, endDate: String): Flow<List<BankTransactionEntity>>

    /** Get transactions for a specific bank. */
    @Query("SELECT * FROM bank_transactions WHERE bankName = :bankName ORDER BY createdAt DESC")
    fun getTransactionsByBank(bankName: String): Flow<List<BankTransactionEntity>>

    /** Insert a new transaction record. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: BankTransactionEntity)

    /** Delete a specific transaction by entity. */
    @Delete
    suspend fun deleteTransaction(transaction: BankTransactionEntity)

    /** Delete a specific transaction by ID. */
    @Query("DELETE FROM bank_transactions WHERE id = :id")
    suspend fun deleteTransactionById(id: String)

    /** Check if a precise duplicate transaction exists within the last 1-2 minutes. */
    @Query("SELECT COUNT(*) > 0 FROM bank_transactions WHERE amount = :amount AND bankName = :bankName AND rawMessage = :rawMessage LIMIT 1")
    suspend fun isDuplicateTransaction(amount: Double, bankName: String, rawMessage: String): Boolean

    /** Get total expense amount for a bank in a date range. */
    @Query("SELECT SUM(amount) FROM bank_transactions WHERE type = 'EXPENSE' AND bankName = :bankName AND date BETWEEN :startDate AND :endDate")
    suspend fun getTotalExpenses(bankName: String, startDate: String, endDate: String): Double?

    /** Get total income amount for a bank in a date range. */
    @Query("SELECT SUM(amount) FROM bank_transactions WHERE type = 'INCOME' AND bankName = :bankName AND date BETWEEN :startDate AND :endDate")
    suspend fun getTotalIncome(bankName: String, startDate: String, endDate: String): Double?

    /** Get total income for a bank (all time). */
    @Query("SELECT SUM(amount) FROM bank_transactions WHERE type = 'INCOME' AND bankName = :bankName")
    fun getTotalIncomeForBank(bankName: String): Flow<Double?>

    /** Get total expense for a bank (all time). */
    @Query("SELECT SUM(amount) FROM bank_transactions WHERE type = 'EXPENSE' AND bankName = :bankName")
    fun getTotalExpenseForBank(bankName: String): Flow<Double?>
}

/**
 * DAO for managing per-bank running balances.
 */
@Dao
interface BankBalanceDao {
    /** Observe the balance for a specific bank as a Flow. */
    @Query("SELECT * FROM bank_balances WHERE bankName = :bankName")
    fun getBalance(bankName: String): Flow<BankBalanceEntity?>

    /** Observe all bank balances as a Flow. */
    @Query("SELECT * FROM bank_balances ORDER BY lastUpdated DESC")
    fun getAllBankBalances(): Flow<List<BankBalanceEntity>>

    /** Insert or replace the balance entry for a bank. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBalance(balance: BankBalanceEntity)

    /** Get balance synchronously (for use in @Transaction methods). */
    @Query("SELECT * FROM bank_balances WHERE bankName = :bankName")
    suspend fun getBalanceSync(bankName: String): BankBalanceEntity?

    /** Update the balance by adding a delta (positive for income, negative for expense). */
    @Query("UPDATE bank_balances SET balance = balance + :delta WHERE bankName = :bankName")
    suspend fun updateBalance(bankName: String, delta: Double)

    /** Check if a balance entry exists for a bank. */
    @Query("SELECT COUNT(*) FROM bank_balances WHERE bankName = :bankName")
    suspend fun balanceExists(bankName: String): Int
}

// ==================== SHARED BUDGET DAO ====================

@Dao
interface SharedBudgetDao {

    // --- Budgets ---
    @Query("SELECT * FROM shared_budgets WHERE ownerUserId = :userId OR id IN (SELECT budgetId FROM shared_members WHERE userId = :userId AND status = 'accepted') ORDER BY createdAt DESC LIMIT 1")
    fun getActiveBudget(userId: String): Flow<SharedBudgetEntity?>

    @Query("SELECT * FROM shared_budgets WHERE id = :budgetId")
    suspend fun getBudgetById(budgetId: String): SharedBudgetEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBudget(budget: SharedBudgetEntity)

    @Delete
    suspend fun deleteBudget(budget: SharedBudgetEntity)

    // --- Members ---
    @Query("SELECT * FROM shared_members WHERE budgetId = :budgetId")
    fun getMembersByBudget(budgetId: String): Flow<List<SharedMemberEntity>>

    @Query("SELECT * FROM shared_members WHERE budgetId = :budgetId AND status = 'accepted' OR status = 'owner'")
    fun getActiveMembers(budgetId: String): Flow<List<SharedMemberEntity>>

    @Query("SELECT * FROM shared_members WHERE phone = :phone AND status = 'pending'")
    fun getPendingInvitesForPhone(phone: String): Flow<List<SharedMemberEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMember(member: SharedMemberEntity)

    @Query("UPDATE shared_members SET status = :status WHERE id = :memberId")
    suspend fun updateMemberStatus(memberId: String, status: String)

    @Query("UPDATE shared_members SET userId = :userId, status = 'accepted' WHERE id = :memberId")
    suspend fun acceptInvite(memberId: String, userId: String)

    // --- Expenses ---
    @Query("SELECT * FROM shared_expenses WHERE budgetId = :budgetId ORDER BY date DESC, createdAt DESC")
    fun getExpensesByBudget(budgetId: String): Flow<List<SharedExpenseEntity>>

    @Query("SELECT * FROM shared_expenses WHERE budgetId = :budgetId ORDER BY createdAt DESC LIMIT :limit")
    fun getRecentExpenses(budgetId: String, limit: Int = 10): Flow<List<SharedExpenseEntity>>

    @Query("SELECT SUM(amount) FROM shared_expenses WHERE budgetId = :budgetId AND memberId = :memberId")
    fun getTotalSpentByMember(budgetId: String, memberId: String): Flow<Int?>

    @Query("SELECT SUM(amount) FROM shared_expenses WHERE budgetId = :budgetId AND category = :category")
    fun getTotalSpentByCategory(budgetId: String, category: String): Flow<Int?>

    @Query("SELECT SUM(amount) FROM shared_expenses WHERE budgetId = :budgetId")
    fun getTotalSpent(budgetId: String): Flow<Int?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: SharedExpenseEntity)

    @Delete
    suspend fun deleteExpense(expense: SharedExpenseEntity)

    // --- Categories ---
    @Query("SELECT * FROM shared_categories WHERE budgetId = :budgetId")
    fun getCategoriesByBudget(budgetId: String): Flow<List<SharedCategoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: SharedCategoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategories(categories: List<SharedCategoryEntity>)

    @Delete
    suspend fun deleteCategory(category: SharedCategoryEntity)
}

// ==================== DEBT DAO ====================

@Dao
interface DebtDao {
    @Query("SELECT * FROM debts WHERE userId = :userId ORDER BY dueDate ASC")
    fun getDebts(userId: String): Flow<List<DebtEntity>>

    @Query("SELECT * FROM debts WHERE userId = :userId AND status = 'active' ORDER BY dueDate ASC")
    fun getActiveDebts(userId: String): Flow<List<DebtEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDebt(debt: DebtEntity)

    @Delete
    suspend fun deleteDebt(debt: DebtEntity)

    @Query("UPDATE debts SET paidAmount = :paidAmount, isSynced = 0 WHERE id = :id")
    suspend fun updatePaidAmount(id: String, paidAmount: Int)

    @Query("UPDATE debts SET status = 'paid', isSynced = 0 WHERE id = :id")
    suspend fun markPaid(id: String)

    // Sync queries for WorkManager workers (cannot use Flow)
    @Query("SELECT * FROM debts WHERE status = 'active'")
    suspend fun getActiveDebtsSync(): List<DebtEntity>
}

// ==================== USER ACCOUNTS DAO ====================

@Dao
interface AccountDao {
    @Query("SELECT * FROM user_accounts WHERE userId = :userId ORDER BY createdAt DESC")
    fun getAllAccounts(userId: String = "current_user"): Flow<List<AccountEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccount(account: AccountEntity)

    @Delete
    suspend fun deleteAccount(account: AccountEntity)
    
    @Query("UPDATE user_accounts SET balance = :newBalance, isSynced = 0 WHERE id = :id")
    suspend fun updateBalance(id: String, newBalance: Double)

    @Query("UPDATE user_accounts SET balance = balance + :delta, isSynced = 0 WHERE id = :id")
    suspend fun adjustBalance(id: String, delta: Double)

    @Query("SELECT * FROM user_accounts WHERE autoTracking = 1")
    suspend fun getAutoTrackingAccountsSync(): List<AccountEntity>

    @Query("DELETE FROM user_accounts WHERE id = :id")
    suspend fun deleteAccountById(id: String)

    @Query("UPDATE user_accounts SET autoTracking = :enabled, isSynced = 0 WHERE id = :id")
    suspend fun updateAutoTracking(id: String, enabled: Boolean)
}

// =====================================================
// ===== PENDING SMS DAO =====
// =====================================================

@Dao
interface PendingSmsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(pendingSms: PendingSms)

    @Query("SELECT * FROM pending_sms WHERE status = :status ORDER BY receivedAt DESC")
    fun getByStatus(status: String = "PENDING"): Flow<List<PendingSms>>

    @Query("SELECT * FROM pending_sms ORDER BY receivedAt DESC")
    fun getAll(): Flow<List<PendingSms>>

    @Query("UPDATE pending_sms SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: String, status: String)

    @Query("DELETE FROM pending_sms WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM pending_sms WHERE status = 'REJECTED'")
    suspend fun clearRejected()
}

// =====================================================
// ===== SPLIT EXPENSE DAO =====
// =====================================================

@Dao
interface SplitExpenseDao {
    // ----- Split Expense (Parent) -----
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSplitExpense(split: SplitExpenseEntity)

    @Query("SELECT * FROM split_expenses WHERE creatorId = :userId ORDER BY createdAt DESC")
    fun getSplitsByUser(userId: String): Flow<List<SplitExpenseEntity>>

    @Query("SELECT * FROM split_expenses WHERE id = :id")
    suspend fun getSplitById(id: String): SplitExpenseEntity?

    @Query("UPDATE split_expenses SET status = :status, isSynced = 0 WHERE id = :id")
    suspend fun updateSplitStatus(id: String, status: String)

    // ----- Participants -----
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertParticipant(participant: SplitParticipantEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertParticipants(participants: List<SplitParticipantEntity>)

    @Query("SELECT * FROM split_participants WHERE splitExpenseId = :splitId")
    fun getParticipants(splitId: String): Flow<List<SplitParticipantEntity>>

    @Query("SELECT * FROM split_participants WHERE splitExpenseId = :splitId")
    suspend fun getParticipantsSync(splitId: String): List<SplitParticipantEntity>

    @Query("SELECT * FROM split_participants WHERE userId = :userId AND status = 'pending'")
    fun getPendingSplitsForUser(userId: String): Flow<List<SplitParticipantEntity>>

    @Query("SELECT * FROM split_participants WHERE phone = :phone AND status = 'pending'")
    fun getPendingSplitsByPhone(phone: String): Flow<List<SplitParticipantEntity>>

    @Query("UPDATE split_participants SET status = :status, isSynced = 0 WHERE id = :id")
    suspend fun updateParticipantStatus(id: String, status: String)
}
