package com.finfree.app.presentation.screens.accounts

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.finfree.app.presentation.theme.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddAccountScreen(
    onNavigateBack: () -> Unit,
    viewModel: AddAccountViewModel = hiltViewModel()
) {
    val accountName by viewModel.accountName.collectAsState()
    val accountType by viewModel.accountType.collectAsState()
    val customType by viewModel.customType.collectAsState()
    val balance by viewModel.balance.collectAsState()
    val selectedIcon by viewModel.selectedIcon.collectAsState()
    val selectedColor by viewModel.selectedColor.collectAsState()
    val autoTracking by viewModel.autoTracking.collectAsState()
    val senderIds by viewModel.senderIds.collectAsState()
    val currentSenderInput by viewModel.currentSenderInput.collectAsState()

    // Dynamic fields
    val bankSubType by viewModel.bankSubType.collectAsState()
    val linkedBankName by viewModel.linkedBankName.collectAsState()
    val upiId by viewModel.upiId.collectAsState()
    val walletProvider by viewModel.walletProvider.collectAsState()
    val linkedPhoneNumber by viewModel.linkedPhoneNumber.collectAsState()
    val totalCreditLimit by viewModel.totalCreditLimit.collectAsState()
    val expiryDate by viewModel.expiryDate.collectAsState()
    val billingCycleDate by viewModel.billingCycleDate.collectAsState()
    val last4Digits by viewModel.last4Digits.collectAsState()
    val assetCategory by viewModel.assetCategory.collectAsState()
    val lastReconciled by viewModel.lastReconciled.collectAsState()

    val scrollState = rememberScrollState()

    val accountTypes = listOf("Bank", "Cash", "UPI", "Wallet", "Credit Card", "Other")

    val accentColor = EmeraldPrimary

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add Account", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DarkBackground
                )
            )
        },
        containerColor = DarkBackground,
        bottomBar = {
            Surface(
                color = DarkSurface,
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OutlinedButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Cancel", fontWeight = FontWeight.SemiBold)
                    }
                    Button(
                        onClick = { viewModel.saveAccount(onSuccess = onNavigateBack) },
                        modifier = Modifier.weight(1f),
                        enabled = accountName.isNotBlank() && balance.isNotBlank() && (accountType != "Other" || customType.isNotBlank()),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Save Account", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(scrollState)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {

            // ===== PREVIEW CARD =====
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = accentColor.copy(alpha = 0.15f))
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.size(48.dp),
                        shape = CircleShape,
                        color = accentColor.copy(alpha = 0.2f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                accountName.take(1).uppercase().ifBlank { "A" },
                                fontSize = 22.sp,
                                color = accentColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = accountName.ifBlank { "Account Name" },
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Text(
                            text = if (accountType == "Other") customType.ifBlank { "Type" } else accountType,
                            color = accentColor,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Text(
                        text = if (balance.isNotBlank()) "₹$balance" else "₹0.00",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                }
            }

            // ===== ACCOUNT TYPE =====
            Column {
                Text("Account Type", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(accountTypes) { type ->
                        val isSelected = accountType == type
                        FilterChip(
                            selected = isSelected,
                            onClick = { viewModel.setAccountType(type) },
                            label = { Text(type) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = DarkSurface,
                                labelColor = TextSecondary,
                                selectedContainerColor = accentColor.copy(alpha = 0.2f),
                                selectedLabelColor = accentColor
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = if (isSelected) accentColor else DarkSurfaceVariant,
                                borderWidth = 1.dp
                            )
                        )
                    }
                }
                
                AnimatedVisibility(visible = accountType == "Other") {
                    OutlinedTextField(
                        value = customType,
                        onValueChange = viewModel::setCustomType,
                        label = { Text("Custom Type") },
                        modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                        singleLine = true,
                        colors = defaultTextFieldColors()
                    )
                }
            }

            // ===== FORM FIELDS =====
            
            val nameLabel = when(accountType) {
                "Cash" -> "Wallet Name (e.g. Pocket Money)"
                "UPI" -> "UPI Name (e.g. Primary GPay)"
                "Wallet" -> if(walletProvider == "Other") "Custom Name" else "$walletProvider Wallet Name"
                "Credit Card" -> "Card Name (e.g. Amazon ICICI)"
                "Other" -> "Asset Name (e.g. Company Stocks)"
                else -> "Bank Name (e.g. HDFC)"
            }

            val balanceLabel = when(accountType) {
                "Credit Card" -> "Current Outstanding"
                "Other" -> "Current Value"
                "UPI" -> "Current Limit / Balance"
                else -> "Current Balance"
            }
            
            // Account Name
            OutlinedTextField(
                value = accountName,
                onValueChange = viewModel::setAccountName,
                label = { Text(nameLabel) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = defaultTextFieldColors()
            )

            // Current Balance
            OutlinedTextField(
                value = balance,
                onValueChange = viewModel::setBalance,
                label = { Text(balanceLabel) },
                prefix = { Text("₹") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = defaultTextFieldColors()
            )

            // ===== DYNAMIC FIELDS =====
            val bankAccountLast4 by viewModel.bankAccountLast4.collectAsState()

            AnimatedVisibility(visible = accountType == "Bank") {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("Account Sub-Type", color = Color.White, fontSize = 14.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Savings", "Current").forEach { type ->
                            FilterChip(
                                selected = bankSubType == type,
                                onClick = { viewModel.setBankSubType(type) },
                                label = { Text(type) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = DarkSurface,
                                    labelColor = TextSecondary,
                                    selectedContainerColor = accentColor.copy(alpha = 0.2f),
                                    selectedLabelColor = accentColor
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true, selected = bankSubType == type,
                                    borderColor = if (bankSubType == type) accentColor else DarkSurfaceVariant
                                )
                            )
                        }
                    }
                    OutlinedTextField(
                        value = linkedBankName,
                        onValueChange = viewModel::setLinkedBankName,
                        label = { Text("Account Name (e.g. HDFC Salary)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = defaultTextFieldColors()
                    )
                    // Bank account last 4 digits — used for SMS auto-detection matching
                    OutlinedTextField(
                        value = bankAccountLast4,
                        onValueChange = viewModel::setBankAccountLast4,
                        label = { Text("Account Last 4 Digits (for SMS matching)") },
                        placeholder = { Text("e.g. 2883", color = TextSecondary) },
                        supportingText = {
                            Text(
                                "Enter last 4 digits of your bank account number so SMS transactions are auto-linked to this account.",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                        colors = defaultTextFieldColors()
                    )
                }
            }

            AnimatedVisibility(visible = accountType == "Cash") {
                OutlinedTextField(
                    value = lastReconciled,
                    onValueChange = viewModel::setLastReconciled,
                    label = { Text("Last Counted Date (e.g. Today)") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = defaultTextFieldColors()
                )
            }

            AnimatedVisibility(visible = accountType == "UPI") {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    OutlinedTextField(
                        value = linkedBankName,
                        onValueChange = viewModel::setLinkedBankName,
                        label = { Text("Linked Bank Name") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = defaultTextFieldColors()
                    )
                    OutlinedTextField(
                        value = upiId,
                        onValueChange = viewModel::setUpiId,
                        label = { Text("UPI ID (e.g. user@okbank)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = defaultTextFieldColors()
                    )
                }
            }
            
            AnimatedVisibility(visible = accountType == "Wallet") {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("Wallet Provider", color = Color.White, fontSize = 14.sp)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf("PhonePe", "GPay", "Paytm", "Amazon Pay", "Other")) { provider ->
                            FilterChip(
                                selected = walletProvider == provider,
                                onClick = { viewModel.setWalletProvider(provider) },
                                label = { Text(provider) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = DarkSurface,
                                    labelColor = TextSecondary,
                                    selectedContainerColor = accentColor.copy(alpha = 0.2f),
                                    selectedLabelColor = accentColor
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true, selected = walletProvider == provider,
                                    borderColor = if (walletProvider == provider) accentColor else DarkSurfaceVariant
                                )
                            )
                        }
                    }
                    OutlinedTextField(
                        value = linkedPhoneNumber,
                        onValueChange = viewModel::setLinkedPhoneNumber,
                        label = { Text("Linked Phone Number") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = defaultTextFieldColors()
                    )
                }
            }

            AnimatedVisibility(visible = accountType == "Credit Card") {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    OutlinedTextField(
                        value = totalCreditLimit,
                        onValueChange = viewModel::setTotalCreditLimit,
                        label = { Text("Total Credit Limit") },
                        prefix = { Text("₹") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = defaultTextFieldColors()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        OutlinedTextField(
                            value = expiryDate,
                            onValueChange = viewModel::setExpiryDate,
                            label = { Text("Expiry (MM/YY)") },
                            modifier = Modifier.weight(1f),
                            colors = defaultTextFieldColors()
                        )
                        OutlinedTextField(
                            value = billingCycleDate,
                            onValueChange = viewModel::setBillingCycleDate,
                            label = { Text("Bill Date (1-31)") },
                            modifier = Modifier.weight(1f),
                            colors = defaultTextFieldColors()
                        )
                    }
                    OutlinedTextField(
                        value = last4Digits,
                        onValueChange = viewModel::setLast4Digits,
                        label = { Text("Last 4 Digits") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = defaultTextFieldColors()
                    )
                }
            }

            AnimatedVisibility(visible = accountType == "Other") {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("Asset Category", color = Color.White, fontSize = 14.sp)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf("Investment", "Loan", "Property")) { category ->
                            FilterChip(
                                selected = assetCategory == category,
                                onClick = { viewModel.setAssetCategory(category) },
                                label = { Text(category) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = DarkSurface,
                                    labelColor = TextSecondary,
                                    selectedContainerColor = accentColor.copy(alpha = 0.2f),
                                    selectedLabelColor = accentColor
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true, selected = assetCategory == category,
                                    borderColor = if (assetCategory == category) accentColor else DarkSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }



            // ===== AUTO TRACKING TOGGLE =====
            Column(modifier = Modifier.fillMaxWidth()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("SMS Auto-Detection", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                            Text("Automatically log expenses for this account from SMS", color = TextSecondary, fontSize = 12.sp)
                        }
                        Switch(
                            checked = autoTracking,
                            onCheckedChange = viewModel::setAutoTracking,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = accentColor,
                                uncheckedThumbColor = TextSecondary,
                                uncheckedTrackColor = DarkBackground
                            )
                        )
                    }
                }
                
                // ===== SENDER IDS CONFIG (VISIBLE IF AUTO TRACKING ON) =====
                AnimatedVisibility(visible = autoTracking) {
                    Column(modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
                        Text("Linked Sender IDs", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Text(
                            "Add SMS senders like VK-HDFCBK or AD-SBIBNK. All matching transactions will link to this account.", 
                            color = TextSecondary, 
                            fontSize = 12.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                        
                        // Active Sender IDs Chips
                        if (senderIds.isNotEmpty()) {
                            FlowRow(
                                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                senderIds.forEach { senderId ->
                                    InputChip(
                                        selected = true,
                                        onClick = { viewModel.removeSenderId(senderId) },
                                        label = { Text(senderId, color = accentColor, fontWeight = FontWeight.Medium) },
                                        trailingIcon = {
                                            Icon(
                                                Icons.Default.Close,
                                                contentDescription = "Remove",
                                                modifier = Modifier.size(16.dp),
                                                tint = accentColor
                                            )
                                        },
                                        colors = InputChipDefaults.inputChipColors(
                                            selectedContainerColor = accentColor.copy(alpha = 0.15f)
                                        ),
                                        border = InputChipDefaults.inputChipBorder(
                                            selected = true,
                                            enabled = true,
                                            selectedBorderColor = accentColor
                                        )
                                    )
                                }
                            }
                        }

                        // Add new ID field
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = currentSenderInput,
                                onValueChange = viewModel::setCurrentSenderInput,
                                placeholder = { Text("e.g. SBIBNK") },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                colors = defaultTextFieldColors()
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                modifier = Modifier.size(48.dp),
                                shape = RoundedCornerShape(12.dp),
                                color = if (currentSenderInput.isNotBlank()) accentColor else DarkSurface,
                                onClick = viewModel::addSenderId,
                                enabled = currentSenderInput.isNotBlank()
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Default.Add, 
                                        contentDescription = "Add", 
                                        tint = if (currentSenderInput.isNotBlank()) Color.White else TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(30.dp)) // padding for bottom bar
        }
    }
}



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun defaultTextFieldColors() = TextFieldDefaults.colors(
    focusedContainerColor = DarkSurface,
    unfocusedContainerColor = DarkSurface,
    focusedIndicatorColor = EmeraldPrimary,
    unfocusedIndicatorColor = DarkSurfaceVariant,
    focusedLabelColor = EmeraldPrimary,
    unfocusedLabelColor = TextSecondary,
    cursorColor = EmeraldPrimary,
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White
)
