package com.finfree.app.presentation.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.*
import com.finfree.app.presentation.theme.*
import kotlinx.coroutines.delay

// ============================================================
//  1. EMPTY STATE — Lottie + fallback emoji
// ============================================================

/**
 * Standardized empty state with Lottie animation support.
 *
 * Usage:
 * ```
 * FinFreeEmptyState(
 *     lottieAsset = "empty_expenses.json",   // null if no lottie
 *     fallbackEmoji = "📭",
 *     title = "No expenses yet",
 *     subtitle = "Start adding expenses to track your spending",
 *     actionLabel = "Add Expense",           // nullable
 *     onAction = { ... }                    // nullable
 * )
 * ```
 */
@Composable
fun FinFreeEmptyState(
    lottieAsset: String? = null,
    fallbackEmoji: String = "📭",
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    lottieSize: Dp = 180.dp
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp, horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (lottieAsset != null) {
            val composition by rememberLottieComposition(LottieCompositionSpec.Asset(lottieAsset))
            val progress by animateLottieCompositionAsState(
                composition,
                iterations = LottieConstants.IterateForever
            )
            LottieAnimation(
                composition = composition,
                progress = { progress },
                modifier = Modifier.size(lottieSize)
            )
        } else {
            // Animated emoji fallback with subtle pulse
            val pulse = rememberInfiniteTransition(label = "pulse")
            val scale by pulse.animateFloat(
                initialValue = 1f,
                targetValue = 1.1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1500, easing = EaseInOutCubic),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "emojiPulse"
            )
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .background(
                        EmeraldPrimary.copy(alpha = 0.08f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = fallbackEmoji,
                    fontSize = (42 * scale).sp
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = title,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = subtitle,
            color = TextSecondary,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp,
            modifier = Modifier.fillMaxWidth(0.8f)
        )

        if (actionLabel != null && onAction != null) {
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = onAction,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                modifier = Modifier.height(46.dp)
            ) {
                Text(
                    text = actionLabel,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )
            }
        }
    }
}

// ============================================================
//  2. TOP BAR — Standardized header
// ============================================================

/**
 * Standardized top bar for all screens.
 *
 * Usage:
 * ```
 * FinFreeTopBar(
 *     title = "Reports",
 *     subtitle = "Your financial insights",  // nullable
 *     showBack = true,
 *     onBack = { navController.popBackStack() },
 *     actions = { IconButton(...) { Icon(...) } }
 * )
 * ```
 */
@Composable
fun FinFreeTopBar(
    title: String,
    subtitle: String? = null,
    showBack: Boolean = false,
    onBack: (() -> Unit)? = null,
    actions: @Composable (RowScope.() -> Unit)? = null
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = DarkBackground,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = if (showBack) 4.dp else 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showBack && onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        "Back",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                if (subtitle != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        fontSize = 14.sp,
                        color = TextSecondary
                    )
                }
            }

            if (actions != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    content = actions
                )
            }
        }
    }
}

// ============================================================
//  3. SHIMMER PLACEHOLDER — Loading skeleton
// ============================================================

/**
 * Shimmer loading placeholder that mimics content shape.
 *
 * Usage:
 * ```
 * if (isLoading) {
 *     repeat(5) { ShimmerPlaceholder(height = 72.dp) }
 * }
 * ```
 */
@Composable
fun ShimmerPlaceholder(
    modifier: Modifier = Modifier,
    height: Dp = 72.dp,
    shape: RoundedCornerShape = RoundedCornerShape(14.dp)
) {
    val shimmerColors = listOf(
        DarkSurface,
        DarkSurfaceVariant.copy(alpha = 0.5f),
        DarkSurface
    )

    val transition = rememberInfiniteTransition(label = "shimmer")
    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerTranslate"
    )

    val brush = Brush.linearGradient(
        colors = shimmerColors,
        start = Offset(translateAnim - 200f, 0f),
        end = Offset(translateAnim, 0f)
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .background(brush)
    )
}

/**
 * Shimmer card specifically for list items (icon + 2 lines of text).
 */
@Composable
fun ShimmerListItem(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ShimmerPlaceholder(modifier = Modifier.size(44.dp), height = 44.dp, shape = RoundedCornerShape(12.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            ShimmerPlaceholder(modifier = Modifier.fillMaxWidth(0.6f), height = 14.dp, shape = RoundedCornerShape(4.dp))
            Spacer(modifier = Modifier.height(6.dp))
            ShimmerPlaceholder(modifier = Modifier.fillMaxWidth(0.4f), height = 10.dp, shape = RoundedCornerShape(4.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        ShimmerPlaceholder(modifier = Modifier.width(60.dp), height = 16.dp, shape = RoundedCornerShape(4.dp))
    }
}

// ============================================================
//  4. LIST ITEM ANIMATION — Staggered entry
// ============================================================

/**
 * Wraps a composable with a staggered slide-in + fade-in animation.
 *
 * Usage:
 * ```
 * items.forEachIndexed { index, item ->
 *     AnimatedListItem(index = index) {
 *         ExpenseRow(item)
 *     }
 * }
 * ```
 */
@Composable
fun AnimatedListItem(
    index: Int,
    delayPerItem: Long = 50L,
    content: @Composable () -> Unit
) {
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(index * delayPerItem)
        visible = true
    }

    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(
            initialOffsetY = { it / 3 },
            animationSpec = tween(400, easing = EaseOutCubic)
        ) + fadeIn(animationSpec = tween(400))
    ) {
        content()
    }
}
