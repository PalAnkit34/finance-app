package com.finfree.app.di

import android.content.Context
import androidx.room.Room
import com.finfree.app.data.local.AppDatabase
import com.finfree.app.data.local.dao.*
import com.finfree.app.data.local.WidgetConfigSeeder
import com.finfree.app.data.repository.TransactionRepository
import com.finfree.app.data.sms.BankPreferences
import com.finfree.app.data.sync.SyncPreferences
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "finfree_db"
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideExpenseDao(db: AppDatabase): ExpenseDao = db.expenseDao()

    @Provides
    fun provideBudgetDao(db: AppDatabase): BudgetDao = db.budgetDao()
    // --- Auto Expense Tracking DAOs ---

    @Provides
    fun provideTransactionDao(db: AppDatabase): TransactionDao = db.transactionDao()

    @Provides
    fun provideBankBalanceDao(db: AppDatabase): BankBalanceDao = db.bankBalanceDao()

    @Provides
    fun provideWidgetConfigDao(db: AppDatabase): WidgetConfigDao = db.widgetConfigDao()

    @Provides
    fun provideDebtDao(db: AppDatabase): DebtDao = db.debtDao()

    @Provides
    fun provideAccountDao(db: AppDatabase): AccountDao = db.accountDao()

    @Provides
    fun provideSplitExpenseDao(db: AppDatabase): SplitExpenseDao = db.splitExpenseDao()

    @Provides
    fun provideRecurringSubscriptionDao(db: AppDatabase): RecurringSubscriptionDao = db.recurringSubscriptionDao()

    @Provides
    @Singleton
    fun provideWidgetConfigSeeder(widgetConfigDao: WidgetConfigDao): WidgetConfigSeeder {
        return WidgetConfigSeeder(widgetConfigDao)
    }

    // --- DataStore Preferences ---

    @Provides
    @Singleton
    fun provideBankPreferences(@ApplicationContext context: Context): BankPreferences {
        return BankPreferences(context)
    }

    @Provides
    @Singleton
    fun provideSyncPreferences(@ApplicationContext context: Context): SyncPreferences {
        return SyncPreferences(context)
    }

    @Provides
    @Singleton
    fun provideSecurityPreferences(@ApplicationContext context: Context): com.finfree.app.data.security.SecurityPreferences {
        return com.finfree.app.data.security.SecurityPreferences(context)
    }

    @Provides
    @Singleton
    fun provideLocationService(@ApplicationContext context: Context): com.finfree.app.data.location.LocationService {
        return com.finfree.app.data.location.LocationService(context)
    }

    // --- Repository ---

    @Provides
    @Singleton
    fun provideTransactionRepository(
        transactionDao: TransactionDao,
        bankBalanceDao: BankBalanceDao,
        accountDao: AccountDao,
        expenseDao: ExpenseDao
    ): TransactionRepository {
        return TransactionRepository(transactionDao, bankBalanceDao, accountDao, expenseDao)
    }

    @Provides
    @Singleton
    fun provideRecurringSubscriptionRepository(
        subscriptionDao: RecurringSubscriptionDao
    ): com.finfree.app.data.repository.RecurringSubscriptionRepository {
        return com.finfree.app.data.repository.RecurringSubscriptionRepository(subscriptionDao)
    }

    @Provides
    fun provideGoalDao(db: AppDatabase): GoalDao = db.goalDao()

    @Provides
    fun provideGoalContributionDao(db: AppDatabase): GoalContributionDao = db.goalContributionDao()

    // --- Family DAOs ---

    @Provides
    fun provideFamilyMemberDao(db: AppDatabase): com.finfree.app.data.local.dao.FamilyMemberDao =
        db.familyMemberDao()

    @Provides
    fun provideFamilyInviteDao(db: AppDatabase): com.finfree.app.data.local.dao.FamilyInviteDao =
        db.familyInviteDao()

    // --- Family Preferences & Repository ---

    @Provides
    @Singleton
    fun provideFamilyPreferences(
        @ApplicationContext context: Context
    ): com.finfree.app.data.preferences.FamilyPreferences =
        com.finfree.app.data.preferences.FamilyPreferences(context)

    @Provides
    @Singleton
    fun provideFamilyRepository(
        familyMemberDao: com.finfree.app.data.local.dao.FamilyMemberDao,
        familyInviteDao: com.finfree.app.data.local.dao.FamilyInviteDao,
        familyPreferences: com.finfree.app.data.preferences.FamilyPreferences
    ): com.finfree.app.data.repository.FamilyRepository =
        com.finfree.app.data.repository.FamilyRepository(familyMemberDao, familyInviteDao, familyPreferences)

    // --- Strict Mode & Budget Chat ---

    @Provides
    fun provideStrictModeDao(db: AppDatabase): com.finfree.app.data.local.dao.StrictModeDao =
        db.strictModeDao()

    @Provides
    fun provideBudgetChatSessionDao(db: AppDatabase): com.finfree.app.data.local.dao.BudgetChatSessionDao =
        db.budgetChatSessionDao()

    @Provides
    @Singleton
    fun provideStrictModePreferences(
        @ApplicationContext context: Context
    ): com.finfree.app.data.preferences.StrictModePreferences =
        com.finfree.app.data.preferences.StrictModePreferences(context)
}
