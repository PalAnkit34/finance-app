package com.finfree.app.presentation.screens.challenges

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.finfree.app.data.model.Challenge
import com.finfree.app.data.model.ChallengeParticipant
import com.finfree.app.presentation.theme.*

@Composable
fun ChallengeDetailScreen(
    challengeId: String = "",
    onBack: () -> Unit = {},
    onLeaderboard: () -> Unit = {},
    viewModel: ChallengeViewModel = hiltViewModel()
) {
    val detailState by viewModel.detailState.collectAsState()
    val scrollState = rememberScrollState()

    // Start observing this challenge
    LaunchedEffect(challengeId) {
        if (challengeId.isNotEmpty()) {
            viewModel.loadChallengeDetail(challengeId)
        }
    }

    val challenge = detailState.challenge
    val participants = detailState.participants
    val activities = detailState.activities
    val myData = detailState.myParticipation

    // Compute display values
    val progress = myData?.progress ?: 0f
    val savedAmount = "₹${myData?.totalSaved ?: 0}"
    val targetAmount = "₹${challenge?.targetAmount ?: 0}"
    val streak = myData?.streak ?: 0

    val daysLeft = try {
        val end = java.time.LocalDate.parse(challenge?.endDate ?: "")
        java.time.temporal.ChronoUnit.DAYS.between(java.time.LocalDate.now(), end).toInt().coerceAtLeast(0)
    } catch (_: Exception) { 0 }

    // Animated progress
    var showProgress by remember { mutableStateOf(false) }
    val animatedProgress by animateFloatAsState(
        targetValue = if (showProgress) progress else 0f,
        animationSpec = tween(durationMillis = 1200),
        label = "ring"
    )
    LaunchedEffect(Unit) { showProgress = true }

    // Show loading while data fetches
    if (detailState.isLoading || challenge == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkBackground),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = EmeraldPrimary)
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .verticalScroll(scrollState)
    ) {
        // ── Top Bar ──
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
            }
            Text(
                "Challenge Details",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onLeaderboard) {
                Icon(Icons.Default.Leaderboard, "Leaderboard", tint = TextSecondary)
            }
        }

        // ── Header Card ──
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Emoji + name
                val categoryEmoji = when (challenge.category) {
                    "Saving" -> "💰"
                    "Spending Limit" -> "🛒"
                    "Investment" -> "📈"
                    "Debt Payoff" -> "💳"
                    else -> "🎯"
                }
                Text(categoryEmoji, fontSize = 40.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    challenge.name,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    textAlign = TextAlign.Center
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = EmeraldPrimary.copy(alpha = 0.12f),
                    modifier = Modifier.padding(top = 6.dp)
                ) {
                    Text(
                        challenge.category,
                        color = EmeraldPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    challenge.description,
                    color = TextSecondary,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )

                // Streak badge
                if (streak > 0) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = StatusWarning.copy(alpha = 0.12f)
                    ) {
                        Text(
                            "🔥 $streak day streak!",
                            color = StatusWarning,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ── Progress Ring ──
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.size(180.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val trackColor = DarkSurfaceVariant
                    val progressColor = EmeraldPrimary

                    Canvas(modifier = Modifier.size(180.dp)) {
                        val strokeWidth = 14.dp.toPx()
                        val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                        val topLeft = Offset(strokeWidth / 2, strokeWidth / 2)

                        // Track
                        drawArc(
                            color = trackColor,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )

                        // Progress
                        drawArc(
                            color = progressColor,
                            startAngle = -90f,
                            sweepAngle = 360f * animatedProgress,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }

                    // Center text
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "${(animatedProgress * 100).toInt()}%",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 36.sp
                        )
                        Text("completed", color = TextSecondary, fontSize = 13.sp)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Stats row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    DetailStat("📅", "$daysLeft", "Days Left")
                    DetailStat("💰", savedAmount, "Saved")
                    DetailStat("🎯", targetAmount, "Target")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ── Milestone Timeline ──
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    "Milestones",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(14.dp))

                val milestones = listOf(
                    Triple(0.25f, "🥉", "25% — Bronze"),
                    Triple(0.50f, "🥈", "50% — Silver"),
                    Triple(0.75f, "🥇", "75% — Gold"),
                    Triple(1.00f, "🏆", "100% — Champion")
                )

                milestones.forEach { (threshold, badge, label) ->
                    val achieved = progress >= threshold
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Status dot
                        Surface(
                            modifier = Modifier.size(28.dp),
                            shape = CircleShape,
                            color = if (achieved) EmeraldPrimary.copy(alpha = 0.2f) else DarkSurfaceVariant
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    if (achieved) "✓" else badge,
                                    fontSize = if (achieved) 14.sp else 14.sp,
                                    color = if (achieved) EmeraldPrimary else Color.Unspecified
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            label,
                            color = if (achieved) EmeraldPrimary else TextSecondary,
                            fontWeight = if (achieved) FontWeight.SemiBold else FontWeight.Normal,
                            fontSize = 14.sp,
                            modifier = Modifier.weight(1f)
                        )
                        if (achieved) {
                            Text(badge, fontSize = 18.sp)
                        }
                    }

                    // Connector line (except after last)
                    if (threshold < 1.0f) {
                        Box(
                            modifier = Modifier
                                .padding(start = 13.dp)
                                .width(2.dp)
                                .height(12.dp)
                                .background(
                                    if (progress >= threshold + 0.25f) EmeraldPrimary.copy(alpha = 0.3f)
                                    else DarkSurfaceVariant
                                )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ── Participants ──
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Participants",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        "${participants.size} people",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (participants.isEmpty()) {
                    Text("No participants yet", color = TextSecondary, fontSize = 13.sp)
                } else {
                    participants.forEachIndexed { index, p ->
                        val isYou = p.userId == (viewModel.detailState.value.myParticipation?.userId ?: "")
                        ParticipantRow(
                            data = ParticipantData(
                                name = if (isYou) "You" else p.displayName,
                                badge = when (index) {
                                    0 -> "🥇"
                                    1 -> "🥈"
                                    2 -> "🥉"
                                    else -> "🏅"
                                },
                                progress = p.progress,
                                saved = "₹${p.totalSaved}"
                            ),
                            isYou = isYou
                        )
                        if (index < participants.size - 1) {
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ── Recent Activity ──
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    "Recent Activity",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(12.dp))

                if (activities.isEmpty()) {
                    Text("No activity yet", color = TextSecondary, fontSize = 13.sp)
                } else {
                    activities.take(5).forEach { activity ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(activity.emoji.ifEmpty { "🎯" }, fontSize = 18.sp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(activity.description, color = Color.White, fontSize = 13.sp)
                                Text(
                                    "${activity.userName} • ${formatTimestamp(activity.timestamp)}",
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ── Action Buttons ──
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = { },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Add, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add Entry", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            }

            OutlinedButton(
                onClick = { },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldPrimary),
                border = ButtonDefaults.outlinedButtonBorder.copy(
                    width = 1.5.dp
                )
            ) {
                Icon(Icons.Default.PersonAdd, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Invite", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            }

            OutlinedButton(
                onClick = { },
                modifier = Modifier
                    .weight(0.7f)
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary),
                border = ButtonDefaults.outlinedButtonBorder.copy(
                    width = 1.5.dp
                )
            ) {
                Icon(Icons.Default.Share, null, modifier = Modifier.size(18.dp))
            }
        }

        Spacer(modifier = Modifier.height(100.dp))
    }
}

// ── Detail Stat ──
@Composable
private fun DetailStat(emoji: String, value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(emoji, fontSize = 18.sp)
        Text(value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Text(label, color = TextSecondary, fontSize = 11.sp)
    }
}

// ── Participant Data ──
private data class ParticipantData(
    val name: String,
    val badge: String,
    val progress: Float,
    val saved: String
)

@Composable
private fun ParticipantRow(data: ParticipantData, isYou: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(34.dp),
            shape = CircleShape,
            color = if (isYou) EmeraldPrimary.copy(alpha = 0.2f) else DarkSurfaceVariant
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    data.name.first().toString(),
                    color = if (isYou) EmeraldPrimary else Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    data.name,
                    color = if (isYou) EmeraldPrimary else Color.White,
                    fontWeight = if (isYou) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 14.sp
                )
                Text(
                    data.saved,
                    color = if (isYou) EmeraldPrimary else TextSecondary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { data.progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp),
                color = if (isYou) EmeraldPrimary else StatusInfo,
                trackColor = DarkSurfaceVariant,
                strokeCap = StrokeCap.Round
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(data.badge, fontSize = 16.sp)
    }
}

/**
 * Formats a timestamp (epoch millis) into a human-readable relative time.
 */
private fun formatTimestamp(timestamp: Long): String {
    if (timestamp == 0L) return ""
    val now = System.currentTimeMillis()
    val diff = now - timestamp
    val minutes = diff / 60_000
    val hours = diff / 3_600_000
    val days = diff / 86_400_000

    return when {
        minutes < 1 -> "Just now"
        minutes < 60 -> "${minutes}m ago"
        hours < 24 -> "${hours}h ago"
        days < 2 -> "Yesterday"
        days < 7 -> "${days}d ago"
        else -> {
            val date = java.time.Instant.ofEpochMilli(timestamp)
                .atZone(java.time.ZoneId.systemDefault())
                .toLocalDate()
            val formatter = java.time.format.DateTimeFormatter.ofPattern("MMM d")
            date.format(formatter)
        }
    }
}
