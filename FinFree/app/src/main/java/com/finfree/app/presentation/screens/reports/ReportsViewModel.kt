package com.finfree.app.presentation.screens.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finfree.app.data.local.dao.CategorySpending
import com.finfree.app.data.local.dao.ExpenseDao
import com.finfree.app.data.local.entity.ExpenseEntity
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

data class ReportsUiState(
    val totalIncome: Int = 0,
    val totalExpense: Int = 0,
    val savings: Int = 0,
    val categoryBreakdown: List<CategorySpending> = emptyList(),
    val recentExpenses: List<ExpenseEntity> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class ReportsViewModel @Inject constructor(
    private val expenseDao: ExpenseDao
) : ViewModel() {

    private val userId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    private val fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    private val _period = MutableStateFlow("This Month")
    val period: StateFlow<String> = _period.asStateFlow()

    private val _uiState = MutableStateFlow(ReportsUiState())
    val uiState: StateFlow<ReportsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            _period.collect { loadData(it) }
        }
    }

    fun setPeriod(p: String) { _period.value = p }

    private fun loadData(period: String) {
        if (userId.isEmpty()) { _uiState.value = ReportsUiState(isLoading = false); return }
        val today = LocalDate.now()
        val (start, end) = when (period) {
            "This Week" -> today.minusDays(today.dayOfWeek.value.toLong() - 1) to today
            "3 Months"  -> today.minusMonths(3).withDayOfMonth(1) to today
            "Year"      -> today.withDayOfYear(1) to today
            else        -> today.withDayOfMonth(1) to today  // This Month
        }
        val startStr = start.format(fmt)
        val endStr   = end.format(fmt)

        viewModelScope.launch {
            expenseDao.getExpensesByDateRange(userId, startStr, endStr)
                .collect { expenses ->
                    val income  = expenses.filter { it.type == "income" }.sumOf { it.amount }
                    val expense = expenses.filter { it.type != "income" }.sumOf { it.amount }
                    val cats    = expenses
                        .filter { it.type != "income" }
                        .groupBy { it.category }
                        .map { (cat, list) -> CategorySpending(cat, list.sumOf { it.amount }) }
                        .sortedByDescending { it.total }
                    _uiState.value = ReportsUiState(
                        totalIncome = income,
                        totalExpense = expense,
                        savings = (income - expense).coerceAtLeast(0),
                        categoryBreakdown = cats,
                        recentExpenses = expenses.take(10),
                        isLoading = false
                    )
                }
        }
    }
}
