package com.finfree.app.presentation.screens.budget

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finfree.app.data.local.dao.BudgetDao
import com.finfree.app.data.local.dao.CategorySpending
import com.finfree.app.data.local.dao.ExpenseDao
import com.finfree.app.data.local.entity.BudgetEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.UUID
import javax.inject.Inject

data class BudgetCategoryItem(
    val budget: BudgetEntity,
    val spent: Int,
    val percentage: Float   // 0f..1f+
)

data class BudgetUiState(
    val budgets: List<BudgetCategoryItem> = emptyList(),
    val totalBudget: Int = 0,
    val totalSpent: Int = 0,
    val totalRemaining: Int = 0,
    val budgetHealth: Float = 0f,        // 0..1 (day% vs spend%)
    val healthStatus: HealthStatus = HealthStatus.GOOD,
    val categorySpending: List<CategorySpending> = emptyList(),
    val currentMonth: String = "",
    val isLoading: Boolean = true
)

enum class HealthStatus { GOOD, WARNING, DANGER }

@HiltViewModel
class BudgetViewModel @Inject constructor(
    private val budgetDao: BudgetDao,
    private val expenseDao: ExpenseDao
) : ViewModel() {

    private val _uiState = MutableStateFlow(BudgetUiState())
    val uiState: StateFlow<BudgetUiState> = _uiState.asStateFlow()

    private val currentMonth: String
        get() = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"))

    init {
        loadBudgets()
    }

    fun loadBudgets() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, currentMonth = currentMonth) }

            val today = LocalDate.now()
            val monthStart = today.withDayOfMonth(1).format(DateTimeFormatter.ISO_DATE)
            val monthEnd = today.withDayOfMonth(today.lengthOfMonth()).format(DateTimeFormatter.ISO_DATE)

            // Collect budgets as Flow
            budgetDao.getBudgets("current_user", currentMonth).collect { budgets ->
                // Get spending per category
                val categorySpending = expenseDao.getSpendingByCategory("current_user", monthStart, monthEnd)
                val spendingMap = categorySpending.associate { it.category to it.total }

                val items = budgets.map { budget ->
                    val spent = spendingMap[budget.category] ?: 0
                    val pct = if (budget.amount > 0) spent.toFloat() / budget.amount else 0f
                    BudgetCategoryItem(budget = budget, spent = spent, percentage = pct)
                }

                val totalBudget = budgets.sumOf { it.amount }
                val totalSpent = items.sumOf { it.spent }
                val remaining = totalBudget - totalSpent

                // Budget health: compare day-of-month % vs spend %
                val dayOfMonth = today.dayOfMonth.toFloat()
                val daysInMonth = today.lengthOfMonth().toFloat()
                val dayPct = dayOfMonth / daysInMonth
                val spendPct = if (totalBudget > 0) totalSpent.toFloat() / totalBudget else 0f

                val health = if (spendPct <= 0f) 1f
                    else (dayPct / spendPct).coerceIn(0f, 1f)

                val status = when {
                    spendPct > 1f -> HealthStatus.DANGER
                    spendPct > dayPct * 1.2f -> HealthStatus.WARNING
                    else -> HealthStatus.GOOD
                }

                _uiState.update {
                    it.copy(
                        budgets = items.sortedByDescending { item -> item.percentage },
                        totalBudget = totalBudget,
                        totalSpent = totalSpent,
                        totalRemaining = remaining,
                        budgetHealth = health,
                        healthStatus = status,
                        categorySpending = categorySpending,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun addBudget(category: String, emoji: String, color: String, amount: Int, isCustom: Boolean, startDate: String, endDate: String) {
        viewModelScope.launch {
            val budget = BudgetEntity(
                id = UUID.randomUUID().toString(),
                userId = "current_user",
                category = category,
                emoji = emoji,
                color = color,
                amount = amount,
                month = currentMonth,
                startDate = if (isCustom) startDate else "",
                endDate = if (isCustom) endDate else "",
                isCustomPeriod = isCustom
            )
            budgetDao.insertBudget(budget)
        }
    }

    fun deleteBudget(budget: BudgetEntity) {
        viewModelScope.launch {
            budgetDao.deleteBudget(budget)
        }
    }
}
