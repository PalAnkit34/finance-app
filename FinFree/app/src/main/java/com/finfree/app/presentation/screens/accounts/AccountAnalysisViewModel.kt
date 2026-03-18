package com.finfree.app.presentation.screens.accounts

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finfree.app.data.local.dao.AccountDao
import com.finfree.app.data.local.dao.TransactionDao
import com.finfree.app.data.local.entity.AccountEntity
import com.finfree.app.data.local.entity.BankTransactionEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

/**
 * Time period filter for charts.
 */
enum class TimePeriod(val label: String, val days: Int) {
    WEEK("1W", 7),
    MONTH("1M", 30),
    THREE_MONTHS("3M", 90),
    CUSTOM("Custom", -1),
    ALL("All", 3650)  // ~10 years
}

/**
 * Chart data type filter.
 */
enum class ChartDataType(val label: String) {
    NET_FLOW("Net Flow"),
    INCOME("Income"),
    EXPENSE("Expense")
}

/**
 * Transaction type filter.
 */
enum class TxnFilter(val label: String) {
    ALL("All"),
    INCOME("Income"),
    EXPENSES("Expense")
}

/**
 * Data point for the spending trend chart.
 */
data class ChartDataPoint(
    val label: String,   // date label
    val income: Double,
    val expense: Double,
    val netFlow: Double  // income - expense
)

@HiltViewModel
class AccountAnalysisViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val accountDao: AccountDao,
    private val transactionDao: TransactionDao
) : ViewModel() {

    val accountId: String = savedStateHandle.get<String>("accountId") ?: ""

    // Load account entity
    val account: StateFlow<AccountEntity?> = accountDao.getAllAccounts()
        .map { list -> list.find { it.id == accountId } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // All transactions for this account (by name match)
    private val allAccountTransactions: StateFlow<List<BankTransactionEntity>> = account
        .filterNotNull()
        .flatMapLatest { acc ->
            transactionDao.getTransactionsByBank(acc.name)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Selected time period
    private val _selectedPeriod = MutableStateFlow(TimePeriod.MONTH)
    val selectedPeriod: StateFlow<TimePeriod> = _selectedPeriod.asStateFlow()

    // Selected chart data type
    private val _selectedChartType = MutableStateFlow(ChartDataType.NET_FLOW)
    val selectedChartType: StateFlow<ChartDataType> = _selectedChartType.asStateFlow()

    // Selected transaction filter
    private val _selectedFilter = MutableStateFlow(TxnFilter.ALL)
    val selectedFilter: StateFlow<TxnFilter> = _selectedFilter.asStateFlow()

    // Filtered transactions by date period
    val periodTransactions: StateFlow<List<BankTransactionEntity>> = combine(
        allAccountTransactions, _selectedPeriod
    ) { txns, period ->
        filterByPeriod(txns, period)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered transactions by type filter
    val filteredTransactions: StateFlow<List<BankTransactionEntity>> = combine(
        allAccountTransactions, _selectedFilter
    ) { txns, filter ->
        when (filter) {
            TxnFilter.ALL -> txns
            TxnFilter.INCOME -> txns.filter { it.type == "INCOME" }
            TxnFilter.EXPENSES -> txns.filter { it.type == "EXPENSE" }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Chart data points (aggregated by day)
    val chartData: StateFlow<List<ChartDataPoint>> = periodTransactions
        .map { txns -> aggregateByDay(txns) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Summary totals
    val totalIncome: StateFlow<Double> = periodTransactions
        .map { txns -> txns.filter { it.type == "INCOME" }.sumOf { it.amount } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalExpense: StateFlow<Double> = periodTransactions
        .map { txns -> txns.filter { it.type == "EXPENSE" }.sumOf { it.amount } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val netFlow: StateFlow<Double> = combine(totalIncome, totalExpense) { inc, exp ->
        inc - exp
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    fun selectPeriod(period: TimePeriod) {
        _selectedPeriod.value = period
    }

    fun selectChartType(type: ChartDataType) {
        _selectedChartType.value = type
    }

    fun selectFilter(filter: TxnFilter) {
        _selectedFilter.value = filter
    }

    private fun filterByPeriod(
        txns: List<BankTransactionEntity>,
        period: TimePeriod
    ): List<BankTransactionEntity> {
        if (period == TimePeriod.CUSTOM) return txns // Keep simple for now
        
        val cutoff = LocalDate.now().minusDays(period.days.toLong())
        val formatter = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH)
        return txns.filter { txn ->
            try {
                val txnDate = LocalDate.parse(txn.date, formatter)
                !txnDate.isBefore(cutoff)
            } catch (_: Exception) {
                true // Include if date can't be parsed
            }
        }
    }

    private fun aggregateByDay(txns: List<BankTransactionEntity>): List<ChartDataPoint> {
        val formatter = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH)
        val shortFormatter = DateTimeFormatter.ofPattern("dd/MM", Locale.ENGLISH)

        return txns
            .groupBy { it.date }
            .toSortedMap(compareBy { dateStr ->
                try {
                    LocalDate.parse(dateStr, formatter)
                } catch (_: Exception) {
                    LocalDate.MIN
                }
            })
            .map { (dateStr, dayTxns) ->
                val income = dayTxns.filter { it.type == "INCOME" }.sumOf { it.amount }
                val expense = dayTxns.filter { it.type == "EXPENSE" }.sumOf { it.amount }
                val shortLabel = try {
                    LocalDate.parse(dateStr, formatter).format(shortFormatter)
                } catch (_: Exception) {
                    dateStr.take(5)
                }
                ChartDataPoint(
                    label = shortLabel,
                    income = income,
                    expense = expense,
                    netFlow = income - expense
                )
            }
    }
}
