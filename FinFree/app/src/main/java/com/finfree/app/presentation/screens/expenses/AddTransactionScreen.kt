package com.finfree.app.presentation.screens.expenses

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.finfree.app.data.location.LocationService
import com.finfree.app.presentation.theme.*
import kotlinx.coroutines.launch

// =====================================================
// ===== CATEGORY DATA =====
// =====================================================

data class TransactionCategory(val emoji: String, val name: String)

val DEFAULT_EXPENSE_CATEGORIES = listOf(
    TransactionCategory("💡", "Bills"),
    TransactionCategory("🎓", "Debt"),
    TransactionCategory("📚", "Education"),
    TransactionCategory("🎬", "Entertainment"),
    TransactionCategory("🍕", "Food"),
    TransactionCategory("🛍️", "Shopping"),
    TransactionCategory("🚗", "Transport"),
    TransactionCategory("💊", "Health"),
    TransactionCategory("💇", "Personal"),
    TransactionCategory("🏋️", "Fitness"),
    TransactionCategory("🎁", "Gifts"),
    TransactionCategory("📦", "Other")
)

val DEFAULT_INCOME_CATEGORIES = listOf(
    TransactionCategory("💰", "Salary"),
    TransactionCategory("📈", "Investment"),
    TransactionCategory("💼", "Freelance"),
    TransactionCategory("🏦", "Interest"),
    TransactionCategory("🎁", "Gift"),
    TransactionCategory("💵", "Refund"),
    TransactionCategory("📦", "Other")
)

// =====================================================
// ===== COLORS (shared across package) =====
// =====================================================

internal val ExpenseRed = Color(0xFFFF5252)
internal val ExpenseRedDark = Color(0xFFD32F2F)
internal val IncomeGreen = Color(0xFF4CAF50)
internal val IncomeGreenDark = Color(0xFF388E3C)

// =====================================================
// ===== MAIN SCREEN =====
// =====================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionScreen(
    onNavigateBack: () -> Unit = {},
    onNavigateToAddAccount: () -> Unit = {},
    viewModel: AddTransactionViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val locationService = remember { LocationService(context) }

    // ===== STATE =====
    var isExpense by remember { mutableStateOf(true) }
    var amount by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<TransactionCategory?>(null) }
    var note by remember { mutableStateOf("") }
    var selectedAccountId by remember { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }
    var showAllCategories by remember { mutableStateOf(false) }
    var showAddCategoryDialog by remember { mutableStateOf(false) }
    var newCategoryEmoji by remember { mutableStateOf("📌") }
    var newCategoryName by remember { mutableStateOf("") }
    var splitEnabled by remember { mutableStateOf(false) }
    var showSplitSheet by remember { mutableStateOf(false) }

    // Location state — auto-fetched
    var capturedLat by remember { mutableStateOf<Double?>(null) }
    var capturedLng by remember { mutableStateOf<Double?>(null) }
    var capturedLocationName by remember { mutableStateOf<String?>(null) }
    var isCapturingLocation by remember { mutableStateOf(false) }

    // Custom categories
    var customExpenseCategories by remember { mutableStateOf<List<TransactionCategory>>(emptyList()) }
    var customIncomeCategories by remember { mutableStateOf<List<TransactionCategory>>(emptyList()) }

    val allExpenseCategories = DEFAULT_EXPENSE_CATEGORIES + customExpenseCategories
    val allIncomeCategories = DEFAULT_INCOME_CATEGORIES + customIncomeCategories
    val currentCategories = if (isExpense) allExpenseCategories else allIncomeCategories
    val visibleCategories = currentCategories.take(4)

    // Accounts from DB
    val accounts by viewModel.accounts.collectAsState()

    // Colors
    val accentColor = if (isExpense) ExpenseRed else IncomeGreen
    val accentDark = if (isExpense) ExpenseRedDark else IncomeGreenDark

    // Auto-fetch location on launch
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            isCapturingLocation = true
            coroutineScope.launch {
                val loc = locationService.captureLocation()
                if (loc != null) {
                    capturedLat = loc.latitude
                    capturedLng = loc.longitude
                    capturedLocationName = loc.placeName
                }
                isCapturingLocation = false
            }
        }
    }

    LaunchedEffect(Unit) {
        val hasPermission = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPermission) {
            isCapturingLocation = true
            val loc = locationService.captureLocation()
            if (loc != null) {
                capturedLat = loc.latitude
                capturedLng = loc.longitude
                capturedLocationName = loc.placeName
            }
            isCapturingLocation = false
        } else {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    // Reset category when switching modes
    LaunchedEffect(isExpense) {
        selectedCategory = null
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add Transaction", fontWeight = FontWeight.Bold, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground)
            )
        },
        containerColor = DarkBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // ===== 1. EXPENSE / INCOME TOGGLE =====
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = DarkSurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(4.dp)) {
                    // Expense tab
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(24.dp))
                            .clickable { isExpense = true },
                        shape = RoundedCornerShape(24.dp),
                        color = if (isExpense) ExpenseRed else Color.Transparent
                    ) {
                        Text(
                            text = "Expense",
                            color = if (isExpense) Color.White else TextSecondary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    }
                    // Income tab
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(24.dp))
                            .clickable { isExpense = false },
                        shape = RoundedCornerShape(24.dp),
                        color = if (!isExpense) IncomeGreen else Color.Transparent
                    ) {
                        Text(
                            text = "Income",
                            color = if (!isExpense) Color.White else TextSecondary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // ===== 2. AMOUNT INPUT (CENTERED) =====
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("₹", color = accentColor, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    if (amount.isEmpty()) {
                        Text(
                            "0",
                            color = TextSecondary.copy(alpha = 0.5f),
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    androidx.compose.foundation.text.BasicTextField(
                        value = amount,
                        onValueChange = { newVal ->
                            if (newVal.all { it.isDigit() } && newVal.length <= 8) {
                                amount = newVal
                            }
                        },
                        textStyle = TextStyle(
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // ===== 3. CATEGORY GRID =====
            Text("Category", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                visibleCategories.forEach { cat ->
                    CategoryChip(
                        category = cat,
                        isSelected = selectedCategory == cat,
                        accentColor = accentColor,
                        onClick = { selectedCategory = cat },
                        modifier = Modifier.weight(1f)
                    )
                }
                // "More" / "etc" button
                if (currentCategories.size > 4) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { showAllCategories = true },
                        shape = RoundedCornerShape(16.dp),
                        color = DarkSurface
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                Icons.Default.MoreHoriz,
                                "More",
                                tint = TextSecondary,
                                modifier = Modifier.size(28.dp)
                            )
                            Text("More", color = TextSecondary, fontSize = 11.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // ===== 4. NOTE (OPTIONAL) =====
            OutlinedTextField(
                value = note,
                onValueChange = { if (it.length <= 100) note = it },
                placeholder = { Text("Note (optional)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accentColor,
                    unfocusedBorderColor = DarkSurfaceVariant,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = accentColor,
                    focusedPlaceholderColor = TextSecondary,
                    unfocusedPlaceholderColor = TextSecondary
                )
            )

            Spacer(modifier = Modifier.height(20.dp))

            // ===== 5. ACCOUNT SELECTOR =====
            Text("Account", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(10.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(accounts) { account ->
                    val isSelected = selectedAccountId == account.id
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { selectedAccountId = account.id },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) accentColor.copy(alpha = 0.15f) else DarkSurface,
                        border = if (isSelected) BorderStroke(1.5.dp, accentColor) else null
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val icon = when (account.type) {
                                "Cash" -> Icons.Default.AccountBalanceWallet
                                "Credit Card" -> Icons.Default.CreditCard
                                "UPI" -> Icons.Default.PhoneAndroid
                                else -> Icons.Default.AccountBalance
                            }
                            Icon(icon, account.name, tint = if (isSelected) accentColor else TextSecondary, modifier = Modifier.size(20.dp))
                            Column {
                                Text(
                                    account.name,
                                    color = if (isSelected) accentColor else Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    "₹${String.format("%.0f", account.balance)}",
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }

                // "Add New" button
                item {
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onNavigateToAddAccount() },
                        shape = RoundedCornerShape(14.dp),
                        color = DarkSurface,
                        border = BorderStroke(1.dp, DarkSurfaceVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.Add, "Add", tint = accentColor, modifier = Modifier.size(18.dp))
                            Text("Add New", color = accentColor, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ===== 6. LOCATION (AUTO-FETCHED) =====
            if (capturedLocationName != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = accentColor.copy(alpha = 0.08f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("📍", fontSize = 16.sp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            capturedLocationName!!,
                            color = accentColor,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            "✕",
                            color = TextSecondary,
                            fontSize = 16.sp,
                            modifier = Modifier.clickable {
                                capturedLat = null
                                capturedLng = null
                                capturedLocationName = null
                            }
                        )
                    }
                }
            } else if (isCapturingLocation) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = DarkSurface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = accentColor,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Getting location...", color = TextSecondary, fontSize = 13.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ===== 7. SPLIT EXPENSE (ONLY FOR EXPENSES) =====
            AnimatedVisibility(visible = isExpense) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = DarkSurface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Group, "Split", tint = TextSecondary, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Split this expense", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Text("Quickly split with friends", color = TextSecondary, fontSize = 12.sp)
                        }
                        Switch(
                            checked = splitEnabled,
                            onCheckedChange = { splitEnabled = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = accentColor,
                                uncheckedThumbColor = TextSecondary,
                                uncheckedTrackColor = DarkBackground
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // ===== 8. SAVE BUTTON =====
            val buttonLabel = if (isExpense) "Add Expense" else "Add Income"
            val isFormValid = amount.isNotEmpty() && (amount.toIntOrNull() ?: 0) > 0 && selectedCategory != null

            Button(
                onClick = {
                    val amountInt = amount.toIntOrNull() ?: 0
                    val paymentMethod = if (selectedAccountId != null) {
                        accounts.find { it.id == selectedAccountId }?.type ?: "Cash"
                    } else "Cash"

                    if (isExpense && splitEnabled) {
                        // Show split sheet first
                        showSplitSheet = true
                    } else {
                        isSaving = true
                        if (isExpense) {
                            viewModel.saveExpense(
                                amount = amountInt,
                                category = selectedCategory?.name ?: "Other",
                                note = note,
                                paymentMethod = paymentMethod,
                                accountId = selectedAccountId,
                                lat = capturedLat,
                                lng = capturedLng,
                                locationName = capturedLocationName
                            )
                        } else {
                            viewModel.saveIncome(
                                amount = amountInt,
                                category = selectedCategory?.name ?: "Other",
                                note = note,
                                paymentMethod = paymentMethod,
                                accountId = selectedAccountId
                            )
                        }
                        onNavigateBack()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentColor,
                    disabledContainerColor = accentColor.copy(alpha = 0.3f)
                ),
                enabled = isFormValid && !isSaving
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        buttonLabel,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    // ===== ALL CATEGORIES DIALOG =====
    if (showAllCategories) {
        AlertDialog(
            onDismissRequest = { showAllCategories = false },
            containerColor = DarkSurface,
            title = {
                Text(
                    if (isExpense) "Expense Categories" else "Income Categories",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Grid: 4 per row
                    currentCategories.chunked(4).forEach { rowCategories ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowCategories.forEach { cat ->
                                CategoryChip(
                                    category = cat,
                                    isSelected = selectedCategory == cat,
                                    accentColor = accentColor,
                                    onClick = {
                                        selectedCategory = cat
                                        showAllCategories = false
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            // Fill empty spaces in last row
                            repeat(4 - rowCategories.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Add New Category button
                    OutlinedButton(
                        onClick = { showAddCategoryDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = accentColor),
                        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.5f))
                    ) {
                        Icon(Icons.Default.Add, "Add", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add New Category", fontWeight = FontWeight.Medium)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAllCategories = false }) {
                    Text("Close", color = accentColor)
                }
            }
        )
    }

    // ===== ADD NEW CATEGORY DIALOG =====
    if (showAddCategoryDialog) {
        AlertDialog(
            onDismissRequest = { showAddCategoryDialog = false },
            containerColor = DarkSurface,
            title = { Text("New Category", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    // Emoji picker row
                    Text("Pick an Emoji", color = TextSecondary, fontSize = 13.sp)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val emojis = listOf("📌", "🏠", "🐾", "✈️", "🎮", "🎵", "📱", "🧹", "🏡", "⚡", "🍼", "💻", "🎨", "🏫", "🚌", "💪")
                        items(emojis) { emoji ->
                            Surface(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .clickable { newCategoryEmoji = emoji },
                                shape = CircleShape,
                                color = if (newCategoryEmoji == emoji) accentColor.copy(alpha = 0.2f) else DarkSurfaceVariant,
                                border = if (newCategoryEmoji == emoji) BorderStroke(2.dp, accentColor) else null
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(emoji, fontSize = 22.sp)
                                }
                            }
                        }
                    }

                    // Name input
                    OutlinedTextField(
                        value = newCategoryName,
                        onValueChange = { if (it.length <= 20) newCategoryName = it },
                        label = { Text("Category Name") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = accentColor,
                            unfocusedBorderColor = DarkSurfaceVariant,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            cursorColor = accentColor,
                            focusedLabelColor = accentColor,
                            unfocusedLabelColor = TextSecondary
                        )
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (newCategoryName.isNotBlank()) {
                            val newCat = TransactionCategory(newCategoryEmoji, newCategoryName.trim())
                            if (isExpense) {
                                customExpenseCategories = customExpenseCategories + newCat
                            } else {
                                customIncomeCategories = customIncomeCategories + newCat
                            }
                            selectedCategory = newCat
                            newCategoryName = ""
                            newCategoryEmoji = "📌"
                            showAddCategoryDialog = false
                            showAllCategories = false
                        }
                    },
                    enabled = newCategoryName.isNotBlank()
                ) {
                    Text("Add", color = if (newCategoryName.isNotBlank()) accentColor else TextSecondary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddCategoryDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    // ===== SPLIT EXPENSE BOTTOM SHEET =====
    if (showSplitSheet) {
        val amountInt = amount.toIntOrNull() ?: 0
        SplitExpenseSheet(
            totalAmount = amountInt,
            category = selectedCategory?.name ?: "Other",
            onDismiss = { showSplitSheet = false },
            onConfirmSplit = { participants ->
                isSaving = true
                val paymentMethod = if (selectedAccountId != null) {
                    accounts.find { it.id == selectedAccountId }?.type ?: "Cash"
                } else "Cash"

                viewModel.saveExpenseWithSplit(
                    amount = amountInt,
                    category = selectedCategory?.name ?: "Other",
                    note = note,
                    paymentMethod = paymentMethod,
                    lat = capturedLat,
                    lng = capturedLng,
                    locationName = capturedLocationName,
                    participants = participants
                )
                showSplitSheet = false
                onNavigateBack()
            }
        )
    }
}

// =====================================================
// ===== CATEGORY CHIP COMPOSABLE =====
// =====================================================

@Composable
fun CategoryChip(
    category: TransactionCategory,
    isSelected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) accentColor.copy(alpha = 0.15f) else DarkSurface,
        border = if (isSelected) BorderStroke(2.dp, accentColor) else null
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Emoji icon surface
            Surface(
                modifier = Modifier.size(36.dp),
                shape = RoundedCornerShape(10.dp),
                color = if (isSelected) accentColor.copy(alpha = 0.2f) else DarkSurfaceVariant.copy(alpha = 0.5f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(category.emoji, fontSize = 18.sp)
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                category.name,
                color = if (isSelected) accentColor else TextSecondary,
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
