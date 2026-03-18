package com.finfree.app.presentation.screens.goals

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.finfree.app.data.local.entity.GoalEntity

// ─── Color tokens (same as app-wide dark theme) ───────────────
private val Bg        = Color(0xFF000000)
private val Surface1  = Color(0xFF111111)
private val Surface2  = Color(0xFF1A1A1A)
private val Border    = Color(0xFF2A2A2A)
private val Emerald   = Color(0xFF00C96B)
private val Blue      = Color(0xFF2979FF)
private val Gold      = Color(0xFFFFC107)
private val Red       = Color(0xFFFF5252)
private val TextPri   = Color.White
private val TextSec   = Color(0xFF9E9E9E)

@Composable
fun GoalDashboardScreen(
    onNavigateToGoalDetails: (String) -> Unit,
    onBack: () -> Unit = {},
    viewModel: GoalViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showAddSheet by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize().background(Bg)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {
            // ── Top Bar ─────────────────────────────────────────
            item {
                GoalTopBar(onBack = onBack, onAdd = { showAddSheet = true })
            }

            // ── Hero Summary Ring ────────────────────────────────
            item {
                GoalHeroCard(
                    goals       = uiState.activeGoals,
                    totalSaved  = uiState.activeGoals.sumOf { it.currentAmount },
                    totalTarget = uiState.activeGoals.sumOf { it.targetAmount }
                )
            }

            // ── Section label ───────────────────────────────────
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Active Goals", color = TextPri, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text(
                        "${uiState.activeGoals.size} goals",
                        color = Emerald, fontSize = 13.sp, fontWeight = FontWeight.Medium
                    )
                }
            }

            // ── Goal Cards ──────────────────────────────────────
            if (uiState.activeGoals.isEmpty()) {
                item {
                    GoalEmptyState(onAdd = { showAddSheet = true })
                }
            } else {
                items(uiState.activeGoals) { goal ->
                    GoalCard(
                        goal = goal,
                        onClick = { onNavigateToGoalDetails(goal.id) }
                    )
                    Spacer(Modifier.height(2.dp))
                }
            }
        }

        // ── FAB ─────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp)
        ) {
            FloatingActionButton(
                onClick = { showAddSheet = true },
                containerColor = Emerald,
                contentColor = Color.White,
                shape = RoundedCornerShape(18.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Add, "Add Goal", modifier = Modifier.size(20.dp))
                    Text("New Goal", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
    }

    // Sheet (re-use existing)
    if (showAddSheet) {
        AddEditGoalSheet(onDismiss = { showAddSheet = false })
    }
}

// ─── Top Bar ─────────────────────────────────────────────────────
@Composable
private fun GoalTopBar(onBack: () -> Unit, onAdd: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack, modifier = Modifier.size(40.dp)) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Surface2),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.ArrowBack, "Back", tint = TextPri, modifier = Modifier.size(18.dp))
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("Savings Goals", color = TextPri, fontWeight = FontWeight.Bold, fontSize = 22.sp)
            Text("Track your financial targets", color = TextSec, fontSize = 12.sp)
        }
        IconButton(onClick = onAdd, modifier = Modifier.size(40.dp)) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Emerald.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Add, "Add", tint = Emerald, modifier = Modifier.size(20.dp))
            }
        }
    }
}

// ─── Hero Summary Card ───────────────────────────────────────────
@Composable
private fun GoalHeroCard(goals: List<GoalEntity>, totalSaved: Double, totalTarget: Double) {
    val fraction = if (totalTarget > 0) (totalSaved / totalTarget).toFloat().coerceIn(0f, 1f) else 0f
    val animFraction by animateFloatAsState(targetValue = fraction, animationSpec = tween(1000), label = "ring")

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(listOf(Color(0xFF0A2820), Color(0xFF0A1A30)))
            )
            .border(1.dp, Emerald.copy(alpha = 0.2f), RoundedCornerShape(24.dp))
            .padding(24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left: stats
            Column {
                Text("Overall Progress", color = TextSec, fontSize = 12.sp)
                Spacer(Modifier.height(4.dp))
                Text("₹${formatGoalAmount(totalSaved.toInt())}", color = TextPri, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text("of ₹${formatGoalAmount(totalTarget.toInt())}", color = TextSec, fontSize = 13.sp)
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    MiniStat("Active", "${goals.size}", Emerald, Icons.Default.TrackChanges)
                    MiniStat(
                        "Completed",
                        "${goals.count { it.currentAmount >= it.targetAmount }}",
                        Blue,
                        Icons.Default.CheckCircle
                    )
                }
            }

            // Right: ring
            Box(modifier = Modifier.size(110.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeW = 12.dp.toPx()
                    val inset = strokeW / 2f
                    // track
                    drawArc(
                        color = Color.White.copy(alpha = 0.1f),
                        startAngle = -90f, sweepAngle = 360f, useCenter = false,
                        style = Stroke(strokeW, cap = StrokeCap.Round),
                        topLeft = androidx.compose.ui.geometry.Offset(inset, inset),
                        size = androidx.compose.ui.geometry.Size(size.width - strokeW, size.height - strokeW)
                    )
                    // progress
                    drawArc(
                        brush = Brush.sweepGradient(listOf(Emerald, Blue, Emerald)),
                        startAngle = -90f,
                        sweepAngle = animFraction * 360f,
                        useCenter = false,
                        style = Stroke(strokeW, cap = StrokeCap.Round),
                        topLeft = androidx.compose.ui.geometry.Offset(inset, inset),
                        size = androidx.compose.ui.geometry.Size(size.width - strokeW, size.height - strokeW)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "${(fraction * 100).toInt()}%",
                        color = TextPri, fontSize = 22.sp, fontWeight = FontWeight.Bold
                    )
                    Text("Saved", color = TextSec, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
private fun MiniStat(label: String, value: String, color: Color, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Icon(icon, label, tint = color, modifier = Modifier.size(14.dp))
        Column {
            Text(value, color = color, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(label, color = TextSec, fontSize = 10.sp)
        }
    }
}

// ─── Goal Card ───────────────────────────────────────────────────
@Composable
fun GoalCard(goal: GoalEntity, onClick: () -> Unit) {
    val progress = if (goal.targetAmount > 0) (goal.currentAmount / goal.targetAmount).toFloat().coerceIn(0f, 1f) else 0f
    val animProg by animateFloatAsState(targetValue = progress, animationSpec = tween(800), label = "prog_${goal.id}")
    val daysLeft = ((goal.deadlineMillis - System.currentTimeMillis()) / 86_400_000L).coerceAtLeast(0)
    val isCompleted = progress >= 1f
    val accentColor = if (isCompleted) Gold else when {
        progress > 0.75f -> Emerald
        progress > 0.4f  -> Blue
        else             -> Red.copy(red = 1f, green = 0.4f, blue = 0.2f)
    }
    val goalIcon = when {
        goal.name.contains("car", true)   -> Icons.Default.DirectionsCar
        goal.name.contains("home", true)
         || goal.name.contains("house", true) -> Icons.Default.Home
        goal.name.contains("travel", true)
         || goal.name.contains("trip", true)  -> Icons.Default.Flight
        goal.name.contains("edu", true)
         || goal.name.contains("study", true) -> Icons.Default.School
        goal.name.contains("emergency", true) -> Icons.Default.HealthAndSafety
        goal.name.contains("wedding", true)   -> Icons.Default.Favorite
        else                                   -> Icons.Default.Savings
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Surface1)
            .border(1.dp, accentColor.copy(alpha = 0.2f), RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .padding(18.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Icon badge
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accentColor.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(goalIcon, goal.name, tint = accentColor, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(goal.name, color = TextPri, fontWeight = FontWeight.SemiBold, fontSize = 16.sp,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        if (isCompleted) "Goal Completed!" else "$daysLeft days remaining",
                        color = if (isCompleted) Gold else TextSec, fontSize = 12.sp
                    )
                }
                // Percentage badge
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = accentColor.copy(alpha = 0.12f)
                ) {
                    Text(
                        "${(progress * 100).toInt()}%",
                        color = accentColor, fontWeight = FontWeight.Bold, fontSize = 13.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color.White.copy(alpha = 0.08f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animProg)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            Brush.horizontalGradient(listOf(accentColor, accentColor.copy(0.6f)))
                        )
                )
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "₹${formatGoalAmount(goal.currentAmount.toInt())} saved",
                    color = TextSec, fontSize = 12.sp
                )
                Text(
                    "Target: ₹${formatGoalAmount(goal.targetAmount.toInt())}",
                    color = TextSec, fontSize = 12.sp
                )
            }
        }
    }
}

// ─── Empty State ─────────────────────────────────────────────────
@Composable
private fun GoalEmptyState(onAdd: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .background(Emerald.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Savings, "No Goals", tint = Emerald, modifier = Modifier.size(40.dp))
        }
        Spacer(Modifier.height(20.dp))
        Text("No Goals Yet", color = TextPri, fontWeight = FontWeight.Bold, fontSize = 20.sp)
        Spacer(Modifier.height(8.dp))
        Text(
            "Set financial goals and track your savings progress step by step.",
            color = TextSec, fontSize = 13.sp, textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onAdd,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Emerald)
        ) {
            Icon(Icons.Default.Add, "Add", tint = Color.White)
            Spacer(Modifier.width(8.dp))
            Text("Create First Goal", color = Color.White, fontWeight = FontWeight.SemiBold)
        }
    }
}

// ─── helpers ─────────────────────────────────────────────────────
private fun formatGoalAmount(amount: Int): String = when {
    amount >= 10_00_000  -> "₹${amount / 100000}L"
    amount >= 1_000      -> "₹${amount / 1000}K"
    else                 -> "₹$amount"
}

// Stub sheet — delegates to existing AddEditGoalScreen composable
@Composable
private fun AddEditGoalSheet(onDismiss: () -> Unit) {
    AddEditGoalScreen(
        onBackClick = onDismiss,
        onSaveClick = onDismiss
    )
}
