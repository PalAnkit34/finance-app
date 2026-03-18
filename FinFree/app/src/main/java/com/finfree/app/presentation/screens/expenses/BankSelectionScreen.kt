package com.finfree.app.presentation.screens.expenses

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.finfree.app.data.sms.BankInfo
import com.finfree.app.data.sms.BankSenderRegistry
import java.text.NumberFormat
import java.util.Locale
import com.finfree.app.presentation.components.FinFreeEmptyState

private val FinFreeGreen = Color(0xFF13EC5B)
private val DarkSurface = Color(0xFF1A1A2E)
private val DarkBackground = Color(0xFF0F0F1A)
private val DarkCard = Color(0xFF252540)

/**
 * Top banks shown prominently before the search section.
 * These match by displayName to the registry.
 */
private val topBankDisplayNames = listOf(
    "SBI", "HDFC", "ICICI", "Axis", "Kotak", "PNB",
    "BOB", "IndusInd", "YES", "IDFC", "Canara", "Union"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BankSelectionScreen(
    onNavigateBack: () -> Unit,
    viewModel: AutoExpenseViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val selectedBank by viewModel.selectedBank.collectAsState()
    val isSetupComplete by viewModel.isSetupComplete.collectAsState()
    val transactions by viewModel.transactions.collectAsState()
    val bankBalance by viewModel.bankBalance.collectAsState()

    var pickedBank by remember { mutableStateOf<BankInfo?>(null) }
    var balanceInput by remember { mutableStateOf("") }
    var searchQuery by remember { mutableStateOf("") }
    var isNotifEnabled by remember {
        mutableStateOf(viewModel.isNotificationListenerEnabled(context))
    }

    val allBanks = BankSenderRegistry.allBanks

    // Split into top banks and others
    val topBanks by remember {
        derivedStateOf {
            allBanks.filter { it.displayName in topBankDisplayNames }
        }
    }

    // Filtered results: search within ALL banks
    val filteredTopBanks by remember(searchQuery) {
        derivedStateOf {
            if (searchQuery.isBlank()) topBanks
            else topBanks.filter {
                it.bankName.contains(searchQuery, ignoreCase = true) ||
                        it.displayName.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    val otherBanks by remember(searchQuery) {
        derivedStateOf {
            val remaining = allBanks.filter { it.displayName !in topBankDisplayNames }
            if (searchQuery.isBlank()) remaining
            else remaining.filter {
                it.bankName.contains(searchQuery, ignoreCase = true) ||
                        it.displayName.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    val formatter = NumberFormat.getCurrencyInstance(Locale("en", "IN"))

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "SMS Auto-Detection",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // --- Notification Permission Status ---
            item {
                NotificationPermissionCard(
                    isEnabled = isNotifEnabled,
                    onEnableClick = {
                        viewModel.openNotificationListenerSettings(context)
                    }
                )
            }

            if (!isSetupComplete) {
                // ========== BANK SELECTION MODE ==========

                // --- Search Bar ---
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Search ${allBanks.size} banks...", color = Color.Gray) },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = "Search", tint = Color.Gray)
                        },
                        trailingIcon = {
                            if (searchQuery.isNotBlank()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Close, "Clear", tint = Color.Gray)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = FinFreeGreen,
                            unfocusedBorderColor = Color.Gray.copy(alpha = 0.3f),
                            cursorColor = FinFreeGreen,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )
                }

                // --- Top Banks Section ---
                if (filteredTopBanks.isNotEmpty()) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 8.dp)
                        ) {
                            Icon(
                                Icons.Default.Star,
                                contentDescription = null,
                                tint = Color(0xFFFFD700),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "Popular Banks",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    items(filteredTopBanks, key = { it.bankName }) { bank ->
                        BankCard(
                            bankInfo = bank,
                            isSelected = pickedBank?.bankName == bank.bankName,
                            isTopBank = true,
                            onClick = { pickedBank = bank }
                        )
                    }
                }

                // --- Other Banks Section ---
                if (otherBanks.isNotEmpty()) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 12.dp)
                        ) {
                            Icon(
                                Icons.Default.AccountBalance,
                                contentDescription = null,
                                tint = Color.Gray,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                if (searchQuery.isBlank()) "All Other Banks" else "Search Results",
                                color = Color.Gray,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "(${otherBanks.size})",
                                color = Color.Gray.copy(alpha = 0.6f),
                                fontSize = 12.sp
                            )
                        }
                    }

                    items(otherBanks, key = { it.bankName }) { bank ->
                        BankCard(
                            bankInfo = bank,
                            isSelected = pickedBank?.bankName == bank.bankName,
                            isTopBank = false,
                            onClick = { pickedBank = bank }
                        )
                    }
                }

                // --- No Results ---
                if (filteredTopBanks.isEmpty() && otherBanks.isEmpty() && searchQuery.isNotBlank()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = DarkCard),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                "No banks found for \"$searchQuery\"",
                                color = Color.Gray,
                                fontSize = 14.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp)
                            )
                        }
                    }
                }

                // --- Initial Balance Input ---
                item {
                    AnimatedVisibility(
                        visible = pickedBank != null,
                        enter = fadeIn() + slideInVertically()
                    ) {
                        Column {
                            Spacer(modifier = Modifier.height(12.dp))
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = FinFreeGreen.copy(alpha = 0.06f)
                                ),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        "Selected: ${pickedBank?.bankName ?: ""}",
                                        color = FinFreeGreen,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        "Sender IDs: ${pickedBank?.senderIds?.take(3)?.joinToString(", ") ?: ""}",
                                        color = Color.Gray,
                                        fontSize = 12.sp
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        "Enter Current Balance",
                                        color = Color.White,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    OutlinedTextField(
                                        value = balanceInput,
                                        onValueChange = {
                                            balanceInput = it.filter { c -> c.isDigit() || c == '.' }
                                        },
                                        label = { Text("Balance (₹)") },
                                        placeholder = { Text("e.g., 25000") },
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Decimal
                                        ),
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = FinFreeGreen,
                                            unfocusedBorderColor = Color.Gray.copy(alpha = 0.4f),
                                            focusedLabelColor = FinFreeGreen,
                                            cursorColor = FinFreeGreen,
                                            focusedTextColor = Color.White,
                                            unfocusedTextColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Button(
                                onClick = {
                                    val bank = pickedBank ?: return@Button
                                    val balance = balanceInput.toDoubleOrNull() ?: 0.0
                                    viewModel.setupBank(bank.bankName, balance)
                                },
                                enabled = pickedBank != null && balanceInput.isNotBlank(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = FinFreeGreen,
                                    disabledContainerColor = Color.Gray.copy(alpha = 0.3f)
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    "Start Tracking",
                                    color = Color.Black,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(24.dp))
                        }
                    }
                }
            } else {
                // ========== SETUP COMPLETE: Dashboard ==========

                // --- Balance Summary ---
                item {
                    BalanceSummaryCard(
                        bankName = selectedBank ?: "",
                        balance = bankBalance?.balance ?: 0.0,
                        onReset = { viewModel.resetBankSelection() }
                    )
                }

                // --- Income / Expense Summary Cards ---
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Total Income
                        Card(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(
                                containerColor = IncomeGreen.copy(alpha = 0.08f)
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("↑", color = IncomeGreen, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                Text("Total Income", color = Color.Gray, fontSize = 12.sp)
                                Text(
                                    formatter.format(bankBalance?.totalIncome ?: 0.0),
                                    color = IncomeGreen,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }
                        }

                        // Total Expense
                        Card(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(
                                containerColor = ExpenseRed.copy(alpha = 0.08f)
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("↓", color = ExpenseRed, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                Text("Total Expense", color = Color.Gray, fontSize = 12.sp)
                                Text(
                                    formatter.format(bankBalance?.totalExpense ?: 0.0),
                                    color = ExpenseRed,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }
                        }
                    }
                }

                // --- Transactions Header ---
                item {
                    Text(
                        "Recent Transactions",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                if (transactions.isEmpty()) {
                    item {
                        FinFreeEmptyState(
                            lottieAsset = "empty_notifications.json",
                            fallbackEmoji = "📨",
                            title = "No Transactions Yet",
                            subtitle = "SMS notifications from ${selectedBank ?: "your bank"} will appear here automatically",
                            lottieSize = 140.dp
                        )
                    }
                } else {
                    items(transactions, key = { it.id }) { txn ->
                        TransactionCard(txn)
                    }
                }

                item { Spacer(modifier = Modifier.height(80.dp)) }
            }
        }
    }
}

// ================== SUB-COMPONENTS ==================

@Composable
private fun NotificationPermissionCard(
    isEnabled: Boolean,
    onEnableClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isEnabled) FinFreeGreen.copy(alpha = 0.1f)
            else Color(0xFF442222)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                if (isEnabled) Icons.Default.NotificationsActive else Icons.Default.Warning,
                contentDescription = null,
                tint = if (isEnabled) FinFreeGreen else Color(0xFFFF6B6B),
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    if (isEnabled) "Notification Access Enabled ✅"
                    else "Notification Access Required",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                Text(
                    if (isEnabled) "FinFree is listening for bank SMS notifications"
                    else "Tap to enable — required for auto expense tracking",
                    color = Color.Gray,
                    fontSize = 12.sp
                )
            }
            if (!isEnabled) {
                Button(
                    onClick = onEnableClick,
                    colors = ButtonDefaults.buttonColors(containerColor = FinFreeGreen),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Enable", color = Color.Black, fontSize = 12.sp)
                }
            }
        }
    }
}

/**
 * Bank card showing bank name, colored icon, and first 2 sender IDs as subtitle.
 */
@Composable
private fun BankCard(
    bankInfo: BankInfo,
    isSelected: Boolean,
    isTopBank: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .then(
                if (isSelected) Modifier.border(2.dp, FinFreeGreen, RoundedCornerShape(12.dp))
                else Modifier
            ),
        colors = CardDefaults.cardColors(
            containerColor = when {
                isSelected -> FinFreeGreen.copy(alpha = 0.08f)
                isTopBank -> DarkCard
                else -> DarkCard.copy(alpha = 0.6f)
            }
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Bank icon with color based on display name hash
            val iconColor = remember(bankInfo.displayName) {
                val hue = (bankInfo.displayName.hashCode() and 0xFF) * 360f / 256f
                Color.hsl(hue, 0.5f, 0.6f)
            }
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSelected) FinFreeGreen.copy(alpha = 0.2f)
                        else iconColor.copy(alpha = 0.15f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.AccountBalance,
                    contentDescription = null,
                    tint = if (isSelected) FinFreeGreen else iconColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    bankInfo.bankName,
                    color = Color.White,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                // Show first 2 sender IDs as preview
                Text(
                    bankInfo.senderIds.take(2).joinToString(", "),
                    color = Color.Gray.copy(alpha = 0.7f),
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (isTopBank && !isSelected) {
                Icon(
                    Icons.Default.Star,
                    contentDescription = "Popular",
                    tint = Color(0xFFFFD700).copy(alpha = 0.4f),
                    modifier = Modifier.size(16.dp)
                )
            }
            if (isSelected) {
                Icon(
                    Icons.Default.Check,
                    contentDescription = "Selected",
                    tint = FinFreeGreen,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun BalanceSummaryCard(bankName: String, balance: Double, onReset: () -> Unit) {
    val formatter = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    Icons.Default.AccountBalance,
                    contentDescription = null,
                    tint = FinFreeGreen,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    bankName,
                    color = FinFreeGreen,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("Current Balance", color = Color.Gray, fontSize = 13.sp)
            Text(
                formatter.format(balance),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Change Bank",
                color = FinFreeGreen,
                fontSize = 13.sp,
                modifier = Modifier.clickable { onReset() }
            )
        }
    }
}

@Composable
private fun TransactionCard(txn: com.finfree.app.data.local.entity.BankTransactionEntity) {
    val isExpense = txn.type == "EXPENSE"
    val formatter = NumberFormat.getCurrencyInstance(Locale("en", "IN"))

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        if (isExpense) ExpenseRed.copy(alpha = 0.15f)
                        else IncomeGreen.copy(alpha = 0.15f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (isExpense) "↓" else "↑",
                    color = if (isExpense) ExpenseRed else IncomeGreen,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        if (isExpense) "Expense" else "Income",
                        color = Color.White,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    // Type badge chip
                    Box(
                        modifier = Modifier
                            .background(
                                color = if (isExpense) ExpenseRed.copy(alpha = 0.15f)
                                else IncomeGreen.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            if (isExpense) "DEBIT" else "CREDIT",
                            color = if (isExpense) ExpenseRed else IncomeGreen,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Text("${txn.date} • ${txn.time}", color = Color.Gray, fontSize = 12.sp)
                // Truncated raw message
                Text(
                    txn.rawMessage,
                    color = Color.Gray.copy(alpha = 0.6f),
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                "${if (isExpense) "-" else "+"}${formatter.format(txn.amount)}",
                color = if (isExpense) ExpenseRed else IncomeGreen,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }
    }
}
