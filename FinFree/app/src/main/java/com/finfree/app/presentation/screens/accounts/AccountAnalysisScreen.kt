package com.finfree.app.presentation.screens.accounts

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.finfree.app.data.local.entity.BankTransactionEntity
import com.finfree.app.presentation.theme.*

// Vico Charts Imports
import com.patrykandpatrick.vico.compose.axis.horizontal.rememberBottomAxis
import com.patrykandpatrick.vico.compose.axis.vertical.rememberStartAxis
import com.patrykandpatrick.vico.compose.chart.Chart
import com.patrykandpatrick.vico.compose.chart.line.lineChart
import com.patrykandpatrick.vico.core.entry.ChartEntryModelProducer
import com.patrykandpatrick.vico.core.entry.FloatEntry
import com.patrykandpatrick.vico.core.axis.AxisPosition
import com.patrykandpatrick.vico.core.axis.formatter.AxisValueFormatter
import com.patrykandpatrick.vico.compose.style.ProvideChartStyle
import com.patrykandpatrick.vico.compose.style.currentChartStyle

// Colors matching the UI Mockup
private val DarkPurpleBg = Color(0xFF140E1B)
private val CardBg = Color(0xFF3B3542)
private val LightBlob = Color(0xFF4A4254)
private val SelectedPurple = Color(0xFF53437A)
private val OutlinePurple = Color(0xFF5A5266)
private val ChartBg = Color(0xFF26222D)
private val SummaryLeftBg = Color(0xFF53437A)
private val SummaryRightBg = Color(0xFFD3F8D7)
private val SummaryRightText = Color(0xFF0F5A1C)
private val CustomCalendarIcon = Color(0xFF42A5F5)

private val ChartGreen = Color(0xFF4CAF50)
private val ChartRed = Color(0xFFEF5350)
private val ChartGreenAlpha = Color(0xFF4CAF50).copy(alpha = 0.15f)
private val ChartRedAlpha = Color(0xFFEF5350).copy(alpha = 0.15f)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountAnalysisScreen(
    accountId: String,
    onBack: () -> Unit,
    viewModel: AccountAnalysisViewModel = hiltViewModel()
) {
    val account by viewModel.account.collectAsState()
    val selectedPeriod by viewModel.selectedPeriod.collectAsState()
    val selectedChartType by viewModel.selectedChartType.collectAsState()
    val selectedFilter by viewModel.selectedFilter.collectAsState()
    val chartData by viewModel.chartData.collectAsState()
    val totalIncome by viewModel.totalIncome.collectAsState()
    val totalExpense by viewModel.totalExpense.collectAsState()
    val netFlow by viewModel.netFlow.collectAsState()
    val filteredTransactions by viewModel.filteredTransactions.collectAsState()

    Scaffold(
        containerColor = DarkPurpleBg,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        account?.name ?: "Account Analysis",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DarkPurpleBg
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            // ===== CARD PREVIEW =====
            item {
                account?.let { acc ->
                    MiniCardPreview(acc.name, acc.balance, totalIncome, totalExpense)
                }
            }

            // ===== SPENDING TREND =====
            item {
                SpendingTrendSection(
                    selectedPeriod = selectedPeriod,
                    onPeriodSelect = viewModel::selectPeriod,
                    selectedChartType = selectedChartType,
                    onChartTypeSelect = viewModel::selectChartType,
                    chartData = chartData,
                    totalIncome = totalIncome,
                    totalExpense = totalExpense,
                    netFlow = netFlow
                )
            }

            // ===== TRANSACTION FILTER TABS =====
            item {
                TransactionFilterTabs(
                    selectedFilter = selectedFilter,
                    onFilterSelect = viewModel::selectFilter
                )
            }

            // ===== TRANSACTION LIST =====
            if (filteredTransactions.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("📭", fontSize = 32.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "No transactions found",
                                color = TextSecondary,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            } else {
                items(filteredTransactions) { txn ->
                    TransactionItem(txn)
                }
            }
        }
    }
}

// =====================================================
// MINI CARD PREVIEW
// =====================================================

@Composable
private fun MiniCardPreview(bankName: String, balance: Double, totalIncome: Double, totalExpense: Double) {
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = CardBg,
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Background blobs
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = LightBlob.copy(alpha = 0.4f),
                    radius = size.width * 0.4f,
                    center = Offset(size.width * 0.9f, size.height * 0.1f)
                )
                drawCircle(
                    color = LightBlob.copy(alpha = 0.2f),
                    radius = size.width * 0.6f,
                    center = Offset(size.width * 0.1f, size.height * 1.2f)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
            ) {
                // Top row with Icon and BankName
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color(0xFF234B35), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.List,
                            contentDescription = null,
                            tint = Color(0xFF45C06A),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        bankName,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                // Bottom row with balance and income/expense
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(
                            "Current Balance",
                            color = Color.White.copy(alpha = 0.6f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            "₹${String.format("%,.0f", balance)}",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 32.sp
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            "+₹${String.format("%,.0f", totalIncome)}",
                            color = ChartGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            "-₹${String.format("%,.0f", totalExpense)}",
                            color = ChartRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

// =====================================================
// SPENDING TREND SECTION
// =====================================================

@Composable
private fun SpendingTrendSection(
    selectedPeriod: TimePeriod,
    onPeriodSelect: (TimePeriod) -> Unit,
    selectedChartType: ChartDataType,
    onChartTypeSelect: (ChartDataType) -> Unit,
    chartData: List<ChartDataPoint>,
    totalIncome: Double,
    totalExpense: Double,
    netFlow: Double
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Spending Trend",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            Icon(
                Icons.Default.Info,
                contentDescription = "Info",
                tint = TextSecondary,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Time period tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TimePeriod.values().forEach { period ->
                val isSelected = selectedPeriod == period
                val bgColor by animateColorAsState(
                    if (isSelected) SelectedPurple else Color.Transparent,
                    tween(200)
                )

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = bgColor,
                    border = if (!isSelected) androidx.compose.foundation.BorderStroke(1.dp, OutlinePurple) else null,
                    modifier = Modifier.clickable { onPeriodSelect(period) }
                ) {
                    if (period == TimePeriod.CUSTOM) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.CalendarMonth,
                                contentDescription = null,
                                tint = CustomCalendarIcon,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "Custom",
                                color = if (isSelected) Color.White else TextSecondary,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    } else {
                        Text(
                            period.label,
                            color = if (isSelected) Color.White else TextSecondary,
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Chart Data Type tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ChartDataType.values().forEach { type ->
                val isSelected = selectedChartType == type
                val bgColor by animateColorAsState(
                    if (isSelected) SelectedPurple else Color.Transparent,
                    tween(200)
                )

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = bgColor,
                    border = if (!isSelected) androidx.compose.foundation.BorderStroke(1.dp, OutlinePurple) else null,
                    modifier = Modifier.clickable { onChartTypeSelect(type) }
                ) {
                    Text(
                        type.label,
                        color = if (isSelected) Color.White else TextSecondary,
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Chart area
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = ChartBg,
            modifier = Modifier.fillMaxWidth().height(220.dp)
        ) {
            if (chartData.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No data to chart", color = Color.White.copy(alpha=0.7f), fontSize = 13.sp)
                }
            } else {
                TrendChart(
                    data = chartData,
                    selectedChartType = selectedChartType,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Summary cards (Avg Daily Spend, Net Flow)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val days = if (selectedPeriod.days > 0) selectedPeriod.days else 30
            val avgDaily = totalExpense / days

            // Avg Daily Spend Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SummaryLeftBg,
                modifier = Modifier.weight(1f).height(80.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("Avg Daily Spend", color = Color.White.copy(alpha=0.8f), fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "₹${String.format("%,.0f", avgDaily)}",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
            }

            // Net Flow Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SummaryRightBg,
                modifier = Modifier.weight(1f).height(80.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("Net Flow", color = SummaryRightText.copy(alpha=0.8f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "₹${String.format("%,.0f", netFlow)}",
                        color = SummaryRightText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
            }
        }
    }
}

// =====================================================
// TREND CHART (Vico Line Chart)
// =====================================================

@Composable
private fun TrendChart(
    data: List<ChartDataPoint>,
    selectedChartType: ChartDataType,
    modifier: Modifier = Modifier
) {
    if (data.isEmpty()) return

    val producer = remember { ChartEntryModelProducer() }
    
    LaunchedEffect(data, selectedChartType) {
        val entries = data.mapIndexed { index, point ->
            val value = when (selectedChartType) {
                ChartDataType.INCOME -> point.income
                ChartDataType.EXPENSE -> point.expense
                ChartDataType.NET_FLOW -> point.netFlow // can be negative, Vico supports negatives nicely
            }
            FloatEntry(x = index.toFloat(), y = value.toFloat())
        }
        producer.setEntries(entries)
    }

    val lineColor = when (selectedChartType) {
        ChartDataType.INCOME -> ChartGreen
        ChartDataType.EXPENSE -> ChartRed
        ChartDataType.NET_FLOW -> CustomCalendarIcon
    }

    val bottomAxisValueFormatter = AxisValueFormatter<AxisPosition.Horizontal.Bottom> { value, _ ->
        val index = value.toInt()
        if (index in data.indices) data[index].label else ""
    }

    val startAxisValueFormatter = AxisValueFormatter<AxisPosition.Vertical.Start> { value, _ ->
        if (value >= 1000) {
            "₹${String.format("%.1fk", value / 1000f)}"
        } else {
            "₹${value.toInt()}"
        }
    }

    // Apply basic styling to the Vico chart
    Chart(
        chart = lineChart(
            lines = listOf(
                com.patrykandpatrick.vico.compose.chart.line.lineSpec(
                    lineColor = lineColor,
                    lineBackgroundShader = com.patrykandpatrick.vico.compose.component.shape.shader.verticalGradient(
                        colors = arrayOf(
                            lineColor.copy(alpha = 0.4f),
                            lineColor.copy(alpha = 0.0f)
                        )
                    )
                )
            )
        ),
        chartModelProducer = producer,
        startAxis = rememberStartAxis(
            valueFormatter = startAxisValueFormatter,
            label = com.patrykandpatrick.vico.compose.component.textComponent(
                color = TextSecondary,
                textSize = 10.sp
            ),
            guideline = com.patrykandpatrick.vico.compose.component.lineComponent(
                color = Color.White.copy(alpha = 0.05f),
                thickness = 1.dp
            )
        ),
        bottomAxis = rememberBottomAxis(
            valueFormatter = bottomAxisValueFormatter,
            label = com.patrykandpatrick.vico.compose.component.textComponent(
                color = TextSecondary,
                textSize = 10.sp
            ),
            guideline = null
        ),
        modifier = modifier.padding(16.dp)
    )
}

// =====================================================
// TRANSACTION FILTER TABS
// =====================================================

@Composable
private fun TransactionFilterTabs(
    selectedFilter: TxnFilter,
    onFilterSelect: (TxnFilter) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            "Transactions",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )
    }

    Spacer(modifier = Modifier.height(12.dp))

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        TxnFilter.values().forEach { filter ->
            val isSelected = selectedFilter == filter
            val bgColor by animateColorAsState(
                if (isSelected) SelectedPurple else Color.Transparent,
                tween(200)
            )

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = bgColor,
                border = if (!isSelected) androidx.compose.foundation.BorderStroke(1.dp, OutlinePurple) else null,
                modifier = Modifier.clickable { onFilterSelect(filter) }
            ) {
                Text(
                    filter.label,
                    color = if (isSelected) Color.White else TextSecondary,
                    fontSize = 13.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )
            }
        }
    }
}

// =====================================================
// TRANSACTION ITEM
// =====================================================

@Composable
private fun TransactionItem(txn: BankTransactionEntity) {
    val isIncome = txn.type == "INCOME"
    val color = if (isIncome) ChartGreen else ChartRed
    val bgColor = if (isIncome) ChartGreenAlpha else ChartRedAlpha
    val icon = if (isIncome) Icons.Default.ArrowDownward else Icons.Default.ArrowUpward
    val prefix = if (isIncome) "+" else "-"

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardBg,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(bgColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, txn.type, tint = color, modifier = Modifier.size(20.dp))
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Details
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    if (isIncome) "Credited" else "Debited",
                    color = Color.White,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp
                )
                Text(
                    "${txn.date} • ${txn.time}",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
                if (txn.rawMessage.isNotBlank()) {
                    Text(
                        txn.rawMessage.take(60) + if (txn.rawMessage.length > 60) "..." else "",
                        color = TextSecondary.copy(alpha = 0.6f),
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Amount
            Text(
                "${prefix}₹${String.format("%,.2f", txn.amount)}",
                color = color,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }
    }
}
