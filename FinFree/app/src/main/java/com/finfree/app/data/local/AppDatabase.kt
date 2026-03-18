package com.finfree.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.finfree.app.data.local.dao.*
import com.finfree.app.data.local.entity.*

@Database(
    entities = [
        ExpenseEntity::class,
        BudgetEntity::class,
        BankTransactionEntity::class,
        BankBalanceEntity::class,
        WidgetConfigEntity::class,
        DebtEntity::class,
        AccountEntity::class,
        PendingSms::class,
        SplitExpenseEntity::class,
        SplitParticipantEntity::class,
        GoalEntity::class,
        GoalContributionEntity::class,
        RecurringSubscriptionEntity::class,
        FamilyMemberEntity::class,
        FamilyInviteEntity::class,
        StrictModeSettingsEntity::class,
        BudgetChatSessionEntity::class
    ],
    version = 19,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun expenseDao(): ExpenseDao
    abstract fun budgetDao(): BudgetDao
    abstract fun transactionDao(): TransactionDao
    abstract fun bankBalanceDao(): BankBalanceDao
    abstract fun widgetConfigDao(): WidgetConfigDao
    abstract fun debtDao(): DebtDao
    abstract fun accountDao(): AccountDao
    abstract fun splitExpenseDao(): SplitExpenseDao
    abstract fun goalDao(): GoalDao
    abstract fun goalContributionDao(): GoalContributionDao
    abstract fun recurringSubscriptionDao(): RecurringSubscriptionDao
    abstract fun familyMemberDao(): FamilyMemberDao
    abstract fun familyInviteDao(): FamilyInviteDao
    abstract fun strictModeDao(): StrictModeDao
    abstract fun budgetChatSessionDao(): BudgetChatSessionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        /**
         * Singleton for WorkManager workers that can't use Hilt DI.
         */
        fun getInstance(context: android.content.Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: androidx.room.Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "finfree_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
