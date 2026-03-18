package com.finfree.app.presentation.screens.challenges

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.finfree.app.data.model.Challenge
import com.finfree.app.data.model.UserRanking
import com.finfree.app.presentation.components.FinFreeEmptyState
import com.finfree.app.presentation.theme.*

// ── Data Models (local demo) ──
data class ChallengeItem(
    val id: String,
    val emoji: String,
    val name: String,
    val description: String,
    val category: String,
    val targetAmount: String,
    val savedAmount: String,
    val progress: Float,
    val daysLeft: Int,
    val totalDays: Int,
    val participants: Int,
    val streak: Int = 0
)

data class ChallengeTemplate(
    val emoji: String,
    val name: String,
    val description: String,
    val goal: String,
    val duration: String,
    val category: String
)

data class CompletedChallenge(
    val emoji: String,
    val name: String,
    val badge: String,
    val amountSaved: String,
    val completedDate: String
)

@Composable
fun SavingsChallengesScreen(
    onBack: () -> Unit = {},
    onCreateChallenge: () -> Unit = {},
    onChallengeClick: (String) -> Unit = {},
    onLeaderboardClick: () -> Unit = {},
    onAchievementsClick: () -> Unit = {},
    viewModel: ChallengeViewModel = hiltViewModel()
) {
    val listState by viewModel.listState.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Active", "Completed", "Templates")

    // Map Challenge models to ChallengeItem for display
    val activeChallenges = remember(listState.myChallenges) {
        listState.myChallenges
            .filter { it.status == Challenge.STATUS_ACTIVE }
            .map { ch ->
                val daysBetween = try {
                    val end = java.time.LocalDate.parse(ch.endDate)
                    val now = java.time.LocalDate.now()
                    java.time.temporal.ChronoUnit.DAYS.between(now, end).toInt().coerceAtLeast(0)
                } catch (_: Exception) { 0 }

                val totalDays = try {
                    val start = java.time.LocalDate.parse(ch.startDate)
                    val end = java.time.LocalDate.parse(ch.endDate)
                    java.time.temporal.ChronoUnit.DAYS.between(start, end).toInt().coerceAtLeast(1)
                } catch (_: Exception) { 30 }

                ChallengeItem(
                    id = ch.id,
                    emoji = when (ch.category) {
                        "Saving" -> "💰"
                        "Spending Limit" -> "🛒"
                        "Investment" -> "📈"
                        "Debt Payoff" -> "💳"
                        else -> "🎯"
                    },
                    name = ch.name,
                    description = ch.description,
                    category = ch.category,
                    targetAmount = "₹${ch.targetAmount}",
                    savedAmount = "₹0", // Will be updated from participant data
                    progress = 0f,      // Will be updated from participant data
                    daysLeft = daysBetween,
                    totalDays = totalDays,
                    participants = ch.participantCount,
                    streak = 0
                )
            }
    }

    val myRanking = listState.myRanking

    // Templates (static — these are local suggestions)
    val templates = remember {
        listOf(
            ChallengeTemplate("🏃", "No-Spend Weekend", "Spend ₹0 on non-essentials", "₹0 spend", "2 days", "Spending Limit"),
            ChallengeTemplate("☕", "Coffee Cutback", "Save ₹3,000 on coffee", "₹3,000", "30 days", "Saving"),
            ChallengeTemplate("🛡️", "Emergency Fund Sprint", "Save ₹50,000 for emergencies", "₹50,000", "90 days", "Saving"),
            ChallengeTemplate("🛒", "Shopping Detox", "Zero online shopping", "₹0 spend", "21 days", "Spending Limit"),
            ChallengeTemplate("💳", "Debt Destroyer", "Pay off ₹25,000 debt", "₹25,000", "6 months", "Debt Payoff"),
            ChallengeTemplate("🍕", "Eat-In Only", "No food delivery apps", "₹5,000", "30 days", "Spending Limit")
        )
    }

    Scaffold(
        containerColor = DarkBackground,
        floatingActionButton = {
            if (selectedTab != 2) {
                FloatingActionButton(
                    onClick = onCreateChallenge,
                    containerColor = EmeraldPrimary,
                    contentColor = Color.White,
                    shape = CircleShape,
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    Icon(Icons.Default.Add, "Create Challenge", modifier = Modifier.size(28.dp))
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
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
                    "Challenges",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onLeaderboardClick) {
                    Icon(Icons.Default.Leaderboard, "Leaderboard", tint = TextSecondary)
                }
                IconButton(onClick = onAchievementsClick) {
                    Icon(Icons.Default.EmojiEvents, "Achievements", tint = TextSecondary)
                }
            }

            // ── Streak + Stats Banner ──
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.Transparent
                )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    EmeraldPrimary.copy(alpha = 0.15f),
                                    StatusInfo.copy(alpha = 0.1f)
                                )
                            ),
                            shape = RoundedCornerShape(18.dp)
                        )
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatItem("🔥", "${myRanking?.currentStreak ?: 0}", "Day Streak")
                        VerticalDivider(color = DarkSurfaceVariant)
                        StatItem("🏆", "${myRanking?.challengesCompleted ?: 0}", "Completed")
                        VerticalDivider(color = DarkSurfaceVariant)
                        StatItem("💰", "₹${((myRanking?.totalSaved ?: 0) / 1000.0).let { if (it >= 1) "${String.format("%.1f", it)}K" else "${myRanking?.totalSaved ?: 0}" }}", "Total Saved")
                        VerticalDivider(color = DarkSurfaceVariant)
                        StatItem("🏅", UserRanking.tierEmoji(myRanking?.tier ?: "Bronze"), myRanking?.tier ?: "Bronze")
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // ── Tab Bar ──
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                contentColor = EmeraldPrimary,
                divider = {},
                indicator = {},
                modifier = Modifier.padding(horizontal = 20.dp)
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (selectedTab == index) EmeraldPrimary.copy(alpha = 0.12f)
                                else Color.Transparent
                            )
                    ) {
                        Text(
                            text = title,
                            color = if (selectedTab == index) EmeraldPrimary else TextSecondary,
                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // ── Tab Content ──
            when (selectedTab) {
                0 -> {
                    if (listState.isLoading) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = EmeraldPrimary)
                        }
                    } else if (activeChallenges.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("🎯", fontSize = 48.sp)
                                Spacer(modifier = Modifier.height(12.dp))
                                Text("No active challenges", color = TextSecondary, fontSize = 15.sp)
                                Text("Create one to get started!", color = TextSecondary.copy(alpha = 0.7f), fontSize = 13.sp)
                            }
                        }
                    } else {
                        ActiveChallengesTab(activeChallenges, onChallengeClick)
                    }
                }
                1 -> CompletedChallengesTab(emptyList()) // Will be populated from Firestore later
                2 -> TemplatesTab(templates, onCreateChallenge)
            }
        }
    }
}

// ── Stat Item ──
@Composable
private fun RowScope.VerticalDivider(color: Color) {
    Spacer(
        modifier = Modifier
            .width(1.dp)
            .height(36.dp)
            .background(color)
    )
}

@Composable
private fun StatItem(emoji: String, value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(emoji, fontSize = 18.sp)
        Text(value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Text(label, color = TextSecondary, fontSize = 10.sp)
    }
}

// ══════════════════════════════════════════════
//  TAB 1: Active Challenges
// ══════════════════════════════════════════════
@Composable
private fun ActiveChallengesTab(
    challenges: List<ChallengeItem>,
    onChallengeClick: (String) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(challenges, key = { it.id }) { challenge ->
            ActiveChallengeCard(challenge, onClick = { onChallengeClick(challenge.id) })
        }
    }
}

@Composable
private fun ActiveChallengeCard(challenge: ChallengeItem, onClick: () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    val animatedProgress by animateFloatAsState(
        targetValue = if (visible) challenge.progress else 0f,
        animationSpec = tween(durationMillis = 800),
        label = "progress"
    )

    LaunchedEffect(Unit) { visible = true }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clickable(onClick = onClick)
            .animateContentSize(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header row
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Emoji avatar
                Surface(
                    modifier = Modifier.size(46.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = EmeraldPrimary.copy(alpha = 0.12f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(challenge.emoji, fontSize = 22.sp)
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        challenge.name,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        challenge.description,
                        color = TextSecondary,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                // Streak badge
                if (challenge.streak > 0) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = StatusWarning.copy(alpha = 0.12f)
                    ) {
                        Text(
                            "🔥 ${challenge.streak}d",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = StatusWarning,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Progress bar
            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
                color = when {
                    challenge.progress >= 0.75f -> StatusSuccess
                    challenge.progress >= 0.5f -> EmeraldPrimary
                    else -> StatusInfo
                },
                trackColor = DarkSurfaceVariant,
                strokeCap = StrokeCap.Round
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Stats row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Saved", color = TextSecondary, fontSize = 10.sp)
                    Text(
                        challenge.savedAmount,
                        color = EmeraldPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Target", color = TextSecondary, fontSize = 10.sp)
                    Text(
                        challenge.targetAmount,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Progress", color = TextSecondary, fontSize = 10.sp)
                    Text(
                        "${(challenge.progress * 100).toInt()}%",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Days Left", color = TextSecondary, fontSize = 10.sp)
                    Text(
                        "${challenge.daysLeft}",
                        color = if (challenge.daysLeft <= 5) StatusError else Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }

            // Participants row
            if (challenge.participants > 1) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Overlapping avatars
                    Box {
                        repeat(minOf(challenge.participants, 3)) { i ->
                            Surface(
                                modifier = Modifier
                                    .padding(start = (i * 18).dp)
                                    .size(24.dp),
                                shape = CircleShape,
                                color = listOf(StatusInfo, EmeraldPrimary, StatusWarning)[i % 3]
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("👤", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width((minOf(challenge.participants, 3) * 18 + 4).dp))
                    Text(
                        "${challenge.participants} participants",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

// ══════════════════════════════════════════════
//  TAB 2: Completed Challenges
// ══════════════════════════════════════════════
@Composable
private fun CompletedChallengesTab(challenges: List<CompletedChallenge>) {
    if (challenges.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            FinFreeEmptyState(
                lottieAsset = "empty_goals.json",
                fallbackEmoji = "🏆",
                title = "No Completed Challenges",
                subtitle = "Start a challenge and smash your goals to earn badges!",
                lottieSize = 140.dp
            )
        }
        return
    }

    LazyColumn(
        contentPadding = PaddingValues(bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(challenges) { challenge ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Badge
                    Surface(
                        modifier = Modifier.size(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = StatusWarning.copy(alpha = 0.12f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(challenge.badge, fontSize = 24.sp)
                        }
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            challenge.name,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        )
                        Text(
                            "Saved ${challenge.amountSaved}",
                            color = EmeraldPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                        Text(
                            challenge.completedDate,
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                    // Completed check
                    Surface(
                        shape = CircleShape,
                        color = StatusSuccess.copy(alpha = 0.15f),
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("✓", color = StatusSuccess, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }
                }
            }
        }
    }
}

// ══════════════════════════════════════════════
//  TAB 3: Templates
// ══════════════════════════════════════════════
@Composable
private fun TemplatesTab(templates: List<ChallengeTemplate>, onCreateChallenge: () -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text(
                "Start Instantly 🚀",
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
            )
        }

        items(templates) { template ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.size(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = EmeraldPrimary.copy(alpha = 0.1f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(template.emoji, fontSize = 22.sp)
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            template.name,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = DarkSurfaceVariant
                            ) {
                                Text(
                                    template.goal,
                                    color = TextSecondary,
                                    fontSize = 10.sp,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = DarkSurfaceVariant
                            ) {
                                Text(
                                    template.duration,
                                    color = TextSecondary,
                                    fontSize = 10.sp,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            template.description,
                            color = TextSecondary,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Button(
                        onClick = onCreateChallenge,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text("Start", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clickable(onClick = onCreateChallenge),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceVariant.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = EmeraldPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Create Custom Challenge",
                        color = EmeraldPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}
