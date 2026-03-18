package com.finfree.app.presentation.screens.challenges

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.finfree.app.data.model.Challenge
import com.finfree.app.presentation.theme.*

@Composable
fun CreateChallengeScreen(
    onBack: () -> Unit = {},
    viewModel: ChallengeViewModel = hiltViewModel()
) {
    val createState by viewModel.createState.collectAsState()
    var currentStep by remember { mutableIntStateOf(0) }
    val totalSteps = 4

    // Navigate back on successful creation
    LaunchedEffect(createState.createdChallengeId) {
        if (createState.createdChallengeId != null) {
            viewModel.resetCreateState()
            onBack()
        }
    }

    // ── Form State ──
    var challengeName by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableIntStateOf(-1) }
    var description by remember { mutableStateOf("") }

    var targetAmount by remember { mutableStateOf("") }
    var currentAmount by remember { mutableStateOf("") }
    var selectedPeriod by remember { mutableIntStateOf(1) }  // 0=Weekly, 1=Monthly, 2=Custom
    var dailyLimit by remember { mutableStateOf("") }

    var rules by remember { mutableStateOf("") }
    var hasPenalty by remember { mutableStateOf(false) }
    var penaltyText by remember { mutableStateOf("") }

    var selectedVisibility by remember { mutableIntStateOf(0) }  // 0=Private, 1=Friends, 2=Public

    Scaffold(containerColor = DarkBackground) { paddingValues ->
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
                IconButton(onClick = {
                    if (currentStep > 0) currentStep-- else onBack()
                }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
                }
                Text(
                    "Create Challenge",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    "${currentStep + 1}/$totalSteps",
                    color = TextSecondary,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(end = 12.dp)
                )
            }

            // ── Progress Dots ──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                repeat(totalSteps) { step ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(
                                if (step <= currentStep) EmeraldPrimary else DarkSurfaceVariant
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // ── Step Content ──
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
            ) {
                when (currentStep) {
                    0 -> Step1GoalSetup(
                        name = challengeName,
                        onNameChange = { challengeName = it },
                        selectedCategory = selectedCategory,
                        onCategorySelect = { selectedCategory = it },
                        description = description,
                        onDescriptionChange = { description = it }
                    )
                    1 -> Step2BudgetSetup(
                        targetAmount = targetAmount,
                        onTargetChange = { targetAmount = it },
                        currentAmount = currentAmount,
                        onCurrentChange = { currentAmount = it },
                        selectedPeriod = selectedPeriod,
                        onPeriodSelect = { selectedPeriod = it },
                        dailyLimit = dailyLimit,
                        onDailyLimitChange = { dailyLimit = it }
                    )
                    2 -> Step3Rules(
                        rules = rules,
                        onRulesChange = { rules = it },
                        hasPenalty = hasPenalty,
                        onPenaltyToggle = { hasPenalty = it },
                        penaltyText = penaltyText,
                        onPenaltyChange = { penaltyText = it }
                    )
                    3 -> Step4Invite(
                        selectedVisibility = selectedVisibility,
                        onVisibilitySelect = { selectedVisibility = it }
                    )
                }
            }

            // ── Error message ──
            createState.error?.let { error ->
                Text(
                    text = error,
                    color = Color(0xFFEF4444),
                    fontSize = 13.sp,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                )
            }

            // ── Bottom Button ──
            Button(
                onClick = {
                    if (currentStep < totalSteps - 1) {
                        currentStep++
                    } else {
                        // Map form state to ViewModel
                        val categories = listOf("Saving", "Spending Limit", "Investment", "Debt Payoff")
                        val periods = listOf("Weekly", "Monthly", "Custom")
                        val visibilityOptions = listOf(
                            Challenge.VISIBILITY_PRIVATE,
                            Challenge.VISIBILITY_FRIENDS,
                            Challenge.VISIBILITY_PUBLIC
                        )

                        viewModel.createChallenge(
                            name = challengeName,
                            description = description,
                            category = categories.getOrElse(selectedCategory) { "Saving" },
                            targetAmount = targetAmount.toIntOrNull() ?: 0,
                            period = periods.getOrElse(selectedPeriod) { "Monthly" },
                            dailyLimit = dailyLimit.toIntOrNull() ?: 0,
                            rules = rules,
                            penalty = if (hasPenalty) penaltyText else "",
                            visibility = visibilityOptions.getOrElse(selectedVisibility) { Challenge.VISIBILITY_PRIVATE }
                        )
                    }
                },
                enabled = !createState.isCreating,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                shape = RoundedCornerShape(14.dp)
            ) {
                if (createState.isCreating) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = if (currentStep < totalSteps - 1) "Continue" else "Create Challenge 🚀",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    if (currentStep < totalSteps - 1) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, null, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}

// ══════════════════════════════════════════════
//  STEP 1: Goal Setup
// ══════════════════════════════════════════════
@Composable
private fun Step1GoalSetup(
    name: String,
    onNameChange: (String) -> Unit,
    selectedCategory: Int,
    onCategorySelect: (Int) -> Unit,
    description: String,
    onDescriptionChange: (String) -> Unit
) {
    val categories = listOf(
        "💰" to "Saving",
        "🛒" to "Spending Limit",
        "📈" to "Investment",
        "💳" to "Debt Payoff"
    )

    StepHeader("🎯", "Set Your Goal", "What challenge do you want to conquer?")

    Spacer(modifier = Modifier.height(20.dp))

    // Challenge Name
    Text("Challenge Name", color = TextSecondary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    Spacer(modifier = Modifier.height(6.dp))
    OutlinedTextField(
        value = name,
        onValueChange = onNameChange,
        placeholder = { Text("e.g., No-Spend November", color = TextSecondary.copy(alpha = 0.5f)) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = EmeraldPrimary,
            unfocusedBorderColor = DarkSurfaceVariant,
            cursorColor = EmeraldPrimary,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White
        ),
        singleLine = true
    )

    Spacer(modifier = Modifier.height(18.dp))

    // Category
    Text("Category", color = TextSecondary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    Spacer(modifier = Modifier.height(8.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        categories.forEachIndexed { index, (emoji, label) ->
            val isSelected = selectedCategory == index
            Card(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onCategorySelect(index) }
                    .then(
                        if (isSelected) Modifier.border(1.5.dp, EmeraldPrimary, RoundedCornerShape(14.dp))
                        else Modifier
                    ),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) EmeraldPrimary.copy(alpha = 0.1f) else DarkSurface
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(emoji, fontSize = 24.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        label,
                        color = if (isSelected) EmeraldPrimary else TextSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(18.dp))

    // Description
    Text("Description", color = TextSecondary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    Spacer(modifier = Modifier.height(6.dp))
    OutlinedTextField(
        value = description,
        onValueChange = onDescriptionChange,
        placeholder = { Text("Short description of your challenge...", color = TextSecondary.copy(alpha = 0.5f)) },
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = EmeraldPrimary,
            unfocusedBorderColor = DarkSurfaceVariant,
            cursorColor = EmeraldPrimary,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White
        ),
        maxLines = 4
    )
}

// ══════════════════════════════════════════════
//  STEP 2: Budget Setup
// ══════════════════════════════════════════════
@Composable
private fun Step2BudgetSetup(
    targetAmount: String,
    onTargetChange: (String) -> Unit,
    currentAmount: String,
    onCurrentChange: (String) -> Unit,
    selectedPeriod: Int,
    onPeriodSelect: (Int) -> Unit,
    dailyLimit: String,
    onDailyLimitChange: (String) -> Unit
) {
    val periods = listOf("Weekly", "Monthly", "Custom")

    StepHeader("💰", "Set Your Budget", "How much do you want to save or limit?")

    Spacer(modifier = Modifier.height(20.dp))

    // Target Amount
    Text("Target Amount", color = TextSecondary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    Spacer(modifier = Modifier.height(6.dp))
    OutlinedTextField(
        value = targetAmount,
        onValueChange = onTargetChange,
        placeholder = { Text("₹10,000", color = TextSecondary.copy(alpha = 0.5f)) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        leadingIcon = { Text("₹", color = EmeraldPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.padding(start = 8.dp)) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = EmeraldPrimary,
            unfocusedBorderColor = DarkSurfaceVariant,
            cursorColor = EmeraldPrimary,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White
        ),
        singleLine = true
    )

    Spacer(modifier = Modifier.height(14.dp))

    // Current Amount
    Text("Starting Amount", color = TextSecondary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    Spacer(modifier = Modifier.height(6.dp))
    OutlinedTextField(
        value = currentAmount,
        onValueChange = onCurrentChange,
        placeholder = { Text("₹0", color = TextSecondary.copy(alpha = 0.5f)) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        leadingIcon = { Text("₹", color = EmeraldPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.padding(start = 8.dp)) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = EmeraldPrimary,
            unfocusedBorderColor = DarkSurfaceVariant,
            cursorColor = EmeraldPrimary,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White
        ),
        singleLine = true
    )

    Spacer(modifier = Modifier.height(18.dp))

    // Budget Period
    Text("Budget Period", color = TextSecondary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    Spacer(modifier = Modifier.height(8.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        periods.forEachIndexed { index, label ->
            val isSelected = selectedPeriod == index
            FilterChip(
                selected = isSelected,
                onClick = { onPeriodSelect(index) },
                label = {
                    Text(
                        label,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = EmeraldPrimary,
                    selectedLabelColor = Color.White,
                    containerColor = DarkSurface,
                    labelColor = TextSecondary
                ),
                border = FilterChipDefaults.filterChipBorder(
                    borderColor = DarkSurfaceVariant,
                    selectedBorderColor = Color.Transparent,
                    enabled = true,
                    selected = isSelected
                )
            )
        }
    }

    Spacer(modifier = Modifier.height(18.dp))

    // Daily Spending Limit (optional)
    Text("Daily Spending Limit (optional)", color = TextSecondary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    Spacer(modifier = Modifier.height(6.dp))
    OutlinedTextField(
        value = dailyLimit,
        onValueChange = onDailyLimitChange,
        placeholder = { Text("Max spend per day", color = TextSecondary.copy(alpha = 0.5f)) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        leadingIcon = { Text("₹", color = EmeraldPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.padding(start = 8.dp)) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = EmeraldPrimary,
            unfocusedBorderColor = DarkSurfaceVariant,
            cursorColor = EmeraldPrimary,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White
        ),
        singleLine = true
    )
}

// ══════════════════════════════════════════════
//  STEP 3: Rules & Rewards
// ══════════════════════════════════════════════
@Composable
private fun Step3Rules(
    rules: String,
    onRulesChange: (String) -> Unit,
    hasPenalty: Boolean,
    onPenaltyToggle: (Boolean) -> Unit,
    penaltyText: String,
    onPenaltyChange: (String) -> Unit
) {
    StepHeader("📜", "Rules & Rewards", "Set the ground rules and milestone rewards")

    Spacer(modifier = Modifier.height(20.dp))

    // Rules
    Text("Challenge Rules", color = TextSecondary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    Spacer(modifier = Modifier.height(6.dp))
    OutlinedTextField(
        value = rules,
        onValueChange = onRulesChange,
        placeholder = { Text("e.g., No eating out, no online shopping...", color = TextSecondary.copy(alpha = 0.5f)) },
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = EmeraldPrimary,
            unfocusedBorderColor = DarkSurfaceVariant,
            cursorColor = EmeraldPrimary,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White
        ),
        maxLines = 4
    )

    Spacer(modifier = Modifier.height(20.dp))

    // Milestone Rewards
    Text("Milestone Rewards", color = TextSecondary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    Spacer(modifier = Modifier.height(8.dp))

    val milestones = listOf(
        Triple("25%", "🥉", "Bronze Badge"),
        Triple("50%", "🥈", "Silver Badge"),
        Triple("75%", "🥇", "Gold Badge"),
        Triple("100%", "🏆", "Champion Badge")
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        milestones.forEach { (percent, emoji, label) ->
            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(emoji, fontSize = 22.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(percent, color = EmeraldPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(label, color = TextSecondary, fontSize = 9.sp, textAlign = TextAlign.Center)
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(20.dp))

    // Penalty Toggle
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Penalty / Forfeit", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                Text("Add a penalty if you break the rules", color = TextSecondary, fontSize = 12.sp)
            }
            Switch(
                checked = hasPenalty,
                onCheckedChange = onPenaltyToggle,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = EmeraldPrimary,
                    uncheckedThumbColor = TextSecondary,
                    uncheckedTrackColor = DarkSurfaceVariant
                )
            )
        }
    }

    AnimatedVisibility(
        visible = hasPenalty,
        enter = expandVertically(),
        exit = shrinkVertically()
    ) {
        Column {
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = penaltyText,
                onValueChange = onPenaltyChange,
                placeholder = { Text("e.g., Donate ₹500 to charity", color = TextSecondary.copy(alpha = 0.5f)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = StatusWarning,
                    unfocusedBorderColor = DarkSurfaceVariant,
                    cursorColor = StatusWarning,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                singleLine = true
            )
        }
    }
}

// ══════════════════════════════════════════════
//  STEP 4: Invite Friends
// ══════════════════════════════════════════════
@Composable
private fun Step4Invite(
    selectedVisibility: Int,
    onVisibilitySelect: (Int) -> Unit
) {
    val visibilityOptions = listOf(
        Triple("🔒", "Private", "Only you can see"),
        Triple("👥", "Friends Only", "Visible to friends"),
        Triple("🌍", "Public", "Anyone can join")
    )

    val friendsList = listOf(
        Triple("P", "Priya Mehta", "+91 98765 43210"),
        Triple("R", "Raj Kumar", "+91 87654 32109"),
        Triple("A", "Ankit Sharma", "+91 76543 21098"),
        Triple("N", "Neha Reddy", "+91 65432 10987"),
        Triple("D", "Divya Tiwari", "+91 54321 09876")
    )

    var invitedFriends by remember { mutableStateOf(setOf<Int>()) }

    StepHeader("👥", "Invite Friends", "Challenge together, grow together!")

    Spacer(modifier = Modifier.height(20.dp))

    // Visibility
    Text("Visibility", color = TextSecondary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    Spacer(modifier = Modifier.height(8.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        visibilityOptions.forEachIndexed { index, (emoji, label, desc) ->
            val isSelected = selectedVisibility == index
            Card(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onVisibilitySelect(index) }
                    .then(
                        if (isSelected) Modifier.border(1.5.dp, EmeraldPrimary, RoundedCornerShape(14.dp))
                        else Modifier
                    ),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) EmeraldPrimary.copy(alpha = 0.1f) else DarkSurface
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(emoji, fontSize = 20.sp)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(label, color = if (isSelected) EmeraldPrimary else Color.White, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, textAlign = TextAlign.Center)
                    Text(desc, color = TextSecondary, fontSize = 9.sp, textAlign = TextAlign.Center)
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(20.dp))

    // Friends List
    Text("Invite Friends", color = TextSecondary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    Spacer(modifier = Modifier.height(8.dp))

    friendsList.forEachIndexed { index, (initial, name, phone) ->
        val isInvited = index in invitedFriends
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 3.dp)
                .clickable {
                    invitedFriends = if (isInvited) invitedFriends - index else invitedFriends + index
                },
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isInvited) EmeraldPrimary.copy(alpha = 0.08f) else DarkSurface
            )
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(38.dp),
                    shape = CircleShape,
                    color = if (isInvited) EmeraldPrimary.copy(alpha = 0.2f) else DarkSurfaceVariant
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(initial, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(name, color = Color.White, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                    Text(phone, color = TextSecondary, fontSize = 12.sp)
                }
                Surface(
                    modifier = Modifier.size(28.dp),
                    shape = CircleShape,
                    color = if (isInvited) EmeraldPrimary else DarkSurfaceVariant
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (isInvited) {
                            Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    // Share options
    Text("Or share via", color = TextSecondary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    Spacer(modifier = Modifier.height(8.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        listOf("📱" to "WhatsApp", "💬" to "SMS", "🔗" to "Copy Link").forEach { (emoji, label) ->
            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(emoji, fontSize = 22.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(label, color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

// ── Shared Step Header ──
@Composable
private fun StepHeader(emoji: String, title: String, subtitle: String) {
    Column {
        Text(emoji, fontSize = 36.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp)
        Text(subtitle, color = TextSecondary, fontSize = 14.sp)
    }
}
