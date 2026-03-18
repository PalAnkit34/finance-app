package com.finfree.app.presentation.screens.auth

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finfree.app.data.auth.FirebaseAuthHelper
import com.finfree.app.data.auth.FirebasePhoneAuthService
import com.finfree.app.presentation.theme.*
import kotlinx.coroutines.launch

@Composable
fun OnboardingProgressBar(currentStep: Int, totalSteps: Int = 6) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "$currentStep of $totalSteps",
                color = TextSecondary,
                fontSize = 14.sp
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { currentStep.toFloat() / totalSteps },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp),
            color = EmeraldPrimary,
            trackColor = DarkSurfaceVariant,
        )
    }
}

// ========== STEP 1: Name, Avatar & Language ==========
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingStep1(
    onBack: () -> Unit = {},
    onContinue: (name: String, language: String, avatarKey: String) -> Unit = { _, _, _ -> }
) {
    var name by remember { mutableStateOf("") }
    var selectedLanguage by remember { mutableStateOf("English") }
    var selectedAvatarKey by remember { mutableStateOf("person") }
    val languages = listOf("English", "हिन्दी", "Both")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(DarkBackground, DarkSurface)))
            .padding(24.dp)
    ) {
        // Back + Progress
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
        }
        Spacer(modifier = Modifier.height(8.dp))
        OnboardingProgressBar(currentStep = 1)

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Let's start simple!",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "What should we call you?",
            fontSize = 16.sp,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Enter your name") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = EmeraldPrimary,
                unfocusedBorderColor = DarkSurfaceVariant,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                cursorColor = EmeraldPrimary,
                focusedLabelColor = EmeraldPrimary,
                unfocusedLabelColor = TextSecondary
            )
        )

        Spacer(modifier = Modifier.height(28.dp))

        // ===== AVATAR PICKER =====
        Text(
            text = "Choose Your Avatar",
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(14.dp))

        val avatarOptions: List<Pair<String, androidx.compose.ui.graphics.vector.ImageVector>> = listOf(
            Pair("person",   Icons.Default.Person),
            Pair("man",      Icons.Default.AccountCircle),
            Pair("woman",    Icons.Default.Face),
            Pair("elderly",  Icons.Default.Elderly),
            Pair("child",    Icons.Default.ChildCare),
            Pair("star",     Icons.Default.Star)
        )


        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            avatarOptions.forEach { (key, icon) ->
                val isSelected = selectedAvatarKey == key
                Surface(
                    modifier = Modifier
                        .size(52.dp)
                        .clickable { selectedAvatarKey = key },
                    shape = CircleShape,
                    color = if (isSelected) EmeraldPrimary.copy(alpha = 0.2f)
                            else DarkSurfaceVariant.copy(alpha = 0.4f),
                    border = if (isSelected)
                        androidx.compose.foundation.BorderStroke(2.dp, EmeraldPrimary)
                    else null
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = key,
                            tint = if (isSelected) EmeraldPrimary else Color.White.copy(alpha = 0.6f),
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "Preferred Language",
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            languages.forEach { lang ->
                FilterChip(
                    selected = selectedLanguage == lang,
                    onClick = { selectedLanguage = lang },
                    label = { Text(lang) },
                    shape = RoundedCornerShape(12.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = EmeraldPrimary.copy(alpha = 0.15f),
                        selectedLabelColor = EmeraldPrimary,
                        containerColor = Color.Transparent,
                        labelColor = TextSecondary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        borderColor = DarkSurfaceVariant,
                        selectedBorderColor = EmeraldPrimary,
                        enabled = true,
                        selected = selectedLanguage == lang
                    )
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = { onContinue(name, selectedLanguage, selectedAvatarKey) },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
            enabled = name.isNotBlank()
        ) {
            Text("Continue", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

// ========== STEP 2: Income Range ==========
@Composable
fun OnboardingStep2(
    onBack: () -> Unit = {},
    onContinue: (incomeRange: String) -> Unit = {}
) {
    var selectedRange by remember { mutableStateOf("") }
    val ranges = listOf(
        "₹0 – ₹15,000",
        "₹15,000 – ₹30,000",
        "₹30,000 – ₹50,000",
        "₹50,000 – ₹1,00,000",
        "₹1,00,000+",
        "Prefer not to say"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(DarkBackground, DarkSurface)))
            .padding(24.dp)
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
        }
        Spacer(modifier = Modifier.height(8.dp))
        OnboardingProgressBar(currentStep = 3)

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "What's your monthly income?",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "This helps us set realistic budgets for you",
            fontSize = 16.sp,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(24.dp))

        ranges.forEach { range ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clickable { selectedRange = range },
                shape = RoundedCornerShape(12.dp),
                color = if (selectedRange == range)
                    EmeraldPrimary.copy(alpha = 0.15f)
                else
                    DarkSurfaceVariant.copy(alpha = 0.4f),
                border = if (selectedRange == range)
                    androidx.compose.foundation.BorderStroke(1.5.dp, EmeraldPrimary)
                else null
            ) {
                Text(
                    text = range,
                    modifier = Modifier.padding(16.dp),
                    color = if (selectedRange == range) EmeraldPrimary else Color.White,
                    fontWeight = if (selectedRange == range) FontWeight.SemiBold else FontWeight.Normal,
                    fontSize = 16.sp
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = { onContinue(selectedRange) },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
            enabled = selectedRange.isNotEmpty()
        ) {
            Text("Continue", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

// ========== STEP 3: Expense Categories ==========
@Composable
fun OnboardingStep3(
    onBack: () -> Unit = {},
    onContinue: (categories: List<String>) -> Unit = {}
) {
    val allCategories = listOf(
        "🍕 Food & Dining", "🛍️ Shopping", "🚗 Transport",
        "💡 Bills & Utilities", "🎬 Entertainment", "💊 Health",
        "📚 Education", "🏡 Rent", "💄 Personal Care",
        "✈️ Travel", "🎁 Gifts", "📦 Other"
    )
    var selected by remember { mutableStateOf(setOf("🍕 Food & Dining", "🚗 Transport", "💡 Bills & Utilities")) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(DarkBackground, DarkSurface)))
            .padding(24.dp)
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
        }
        Spacer(modifier = Modifier.height(8.dp))
        OnboardingProgressBar(currentStep = 4)

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Where does your money go?",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Select your spending categories (pick at least 3)",
            fontSize = 16.sp,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Category grid (2 columns using FlowRow-like layout)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            allCategories.chunked(2).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEach { category ->
                        val isSelected = category in selected
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    selected = if (isSelected) selected - category
                                    else selected + category
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected)
                                EmeraldPrimary.copy(alpha = 0.15f)
                            else
                                DarkSurfaceVariant.copy(alpha = 0.4f),
                            border = if (isSelected)
                                androidx.compose.foundation.BorderStroke(1.5.dp, EmeraldPrimary)
                            else null
                        ) {
                            Text(
                                text = category,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
                                color = if (isSelected) EmeraldPrimary else Color.White,
                                fontSize = 14.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                    }
                    // If odd number in row, add spacer
                    if (row.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = { onContinue(selected.toList()) },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
            enabled = selected.size >= 3
        ) {
            Text("Continue", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

// ========== STEP 4: Financial Goal ==========
@Composable
fun OnboardingStep4(
    onBack: () -> Unit = {},
    onContinue: (goal: String) -> Unit = {}
) {
    var selectedGoal by remember { mutableStateOf("") }
    val goals = listOf(
        "💰 Save More Money" to "Build a savings habit",
        "📊 Track Expenses" to "Know where money goes",
        "🎯 Achieve a Goal" to "Save for something specific",
        "📚 Learn Finance" to "Understand money better",
        "💳 Pay Off Debt" to "Become debt-free",
        "🚨 Emergency Fund" to "Be prepared for surprises"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(DarkBackground, DarkSurface)))
            .padding(24.dp)
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
        }
        Spacer(modifier = Modifier.height(8.dp))
        OnboardingProgressBar(currentStep = 5)

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "What's your top priority?",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "We'll personalize your experience",
            fontSize = 16.sp,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(24.dp))

        goals.forEach { (goal, subtitle) ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clickable { selectedGoal = goal },
                shape = RoundedCornerShape(12.dp),
                color = if (selectedGoal == goal)
                    EmeraldPrimary.copy(alpha = 0.15f)
                else
                    DarkSurfaceVariant.copy(alpha = 0.4f),
                border = if (selectedGoal == goal)
                    androidx.compose.foundation.BorderStroke(1.5.dp, EmeraldPrimary)
                else null
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = goal,
                        color = if (selectedGoal == goal) EmeraldPrimary else Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = { onContinue(selectedGoal) },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
            enabled = selectedGoal.isNotEmpty()
        ) {
            Text("Continue", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

// ========== STEP 5: Account Creation ==========
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingStep5(
    onBack: () -> Unit = {},
    onCreateAccount: (phone: String, verificationId: String) -> Unit = { _, _ -> },
    onGoogleSignInComplete: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val firebaseAuth = remember { FirebaseAuthHelper() }
    val firebasePhoneAuth = remember { FirebasePhoneAuthService() }

    var phoneNumber by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Google Sign-In launcher
    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            scope.launch {
                isLoading = true
                val authResult = firebaseAuth.handleGoogleSignInResult(result.data)
                authResult.fold(
                    onSuccess = {
                        isLoading = false
                        android.widget.Toast.makeText(
                            context, "Welcome, ${it.displayName}! 🎉", android.widget.Toast.LENGTH_SHORT
                        ).show()
                        onGoogleSignInComplete()
                    },
                    onFailure = {
                        isLoading = false
                        errorMessage = it.message ?: "Google Sign-In failed"
                    }
                )
            }
        } else {
            isLoading = false
            errorMessage = "Google Sign-In was cancelled"
        }
    }

    // Email sign-up state
    var showEmailFields by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(DarkBackground, DarkSurface)))
            .padding(24.dp)
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
        }
        Spacer(modifier = Modifier.height(8.dp))
        OnboardingProgressBar(currentStep = 6)

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Almost there!",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Create your account to save your progress",
            fontSize = 16.sp,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Phone number input (mandatory for all paths)
        OutlinedTextField(
            value = phoneNumber,
            onValueChange = { newValue ->
                // Only allow digits, max 10
                val filtered = newValue.filter { it.isDigit() }
                if (filtered.length <= 10) phoneNumber = filtered
            },
            label = { Text("Phone Number") },
            placeholder = { Text("Enter 10-digit number") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                keyboardType = androidx.compose.ui.text.input.KeyboardType.Phone
            ),
            leadingIcon = {
                Text(
                    text = "+91",
                    color = EmeraldPrimary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(start = 12.dp)
                )
            },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = EmeraldPrimary,
                unfocusedBorderColor = DarkSurfaceVariant,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                cursorColor = EmeraldPrimary,
                focusedLabelColor = EmeraldPrimary,
                unfocusedLabelColor = TextSecondary
            )
        )

        // Email fields (shown when Email is selected)
        if (showEmailFields) {
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                placeholder = { Text("yourname@email.com") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Email
                ),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = EmeraldPrimary,
                    unfocusedBorderColor = DarkSurfaceVariant,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = EmeraldPrimary,
                    focusedLabelColor = EmeraldPrimary,
                    unfocusedLabelColor = TextSecondary
                )
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                placeholder = { Text("Min 6 characters") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Password
                ),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = EmeraldPrimary,
                    unfocusedBorderColor = DarkSurfaceVariant,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = EmeraldPrimary,
                    focusedLabelColor = EmeraldPrimary,
                    unfocusedLabelColor = TextSecondary
                )
            )
        }

        // Error message
        if (errorMessage != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = errorMessage!!,
                color = StatusError,
                fontSize = 13.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Or sign up with
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HorizontalDivider(modifier = Modifier.weight(1f), color = DarkSurfaceVariant)
            Text(text = "  or sign up with  ", color = TextSecondary, fontSize = 13.sp)
            HorizontalDivider(modifier = Modifier.weight(1f), color = DarkSurfaceVariant)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Google Sign-In with actual Google icon
            OutlinedButton(
                onClick = {
                    if (phoneNumber.length != 10) {
                        errorMessage = "Please enter phone number first"
                        return@OutlinedButton
                    }
                    isLoading = true
                    errorMessage = null
                    val signInIntent = firebaseAuth.getSignInIntent(context)
                    googleSignInLauncher.launch(signInIntent)
                },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkSurfaceVariant),
                enabled = !isLoading
            ) {
                Icon(
                    painter = androidx.compose.ui.res.painterResource(id = com.finfree.app.R.drawable.ic_google),
                    contentDescription = "Google",
                    modifier = Modifier.size(20.dp),
                    tint = Color.Unspecified
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Google", color = Color.White, fontWeight = FontWeight.Medium)
            }
            // Email Sign-Up
            OutlinedButton(
                onClick = {
                    showEmailFields = !showEmailFields
                    errorMessage = null
                },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (showEmailFields) EmeraldPrimary else DarkSurfaceVariant
                )
            ) {
                Text("📧 Email", color = if (showEmailFields) EmeraldPrimary else Color.White)
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Terms
        Text(
            text = "By creating an account, you agree to our Terms of Service and Privacy Policy",
            color = TextSecondary,
            fontSize = 12.sp,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Create Account button
        Button(
            onClick = {
                errorMessage = null
                if (phoneNumber.length != 10) {
                    errorMessage = "Please enter a valid 10-digit phone number"
                    return@Button
                }

                // Format phone with country code for OTP verification
                val formattedPhone = "+91$phoneNumber"

                if (showEmailFields) {
                    // Email + Phone sign-up
                    if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                        errorMessage = "Please enter a valid email address"
                        return@Button
                    }
                    if (password.length < 6) {
                        errorMessage = "Password must be at least 6 characters"
                        return@Button
                    }
                    isLoading = true
                    scope.launch {
                        val result = firebaseAuth.signUpWithEmail(email, password)
                        result.fold(
                            onSuccess = {
                                // After email signup, verify phone via Firebase
                                firebasePhoneAuth.startVerification(
                                    phoneNumber = formattedPhone,
                                    activity = context as android.app.Activity,
                                    onCodeSent = { verificationId ->
                                        isLoading = false
                                        onCreateAccount(formattedPhone, verificationId)
                                    },
                                    onVerificationCompleted = {
                                        isLoading = false
                                        onGoogleSignInComplete() // Auto-verified, skip OTP
                                    },
                                    onVerificationFailed = { msg ->
                                        isLoading = false
                                        errorMessage = msg
                                    }
                                )
                            },
                            onFailure = {
                                isLoading = false
                                errorMessage = it.message ?: "Sign-up failed"
                            }
                        )
                    }
                } else {
                    // Phone-only: start Firebase verification
                    isLoading = true
                    firebasePhoneAuth.startVerification(
                        phoneNumber = formattedPhone,
                        activity = context as android.app.Activity,
                        onCodeSent = { verificationId ->
                            isLoading = false
                            onCreateAccount(formattedPhone, verificationId)
                        },
                        onVerificationCompleted = {
                            isLoading = false
                            onGoogleSignInComplete() // Auto-verified, skip OTP
                        },
                        onVerificationFailed = { msg ->
                            isLoading = false
                            errorMessage = msg
                        }
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
            enabled = phoneNumber.length == 10 && !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Text("Create Account", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
