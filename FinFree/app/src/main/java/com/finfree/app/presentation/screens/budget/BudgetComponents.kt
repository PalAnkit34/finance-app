package com.finfree.app.presentation.screens.budget

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finfree.app.presentation.theme.*

// ============================================================
// ===== GLASSMORPHIC CARD =====
// ============================================================

@Composable
fun GlassmorphicCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(modifier = modifier) {
        // Blurred background layer
        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.08f),
                            Color.White.copy(alpha = 0.03f)
                        )
                    )
                )
                .blur(40.dp)
        )
        // Content layer
        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.12f),
                            Color.White.copy(alpha = 0.05f)
                        )
                    )
                )
                .then(modifier)
                .padding(20.dp),
            content = content
        )
    }
}

// ============================================================
// ===== DONUT CHART =====
// ============================================================

data class DonutSlice(
    val label: String,
    val value: Float,
    val color: Color,
    val emoji: String = ""
)

@Composable
fun DonutChart(
    slices: List<DonutSlice>,
    modifier: Modifier = Modifier,
    size: Dp = 180.dp,
    strokeWidth: Dp = 28.dp,
    centerContent: @Composable () -> Unit = {}
) {
    val total = slices.sumOf { it.value.toDouble() }.toFloat()
    if (total <= 0f) return

    // Animate sweep angles
    val animatedProgress = remember { Animatable(0f) }
    LaunchedEffect(slices) {
        animatedProgress.snapTo(0f)
        animatedProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing)
        )
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val chartSize = Size(this.size.width - strokePx, this.size.height - strokePx)
            val topLeft = Offset(strokePx / 2f, strokePx / 2f)
            var startAngle = -90f

            slices.forEach { slice ->
                val sweep = (slice.value / total) * 360f * animatedProgress.value
                drawArc(
                    color = slice.color,
                    startAngle = startAngle,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = chartSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
                startAngle += (slice.value / total) * 360f * animatedProgress.value
            }
        }

        // Center content (total amount, etc.)
        centerContent()
    }
}

// ============================================================
// ===== ANIMATED BUDGET PROGRESS BAR =====
// ============================================================

@Composable
fun BudgetProgressBar(
    progress: Float,   // 0f..1f+ (can exceed 1 for over-budget)
    modifier: Modifier = Modifier,
    height: Dp = 10.dp,
    animate: Boolean = true
) {
    val clampedProgress = progress.coerceIn(0f, 1f)

    // Animate the fill
    val animatedWidth = animateFloatAsState(
        targetValue = clampedProgress,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "progress"
    )

    // Color transitions: Green → Yellow → Red
    val barColor = when {
        progress >= 1f -> StatusError
        progress >= 0.8f -> StatusWarning
        progress >= 0.5f -> Color(0xFFFBBF24)   // Amber
        else -> EmeraldPrimary
    }

    val gradientColors = when {
        progress >= 1f -> listOf(Color(0xFFDC2626), StatusError)
        progress >= 0.8f -> listOf(Color(0xFFF59E0B), StatusWarning)
        progress >= 0.5f -> listOf(EmeraldPrimary, Color(0xFFFBBF24))
        else -> listOf(EmeraldLight, EmeraldPrimary)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(height / 2))
            .background(Color.White.copy(alpha = 0.08f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(if (animate) animatedWidth.value else clampedProgress)
                .clip(RoundedCornerShape(height / 2))
                .background(Brush.horizontalGradient(gradientColors))
        )
    }
}

// ============================================================
// ===== BUDGET HEALTH METER =====
// ============================================================

@Composable
fun BudgetHealthMeter(
    dayPercentage: Float,   // 0..1 (what % of the month has passed)
    spendPercentage: Float, // 0..1+ (what % of budget is spent)
    modifier: Modifier = Modifier
) {
    val animatedDay = animateFloatAsState(
        targetValue = dayPercentage.coerceIn(0f, 1f),
        animationSpec = tween(800, easing = FastOutSlowInEasing),
        label = "day"
    )
    val animatedSpend = animateFloatAsState(
        targetValue = spendPercentage.coerceIn(0f, 1f),
        animationSpec = tween(800, easing = FastOutSlowInEasing),
        label = "spend"
    )

    val isOverspending = spendPercentage > dayPercentage * 1.1f

    Column(modifier = modifier.fillMaxWidth()) {
        // Labels
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(StatusInfo)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Time passed", color = TextSecondary, fontSize = 12.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (isOverspending) StatusError else EmeraldPrimary)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Budget spent", color = TextSecondary, fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Time bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color.White.copy(alpha = 0.06f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animatedDay.value)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Brush.horizontalGradient(listOf(StatusInfo.copy(alpha = 0.7f), StatusInfo)))
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Spend bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color.White.copy(alpha = 0.06f))
        ) {
            val spendColor = if (isOverspending)
                Brush.horizontalGradient(listOf(StatusWarning, StatusError))
            else
                Brush.horizontalGradient(listOf(EmeraldLight, EmeraldPrimary))

            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animatedSpend.value)
                    .clip(RoundedCornerShape(4.dp))
                    .background(spendColor)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Status text
        val statusText = when {
            spendPercentage > 1f -> "⚠️ Over budget! Spent more than limit"
            isOverspending -> "🟡 Spending faster than expected"
            spendPercentage < dayPercentage * 0.5f -> "🟢 Great! Well under control"
            else -> "✅ On track with your budget"
        }
        Text(
            statusText,
            color = when {
                spendPercentage > 1f -> StatusError
                isOverspending -> StatusWarning
                else -> EmeraldPrimary
            },
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
    }
}
