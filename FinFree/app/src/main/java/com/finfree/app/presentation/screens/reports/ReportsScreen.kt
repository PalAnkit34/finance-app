package com.finfree.app.presentation.screens.reports

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.finfree.app.data.local.dao.CategorySpending
import com.finfree.app.presentation.components.FinFreeTopBar
import com.finfree.app.presentation.theme.*

@Composable
fun ReportsScreen(
    onNavigateToRoute: (String) -> Unit = {},
    viewModel: ReportsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val period  by viewModel.period.collectAsState()
    val periods = listOf("This Week", "This Month", "3 Months", "Year")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground),
        contentPadding = PaddingValues(bottom = 100.dp)
    ) {
        item {
            FinFreeTopBar(
                title = "Reports",
                subtitle = "Your financial insights at a glance"
            )
        }

        // Period selector
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                periods.forEach { p ->
                    FilterChip(
                        selected = period == p,
                        onClick = { viewModel.setPeriod(p) },
                        label = { Text(p, fontSize = 12.sp) },
                        shape = RoundedCornerShape(20.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldPrimary.copy(alpha = 0.2f),
                            selectedLabelColor = EmeraldPrimary,
                            containerColor = DarkSurface,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            borderColor = Color.Transparent,
                            selectedBorderColor = EmeraldPrimary,
                            enabled = true, selected = period == p
                        )
                    )
                }
            }
        }

        // Stat cards
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ReportStatCard("Income",  "₹${uiState.totalIncome}",  Icons.Default.TrendingUp,  EmeraldPrimary,           Modifier.weight(1f))
                    ReportStatCard("Expense", "₹${uiState.totalExpense}", Icons.Default.TrendingDown, Color(0xFFEF5350),       Modifier.weight(1f))
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ReportStatCard("Savings",     "₹${uiState.savings}",                  Icons.Default.Savings,  Color(0xFF42A5F5), Modifier.weight(1f))
                    ReportStatCard("Transactions", "${uiState.recentExpenses.size}",       Icons.Default.Receipt,  Color(0xFFFFCA28), Modifier.weight(1f))
                }
                Spacer(Modifier.height(24.dp))
            }
        }

        // Category breakdown header
        item {
            Text(
                "Category Breakdown",
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                fontSize = 18.sp,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(Modifier.height(12.dp))
        }

        if (uiState.isLoading) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = EmeraldPrimary)
                }
            }
        } else if (uiState.categoryBreakdown.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = DarkSurface
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.BarChart, null, tint = TextSecondary, modifier = Modifier.size(48.dp))
                            Spacer(Modifier.height(12.dp))
                            Text("No Spending Data Yet", color = TextSecondary, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                            Spacer(Modifier.height(4.dp))
                            Text("Add transactions to see breakdown", color = TextSecondary.copy(alpha = 0.6f), fontSize = 13.sp)
                        }
                    }
                }
            }
        } else {
            val maxVal = uiState.categoryBreakdown.maxOf { it.total }.toFloat().coerceAtLeast(1f)
            items(uiState.categoryBreakdown) { cat ->
                CategoryBreakdownRow(cat, maxVal)
            }
        }

        // Recent transactions
        if (uiState.recentExpenses.isNotEmpty()) {
            item {
                Spacer(Modifier.height(24.dp))
                Text(
                    "Recent Transactions",
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
                Spacer(Modifier.height(8.dp))
            }
            items(uiState.recentExpenses) { tx ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = DarkSurface
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(tx.category, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Text(tx.note ?: tx.date, color = TextSecondary, fontSize = 12.sp)
                        }
                        Text(
                            text = if (tx.type == "income") "+₹${tx.amount}" else "-₹${tx.amount}",
                            color = if (tx.type == "income") EmeraldPrimary else Color(0xFFEF5350),
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryBreakdownRow(cat: CategorySpending, maxVal: Float) {
    val fraction = (cat.total.toFloat() / maxVal).coerceIn(0f, 1f)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(cat.category, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text("₹${cat.total}", color = Color(0xFFEF5350), fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(4.dp))
        Box(modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)).background(DarkSurface)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(EmeraldPrimary)
            )
        }
    }
}

@Composable
private fun ReportStatCard(
    title: String,
    amount: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(modifier = modifier, shape = RoundedCornerShape(16.dp), color = DarkSurface) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(32.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = color.copy(alpha = 0.15f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(icon, contentDescription = title, tint = color, modifier = Modifier.size(18.dp))
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(title, color = TextSecondary, fontSize = 13.sp)
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(amount, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 20.sp)
        }
    }
}
