package com.finfree.app.presentation.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finfree.app.data.auth.FirebaseAuthHelper
import com.finfree.app.data.local.dao.ExpenseDao
import com.finfree.app.data.local.entity.ExpenseEntity
import com.finfree.app.data.sync.SyncManager
import com.finfree.app.data.sync.SyncPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID
import javax.inject.Inject
import com.finfree.app.data.notifications.EngagementTracker

/**
 * ViewModel that handles saving expenses and goals from AppNavGraph callbacks.
 * Injects DAOs, auth, and sync preferences.
 *
 * Data is ALWAYS saved to Room (local) first.
 * If cloud sync is enabled in user preferences → also push to Supabase.
 */
@HiltViewModel
class DataSaveViewModel @Inject constructor(
    internal val expenseDao: ExpenseDao,
    private val authHelper: FirebaseAuthHelper,
    private val syncManager: SyncManager,
    private val syncPreferences: SyncPreferences
) : ViewModel() {

    private val userId get() = authHelper.currentUser?.uid ?: "local_user"

    /**
     * Save a new expense to Room. If cloud sync enabled, also push to Supabase.
     */
    fun saveExpense(amount: Int, category: String, note: String, paymentMethod: String, lat: Double? = null, lng: Double? = null, locationName: String? = null) {
        viewModelScope.launch {
            val expense = ExpenseEntity(
                id = UUID.randomUUID().toString(),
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
    fun saveIncome(amount: Int, category: String, note: String, paymentMethod: String) {
        viewModelScope.launch {
            val income = ExpenseEntity(
                id = UUID.randomUUID().toString(),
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

            // Track engagement event
            EngagementTracker.trackIncomeAdded(amount.toDouble(), category)

            if (syncPreferences.isCloudSyncEnabled.first()) {
                syncManager.syncExpenses()
            }
        }
    }

    /**
     * Update an existing expense/income in Room.
     */
    fun updateExpense(id: String, amount: Int, category: String, note: String, paymentMethod: String, type: String = "expense") {
        viewModelScope.launch {
            val existing = expenseDao.getExpenseById(id)
            if (existing != null) {
                val updated = existing.copy(
                    amount = amount,
                    category = category,
                    note = note,
                    paymentMethod = paymentMethod,
                    type = type,
                    isSynced = false
                )
                expenseDao.insertExpense(updated) // REPLACE on conflict
            }
        }
    }
}
