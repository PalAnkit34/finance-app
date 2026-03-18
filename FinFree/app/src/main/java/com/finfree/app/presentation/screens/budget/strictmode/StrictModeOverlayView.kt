package com.finfree.app.presentation.screens.budget.strictmode

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finfree.app.data.local.AppDatabase
import com.finfree.app.data.preferences.StrictModePreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Full-screen overlay UI shown when the user tries to open a payment app
 * while exceeding their budget threshold in Strict Mode.
 *
 * Displays:
 * - Warning message
 * - Budget progress (spent vs total)
 * - 3 Lives indicator with heart animation
 * - "Use 1 Life to Pay Anyway" button
 *
 * Design: NO toggle to turn off Strict Mode (friction by design)
 */
@Composable
fun StrictModeOverlayContent(
    onUseLife: () -> Unit,
    strictModePrefs: StrictModePreferences,
    database: AppDatabase
) {
    val lives by strictModePrefs.livesRemaining.collectAsState(initial = 3)
    var totalBudget by remember { mutableIntStateOf(0) }
    var totalSpent by remember { mutableIntStateOf(0) }
    var showHeartBreak by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    // Load budget data
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            val today = LocalDate.now()
            val currentMonth = today.format(DateTimeFormatter.ofPattern("yyyy-MM"))
            val monthStart = today.withDayOfMonth(1).format(DateTimeFormatter.ISO_DATE)
            val monthEnd = today.withDayOfMonth(today.lengthOfMonth()).format(DateTimeFormatter.ISO_DATE)

            val budgets = database.budgetDao().getBudgetsSync("current_user", currentMonth)
            totalBudget = budgets.sumOf { it.amount }
            totalSpent = database.expenseDao().getTotalSpent("current_user", monthStart, monthEnd) ?: 0
        }
    }

    // Heart break animation
    val heartScale by animateFloatAsState(
        targetValue = if (showHeartBreak) 1.3f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "heartScale",
        finishedListener = {
            if (showHeartBreak) {
                showHeartBreak = false
                onUseLife()
            }
        }
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xDD1A1A2E),
                        Color(0xEE16213E),
                        Color(0xFF0F3460)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Warning icon
            Text(
                text = "⚠️",
                fontSize = 64.sp
            )

            // Warning text
            Text(
                text = "Alert!",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFF6B6B)
                )
            )

            Text(
                text = "You have reached ${
                    if (totalBudget > 0) "${(totalSpent.toFloat() / totalBudget * 100).toInt()}%"
                    else "the limit"
                } of your budget",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = Color.White.copy(alpha = 0.9f),
                    textAlign = TextAlign.Center
                )
            )

            // Budget progress card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White.copy(alpha = 0.1f)
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Spent", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.7f))
                            Text("₹$totalSpent", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = Color(0xFFFF6B6B)))
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Budget", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.7f))
                            Text("₹$totalBudget", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = Color(0xFF4ECB71)))
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    LinearProgressIndicator(
                        progress = { if (totalBudget > 0) (totalSpent.toFloat() / totalBudget).coerceIn(0f, 1f) else 0f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp),
                        color = if (totalSpent > totalBudget) Color(0xFFFF4444) else Color(0xFFFF6B6B),
                        trackColor = Color.White.copy(alpha = 0.2f),
                        strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
                    )
                }
            }

            // Lives display
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "Lives Remaining",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White.copy(alpha = 0.7f)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.scale(heartScale)
                ) {
                    repeat(3) { index ->
                        val isAlive = index < lives
                        Text(
                            text = if (isAlive) "❤️" else "💔",
                            fontSize = 36.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Use Life button
            if (lives > 0) {
                Button(
                    onClick = {
                        showHeartBreak = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFF6B6B)
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        "Use 1 Life to Pay Anyway",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                }
                Text(
                    "Payment apps will be unblocked for 5 minutes",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.5f),
                    textAlign = TextAlign.Center
                )
            } else {
                // No lives remaining
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White.copy(alpha = 0.1f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            "No lives remaining this month",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Medium,
                                color = Color.White.copy(alpha = 0.5f)
                            )
                        )
                    }
                }
                Text(
                    "Lives reset at the start of each month.\nTo disable Strict Mode, go to:\nBudget → Settings → Advanced → Strict Mode",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.4f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
