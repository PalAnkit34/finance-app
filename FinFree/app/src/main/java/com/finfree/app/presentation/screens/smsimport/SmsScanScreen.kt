package com.finfree.app.presentation.screens.smsimport

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.finfree.app.data.sms.DetectedBank
import com.finfree.app.presentation.theme.*

/**
 * SmsScanScreen — Material 3 screen displaying the results of SMS inbox scanning.
 *
 * Shows two sections:
 * 1. "Linked Banks" — banks already added to accounts, with "Sync" button
 * 2. "Detected But Not Added" — new banks found in SMS, with "Add Bank" button
 *
 * Features:
 * - Scan progress animation
 * - Rescan button
 * - Transaction sync for linked banks
 * - One-click navigation to AddAccount with pre-filled data
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmsScanScreen(
    onBack: () -> Unit,
    onAddBank: (bankName: String, senderIds: String, accountType: String) -> Unit,
    viewModel: SmsScanViewModel = hiltViewModel()
) {
    val isScanning by viewModel.isScanning.collectAsState()
    val linkedBanks by viewModel.linkedBanks.collectAsState()
    val unlinkedBanks by viewModel.unlinkedBanks.collectAsState()
    val syncingBankId by viewModel.syncingBankId.collectAsState()
    val syncResult by viewModel.syncResult.collectAsState()
    val scanComplete by viewModel.scanComplete.collectAsState()

    // Snackbar for sync results
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(syncResult) {
        syncResult?.let {
            snackbarHostState.showSnackbar(it.message)
            viewModel.clearSyncResult()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("SMS Auto-Detection", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        Text("Scan & sync your bank accounts", color = TextSecondary, fontSize = 12.sp)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
                    }
                },
                actions = {
                    // Rescan button
                    val infiniteTransition = rememberInfiniteTransition(label = "spin")
                    val rotation by infiniteTransition.animateFloat(
                        initialValue = 0f,
                        targetValue = 360f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(1000, easing = LinearEasing),
                            repeatMode = RepeatMode.Restart
                        ),
                        label = "rotation"
                    )

                    IconButton(onClick = { viewModel.startScan() }, enabled = !isScanning) {
                        Icon(
                            Icons.Default.Refresh,
                            "Rescan",
                            tint = if (isScanning) EmeraldPrimary else Color.White,
                            modifier = if (isScanning) Modifier.rotate(rotation) else Modifier
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground)
            )
        },
        containerColor = DarkBackground,
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(
                    containerColor = DarkSurface,
                    contentColor = Color.White,
                    actionColor = EmeraldPrimary,
                    snackbarData = data
                )
            }
        }
    ) { padding ->
        if (isScanning) {
            // Scanning animation
            ScanningAnimation(modifier = Modifier.padding(padding))
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                // --- Scan Summary Card ---
                item {
                    ScanSummaryCard(
                        totalBanks = linkedBanks.size + unlinkedBanks.size,
                        linkedCount = linkedBanks.size,
                        unlinkedCount = unlinkedBanks.size
                    )
                }

                // --- LINKED BANKS SECTION ---
                if (linkedBanks.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        SectionHeader(
                            title = "Linked Banks",
                            subtitle = "${linkedBanks.size} accounts connected",
                            icon = Icons.Default.CheckCircle,
                            iconTint = StatusSuccess
                        )
                    }

                    items(linkedBanks, key = { it.bankName }) { bank ->
                        LinkedBankCard(
                            bank = bank,
                            isSyncing = syncingBankId == bank.bankName,
                            onSync = { viewModel.syncTransactions(bank) }
                        )
                    }
                }

                // --- UNLINKED BANKS SECTION ---
                if (unlinkedBanks.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        SectionHeader(
                            title = "Detected But Not Added",
                            subtitle = "${unlinkedBanks.size} banks found in SMS",
                            icon = Icons.Default.AddCircle,
                            iconTint = StatusWarning
                        )
                    }

                    items(unlinkedBanks, key = { it.bankName }) { bank ->
                        UnlinkedBankCard(
                            bank = bank,
                            onAddBank = {
                                onAddBank(
                                    bank.bankName,
                                    bank.senderIds.joinToString(","),
                                    "Bank"
                                )
                            }
                        )
                    }
                }

                // --- EMPTY STATE ---
                if (scanComplete && linkedBanks.isEmpty() && unlinkedBanks.isEmpty()) {
                    item {
                        EmptyState()
                    }
                }

                item { Spacer(modifier = Modifier.height(32.dp)) }
            }
        }
    }
}

// ======================== COMPONENTS ========================

@Composable
private fun ScanningAnimation(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "scan")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(
                modifier = Modifier.size((80 * pulseScale).dp),
                shape = CircleShape,
                color = EmeraldPrimary.copy(alpha = 0.15f),
                border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.4f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Default.Email,
                        contentDescription = null,
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text("Scanning SMS Inbox...", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Detecting bank transactions", color = TextSecondary, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(24.dp))
            LinearProgressIndicator(
                modifier = Modifier
                    .width(200.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = EmeraldPrimary,
                trackColor = DarkSurfaceVariant
            )
        }
    }
}

@Composable
private fun ScanSummaryCard(totalBanks: Int, linkedCount: Int, unlinkedCount: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            EmeraldPrimary.copy(alpha = 0.2f),
                            StatusInfo.copy(alpha = 0.1f)
                        )
                    ),
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatItem("Total Found", "$totalBanks", EmeraldPrimary)
                StatItem("Linked", "$linkedCount", StatusSuccess)
                StatItem("New", "$unlinkedCount", StatusWarning)
            }
        }
    }
}

@Composable
private fun StatItem(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = color, fontWeight = FontWeight.Bold, fontSize = 28.sp)
        Text(label, color = TextSecondary, fontSize = 12.sp)
    }
}

@Composable
private fun SectionHeader(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 8.dp)
    ) {
        Icon(icon, null, tint = iconTint, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(subtitle, color = TextSecondary, fontSize = 12.sp)
        }
    }
}

@Composable
private fun LinkedBankCard(bank: DetectedBank, isSyncing: Boolean, onSync: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Bank icon
            Surface(
                modifier = Modifier.size(48.dp),
                shape = CircleShape,
                color = StatusSuccess.copy(alpha = 0.15f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(bank.icon, fontSize = 22.sp)
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            // Bank info
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(bank.bankName, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = StatusSuccess.copy(alpha = 0.2f)
                    ) {
                        Text(
                            "LINKED",
                            color = StatusSuccess,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "${bank.transactionCount} transactions found",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
                Text(
                    bank.senderIds.joinToString(", "),
                    color = TextSecondary.copy(alpha = 0.6f),
                    fontSize = 10.sp
                )
            }

            // Sync button
            FilledTonalButton(
                onClick = onSync,
                enabled = !isSyncing,
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = EmeraldPrimary.copy(alpha = 0.15f),
                    contentColor = EmeraldPrimary
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                if (isSyncing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = EmeraldPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(Icons.Default.Sync, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Sync", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun UnlinkedBankCard(bank: DetectedBank, onAddBank: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Bank icon
            Surface(
                modifier = Modifier.size(48.dp),
                shape = CircleShape,
                color = StatusWarning.copy(alpha = 0.15f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(bank.icon, fontSize = 22.sp)
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            // Bank info
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(bank.bankName, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = StatusWarning.copy(alpha = 0.2f)
                    ) {
                        Text(
                            "NEW",
                            color = StatusWarning,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "${bank.transactionCount} transactions detected",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
                Text(
                    bank.senderIds.joinToString(", "),
                    color = TextSecondary.copy(alpha = 0.6f),
                    fontSize = 10.sp
                )
            }

            // Add Bank button
            Button(
                onClick = onAddBank,
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldPrimary,
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun EmptyState() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 60.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                Icons.Default.SearchOff,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(64.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text("No Bank SMS Found", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Make sure SMS permissions are granted\nand your inbox has bank messages",
                color = TextSecondary,
                fontSize = 13.sp,
                lineHeight = 18.sp
            )
        }
    }
}
