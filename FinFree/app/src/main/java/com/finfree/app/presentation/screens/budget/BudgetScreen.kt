package com.finfree.app.presentation.screens.budget

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.finfree.app.data.local.entity.BudgetEntity
import com.finfree.app.presentation.components.formatAmount
import com.finfree.app.presentation.theme.*

// Color tokens
private val BgDark  = Color(0xFF000000)
private val Card1   = Color(0xFF111111)
private val Card2   = Color(0xFF1A1A1A)
private val BlueA   = Color(0xFF2979FF)
private val GoldA   = Color(0xFFFFC107)
private val RedA    = Color(0xFFFF5252)
private val Em      = Color(0xFF00C96B)
private val TxtP    = Color.White
private val TxtS    = Color(0xFF9E9E9E)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetScreen(
    onBack: () -> Unit,
    onCreateBudget: () -> Unit = {},
    viewModel: BudgetViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var showAddSheet by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize().background(BgDark)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 110.dp)
        ) {
            item { BudgetTopBar(onBack = onBack, onAdd = onCreateBudget) }

            if (!state.isLoading) {
                item {
                    BudgetHeroCard(
                        totalBudget = state.totalBudget,
                        totalSpent  = state.totalSpent,
                        status      = state.healthStatus
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Category Budgets", color = TxtP, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("${state.budgets.size} active", color = Em, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
            }

            when {
                state.isLoading -> item {
                    Box(Modifier.fillMaxWidth().height(200.dp), Alignment.Center) {
                        CircularProgressIndicator(color = Em)
                    }
                }
                state.budgets.isEmpty() -> item { BudgetEmptyState(onAdd = onCreateBudget) }
                else -> {
                    items(state.budgets) { item ->
                        CategoryBudgetCard(item = item, onDeleteClick = { viewModel.deleteBudget(it) })
                        Spacer(Modifier.height(2.dp))
                    }
                }
            }
        }

        // FAB
        Box(modifier = Modifier.align(Alignment.BottomEnd).padding(24.dp)) {
            FloatingActionButton(
                onClick = onCreateBudget,
                containerColor = Em,
                contentColor = Color.White,
                shape = RoundedCornerShape(18.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Add, "New Budget", modifier = Modifier.size(20.dp))
                    Text("New Budget", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
    }

    AnimatedVisibility(visible = showAddSheet, enter = fadeIn(), exit = fadeOut()) {
        AddBudgetSheet(
            onDismiss = { showAddSheet = false },
            onSave = { category, emoji, color, amount, isCustom, start, end ->
                viewModel.addBudget(category, emoji, color, amount, isCustom, start, end)
                showAddSheet = false
            }
        )
    }
}

@Composable
private fun BudgetTopBar(onBack: () -> Unit, onAdd: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack, modifier = Modifier.size(40.dp)) {
            Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(Card2), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.ArrowBack, "Back", tint = TxtP, modifier = Modifier.size(18.dp))
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("Budget Planner", color = TxtP, fontWeight = FontWeight.Bold, fontSize = 22.sp)
            Text("Control your monthly spending", color = TxtS, fontSize = 12.sp)
        }
        IconButton(onClick = onAdd, modifier = Modifier.size(40.dp)) {
            Box(modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(Em.copy(0.15f)), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Add, "Add", tint = Em, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun BudgetHeroCard(totalBudget: Int, totalSpent: Int, status: HealthStatus) {
    val spentFraction = if (totalBudget > 0) (totalSpent.toFloat() / totalBudget).coerceIn(0f, 1f) else 0f
    val animFrac by animateFloatAsState(spentFraction, animationSpec = tween(1000), label = "budget_arc")
    val remaining = (totalBudget - totalSpent).coerceAtLeast(0)

    val statusColor = when (status) {
        HealthStatus.GOOD    -> Em
        HealthStatus.WARNING -> GoldA
        HealthStatus.DANGER  -> RedA
    }
    val statusLabel = when (status) {
        HealthStatus.GOOD    -> "On Track"
        HealthStatus.WARNING -> "Caution"
        HealthStatus.DANGER  -> "Overspent"
    }
    val statusIcon = when (status) {
        HealthStatus.GOOD    -> Icons.Outlined.SentimentVerySatisfied
        HealthStatus.WARNING -> Icons.Outlined.SentimentNeutral
        HealthStatus.DANGER  -> Icons.Outlined.SentimentDissatisfied
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF180A30), Color(0xFF0A1630))))
            .border(1.dp, BlueA.copy(alpha = 0.2f), RoundedCornerShape(24.dp))
            .padding(24.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text("Monthly Budget", color = TxtS, fontSize = 12.sp)
                Spacer(Modifier.height(4.dp))
                Text("₹${formatAmount(totalBudget)}", color = TxtP, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Surface(shape = RoundedCornerShape(10.dp), color = statusColor.copy(alpha = 0.15f)) {
                    Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(statusIcon, statusLabel, tint = statusColor, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(statusLabel, color = statusColor, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    BudgetMini("Spent", "₹${formatAmount(totalSpent)}", RedA, Icons.Outlined.TrendingDown)
                    BudgetMini("Remaining", "₹${formatAmount(remaining)}", Em, Icons.Outlined.Savings)
                }
            }
            Box(modifier = Modifier.size(110.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeW = 12.dp.toPx()
                    val inset = strokeW / 2f
                    val arcSize = Size(size.width - strokeW, size.height - strokeW)
                    val tl = Offset(inset, inset)
                    drawArc(Color.White.copy(0.08f), -90f, 360f, false, topLeft = tl, size = arcSize, style = Stroke(strokeW, cap = StrokeCap.Round))
                    drawArc(
                        brush = Brush.sweepGradient(listOf(BlueA, statusColor, BlueA)),
                        startAngle = -90f, sweepAngle = animFrac * 360f, useCenter = false,
                        topLeft = tl, size = arcSize, style = Stroke(strokeW, cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${(spentFraction * 100).toInt()}%", color = TxtP, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("Used", color = TxtS, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
private fun BudgetMini(label: String, value: String, color: Color, icon: ImageVector) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Icon(icon, label, tint = color, modifier = Modifier.size(14.dp))
        Column {
            Text(value, color = color, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text(label, color = TxtS, fontSize = 10.sp)
        }
    }
}

@Composable
fun CategoryBudgetCard(item: BudgetCategoryItem, onDeleteClick: (BudgetEntity) -> Unit) {
    val budget = item.budget
    var showMenu by remember { mutableStateOf(false) }
    val animProg by animateFloatAsState(item.percentage.coerceIn(0f, 1f), animationSpec = tween(800), label = "cat_${budget.id}")

    val rawColor = try { android.graphics.Color.parseColor(budget.color) } catch (e: Exception) { android.graphics.Color.GRAY }
    val itemColor = Color(rawColor)
    val catIcon = categoryIcon(budget.category)
    val barColor = when {
        item.percentage >= 1f   -> RedA
        item.percentage >= 0.8f -> GoldA
        else                    -> itemColor
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Card1)
            .border(1.dp, barColor.copy(alpha = 0.15f), RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Column {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(itemColor.copy(0.12f)), contentAlignment = Alignment.Center) {
                    Icon(catIcon, budget.category, tint = itemColor, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(budget.category, color = TxtP, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(if (budget.isCustomPeriod) "${budget.startDate} – ${budget.endDate}" else "Monthly", color = TxtS, fontSize = 11.sp)
                }
                Surface(shape = RoundedCornerShape(8.dp), color = barColor.copy(0.12f)) {
                    Text("${(item.percentage * 100).toInt()}%", color = barColor, fontWeight = FontWeight.Bold, fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp))
                }
                Box {
                    IconButton(onClick = { showMenu = true }, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.MoreVert, "Options", tint = TxtS, modifier = Modifier.size(18.dp))
                    }
                    DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }, modifier = Modifier.background(Card2)) {
                        DropdownMenuItem(
                            text = { Text("Delete", color = RedA) },
                            leadingIcon = { Icon(Icons.Default.Delete, "Delete", tint = RedA, modifier = Modifier.size(16.dp)) },
                            onClick = { showMenu = false; onDeleteClick(budget) }
                        )
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("₹${formatAmount(item.spent)}", color = TxtP, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text("of ₹${formatAmount(budget.amount)}", color = TxtS, fontSize = 13.sp)
            }
            Spacer(Modifier.height(8.dp))
            Box(modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)).background(Color.White.copy(0.07f))) {
                Box(modifier = Modifier.fillMaxWidth(animProg).fillMaxHeight().clip(RoundedCornerShape(4.dp))
                    .background(Brush.horizontalGradient(listOf(barColor, barColor.copy(0.5f)))))
            }
            if (item.percentage >= 1f) {
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Default.Warning, "Overspent", tint = RedA, modifier = Modifier.size(13.dp))
                    Text("Exceeded by ₹${formatAmount(item.spent - budget.amount)}", color = RedA, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
private fun BudgetEmptyState(onAdd: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().padding(40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(modifier = Modifier.size(80.dp).clip(CircleShape).background(BlueA.copy(alpha = 0.1f)), contentAlignment = Alignment.Center) {
            Icon(Icons.Outlined.AccountBalance, "No Budget", tint = BlueA, modifier = Modifier.size(40.dp))
        }
        Spacer(Modifier.height(20.dp))
        Text("No Budgets Yet", color = TxtP, fontWeight = FontWeight.Bold, fontSize = 20.sp)
        Spacer(Modifier.height(8.dp))
        Text("Set spending limits per category and get notified when you're close to your budget.", color = TxtS, fontSize = 13.sp, textAlign = TextAlign.Center)
        Spacer(Modifier.height(24.dp))
        Button(onClick = onAdd, shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = BlueA)) {
            Icon(Icons.Default.Add, "Add", tint = Color.White)
            Spacer(Modifier.width(8.dp))
            Text("Create First Budget", color = Color.White, fontWeight = FontWeight.SemiBold)
        }
    }
}

private fun categoryIcon(category: String): ImageVector = when {
    category.contains("food", true) || category.contains("grocery", true) -> Icons.Outlined.ShoppingCart
    category.contains("rent", true) || category.contains("home", true)    -> Icons.Outlined.Home
    category.contains("transport", true) || category.contains("travel", true) || category.contains("fuel", true) -> Icons.Outlined.DirectionsCar
    category.contains("health", true) || category.contains("medical", true) -> Icons.Outlined.HealthAndSafety
    category.contains("edu", true) || category.contains("learn", true)    -> Icons.Outlined.School
    category.contains("entertain", true) || category.contains("movie", true) -> Icons.Outlined.Movie
    category.contains("shop", true) || category.contains("cloth", true)   -> Icons.Outlined.Checkroom
    category.contains("saving", true) || category.contains("invest", true) -> Icons.Outlined.Savings
    category.contains("bill", true) || category.contains("utility", true) -> Icons.Outlined.Receipt
    category.contains("gift", true)                                        -> Icons.Outlined.CardGiftcard
    else                                                                   -> Icons.Outlined.AccountBalanceWallet
}
