package com.finfree.app.presentation.screens.expenses

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.finfree.app.presentation.components.ExpenseRow
import com.finfree.app.presentation.components.FinFreeEmptyState
import com.finfree.app.presentation.components.ShimmerListItem
import com.finfree.app.presentation.components.formatAmount
import com.finfree.app.presentation.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseListScreen(
    viewModel: ExpenseListViewModel = hiltViewModel(),
    onExpenseClick: (String) -> Unit = {},
    onOpenEntry: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsState()

    val emojiMap = mapOf(
        "Food & Dining" to "🍕", "Shopping" to "🛍️", "Transport" to "🚗",
        "Entertainment" to "🎬", "Bills & Utilities" to "💡", "Health" to "💊",
        "Education" to "📚", "Other" to "📦"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Expenses",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp
            )
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(onClick = { /* Search */ }) {
                    Icon(Icons.Default.Search, "Search", tint = TextSecondary)
                }
                IconButton(onClick = { /* Filter */ }) {
                    Icon(Icons.Default.List, "Filter", tint = TextSecondary)
                }
            }
        }

        // Month selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            state.months.take(3).forEach { month ->
                val isSelected = state.selectedMonth == month
                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.selectMonth(month) },
                    label = { Text(month, fontSize = 13.sp) },
                    shape = RoundedCornerShape(20.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = EmeraldPrimary.copy(alpha = 0.15f),
                        selectedLabelColor = EmeraldPrimary,
                        containerColor = DarkSurfaceVariant.copy(alpha = 0.5f),
                        labelColor = TextSecondary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        borderColor = Color.Transparent,
                        selectedBorderColor = EmeraldPrimary,
                        enabled = true,
                        selected = isSelected
                    )
                )
            }
        }

        // Monthly total
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Total Spent", color = TextSecondary, fontSize = 13.sp)
                    Text(
                        "₹${formatAmount(state.monthlyTotal)}",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp
                    )
                }
            }
        }

        // Expense groups, loading shimmer, or empty state
        if (state.isLoading) {
            // Shimmer loading
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
                repeat(6) {
                    ShimmerListItem()
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        } else if (state.expenseGroups.isEmpty()) {
            // Empty state with Lottie support
            Box(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentAlignment = Alignment.Center
            ) {
                FinFreeEmptyState(
                    lottieAsset = "empty_expenses.json",
                    fallbackEmoji = "💸",
                    title = "No Expenses Yet",
                    subtitle = "Start adding expenses to track your spending and build better financial habits",
                    actionLabel = "Add Expense",
                    onAction = onOpenEntry
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp)
            ) {
                state.expenseGroups.forEach { group ->
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = group.dateLabel,
                                color = TextSecondary,
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "- ₹${formatAmount(group.totalAmount)}",
                                color = StatusError.copy(alpha = 0.7f),
                                fontSize = 14.sp
                            )
                        }
                    }
                    items(group.expenses) { expense ->
                        ExpenseRow(
                            emoji = emojiMap[expense.category] ?: "📦",
                            category = expense.category,
                            merchant = expense.note,
                            amount = expense.amount,
                            time = expense.date,
                            locationName = expense.locationName,
                            modifier = Modifier.padding(vertical = 4.dp),
                            onClick = { onExpenseClick(expense.id) }
                        )
                    }
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
                item {
                    Spacer(modifier = Modifier.height(80.dp)) // Bottom nav padding
                }
            }
        }
    }
}
