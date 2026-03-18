package com.finfree.app.presentation.screens.expenses

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finfree.app.data.auth.FirebaseAuthHelper
import com.finfree.app.data.local.dao.ExpenseDao
import com.finfree.app.data.local.entity.ExpenseEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import javax.inject.Inject

data class ExpenseGroupUi(
    val dateLabel: String,
    val totalAmount: Int,
    val expenses: List<ExpenseEntity>
)

data class ExpenseListUiState(
    val months: List<String> = emptyList(),
    val selectedMonth: String = "",
    val expenseGroups: List<ExpenseGroupUi> = emptyList(),
    val monthlyTotal: Int = 0,
    val isLoading: Boolean = true
)

@HiltViewModel
class ExpenseListViewModel @Inject constructor(
    private val expenseDao: ExpenseDao,
    private val authHelper: FirebaseAuthHelper
) : ViewModel() {

    private val userId get() = authHelper.currentUser?.uid ?: ""
    private val today = LocalDate.now()
    private val dateFormatter = DateTimeFormatter.ofPattern("dd MMM")

    private val monthsList = listOf(
        today.format(DateTimeFormatter.ofPattern("MMM yyyy")),
        today.minusMonths(1).format(DateTimeFormatter.ofPattern("MMM yyyy")),
        today.minusMonths(2).format(DateTimeFormatter.ofPattern("MMM yyyy"))
    )

    private val _uiState = MutableStateFlow(ExpenseListUiState(
        months = monthsList,
        selectedMonth = monthsList.first()
    ))
    val uiState: StateFlow<ExpenseListUiState> = _uiState.asStateFlow()

    init {
        loadExpenses(0)
    }

    fun selectMonth(monthLabel: String) {
        val index = monthsList.indexOf(monthLabel).coerceAtLeast(0)
        _uiState.update { it.copy(selectedMonth = monthLabel) }
        loadExpenses(index)
    }

    private fun loadExpenses(monthOffset: Int) {
        viewModelScope.launch {
            val targetMonth = today.minusMonths(monthOffset.toLong())
            val startDate = targetMonth.with(TemporalAdjusters.firstDayOfMonth()).format(DateTimeFormatter.ISO_DATE)
            val endDate = targetMonth.with(TemporalAdjusters.lastDayOfMonth()).format(DateTimeFormatter.ISO_DATE)

            expenseDao.getExpensesByDateRange(userId, startDate, endDate).collect { expenses ->
                val grouped = expenses.groupBy { it.date }
                    .map { (date, items) ->
                        val localDate = LocalDate.parse(date)
                        val label = when {
                            localDate == today -> "Today, ${localDate.format(dateFormatter)}"
                            localDate == today.minusDays(1) -> "Yesterday, ${localDate.format(dateFormatter)}"
                            else -> localDate.format(dateFormatter)
                        }
                        ExpenseGroupUi(
                            dateLabel = label,
                            totalAmount = items.sumOf { it.amount },
                            expenses = items
                        )
                    }
                    .sortedByDescending { it.expenses.firstOrNull()?.date }

                _uiState.update {
                    it.copy(
                        expenseGroups = grouped,
                        monthlyTotal = expenses.sumOf { e -> e.amount },
                        isLoading = false
                    )
                }
            }
        }
    }
}
