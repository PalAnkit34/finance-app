package com.finfree.app.presentation.screens.insights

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

data class CategorySlice(
    val label: String,
    val emoji: String,
    val amount: Int
)

data class DailySpendPoint(
    val day: String,
    val amount: Int
)

@HiltViewModel
class InsightsViewModel @Inject constructor(
    private val expenseDao: ExpenseDao,
    private val authHelper: FirebaseAuthHelper
) : ViewModel() {

    private val userId get() = authHelper.currentUser?.uid ?: ""
    private val today = LocalDate.now()

    private val _selectedPeriod = MutableStateFlow("This Month")
    val selectedPeriod: StateFlow<String> = _selectedPeriod

    private val _slices = MutableStateFlow<List<CategorySlice>>(emptyList())
    val slices: StateFlow<List<CategorySlice>> = _slices

    private val _totalSpent = MutableStateFlow(0)
    val totalSpent: StateFlow<Int> = _totalSpent

    private val _dailySpending = MutableStateFlow<List<DailySpendPoint>>(emptyList())
    val dailySpending: StateFlow<List<DailySpendPoint>> = _dailySpending

    init {
        loadInsights("This Month")
    }

    fun selectPeriod(period: String) {
        _selectedPeriod.value = period
        loadInsights(period)
    }

    private fun loadInsights(period: String) {
        viewModelScope.launch {
            val (startDate, endDate) = getDateRange(period)

            // Category breakdown
            val categorySpending = expenseDao.getSpendingByCategory(userId, startDate, endDate)
            _slices.value = categorySpending.map { cs ->
                CategorySlice(
                    label = cs.category,
                    emoji = categoryEmoji(cs.category),
                    amount = cs.total
                )
            }
            _totalSpent.value = categorySpending.sumOf { it.total }

            // Daily spending trend
            expenseDao.getExpensesByDateRange(userId, startDate, endDate).collect { expenses ->
                val grouped = expenses.groupBy { it.date }
                    .map { (date, items) ->
                        val localDate = LocalDate.parse(date)
                        DailySpendPoint(
                            day = localDate.dayOfMonth.toString(),
                            amount = items.sumOf { it.amount }
                        )
                    }
                    .sortedBy { it.day.toIntOrNull() ?: 0 }
                _dailySpending.value = grouped
            }
        }
    }

    private fun getDateRange(period: String): Pair<String, String> {
        val end = today.format(DateTimeFormatter.ISO_DATE)
        val start = when (period) {
            "This Week" -> today.minusWeeks(1).format(DateTimeFormatter.ISO_DATE)
            "This Month" -> today.with(TemporalAdjusters.firstDayOfMonth()).format(DateTimeFormatter.ISO_DATE)
            "3 Months" -> today.minusMonths(3).format(DateTimeFormatter.ISO_DATE)
            "6 Months" -> today.minusMonths(6).format(DateTimeFormatter.ISO_DATE)
            else -> today.with(TemporalAdjusters.firstDayOfMonth()).format(DateTimeFormatter.ISO_DATE)
        }
        return start to end
    }

    private fun categoryEmoji(category: String): String = when (category.lowercase()) {
        "food", "food & dining" -> "🍕"
        "shopping" -> "🛍️"
        "transport" -> "🚗"
        "entertainment" -> "🎬"
        "bills", "bills & utilities" -> "💡"
        "health" -> "💊"
        "education" -> "📚"
        else -> "📦"
    }
}
