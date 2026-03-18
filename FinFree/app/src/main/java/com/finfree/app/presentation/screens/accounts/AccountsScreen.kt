package com.finfree.app.presentation.screens.accounts

import androidx.compose.animation.core.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.SvgDecoder
import coil.request.ImageRequest
import com.airbnb.lottie.compose.*
import com.finfree.app.data.local.entity.FamilyMemberEntity
import com.finfree.app.presentation.theme.*
import kotlin.math.absoluteValue

// ===== DATA MODELS =====

data class BankCard(
    val id: String,
    val bankName: String,
    val logoPath: String? = null,          // "logos/sbin/symbol.png" or SVG path
    val networkIconPath: String? = null,   // "logos/visa-icon.svg" for Credit Cards
    val accountNumber: String,
    val balance: Double,
    val type: String,
    val gradientColors: List<Color>,
    val transactions: List<CardTransaction> = emptyList(),
    val autoTracking: Boolean = false,
    val senderIds: String = ""
)

data class CardTransaction(
    val title: String,
    val amount: Double,
    val type: String, // "credit" or "debit"
    val time: String
)

data class TransactionNotification(
    val id: String,
    val title: String,
    val amount: Double,
    val type: String,
    val time: String,
    val bank: String
)

// ===== MAIN SCREEN =====

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AccountsScreen(
    onNavigateToRoute: (String) -> Unit = {},
    viewModel: AccountsViewModel = hiltViewModel()
) {
    val scrollState = rememberScrollState()
    var showBanksSheet by remember { mutableStateOf(false) }
    var showNotificationsSheet by remember { mutableStateOf(false) }
    var balanceVisible by remember { mutableStateOf(true) }

    // Individual data
    val bankCards by viewModel.bankCards.collectAsState()
    val totalBalance by viewModel.totalBalance.collectAsState()
    val todayIncome by viewModel.todayIncome.collectAsState()
    val todaySpent by viewModel.todaySpent.collectAsState()
    val thisMonthTxnCount by viewModel.thisMonthTxnCount.collectAsState()
    val hasAccounts = bankCards.isNotEmpty()

    // Global mode (family / individual) — driven by the Home Screen toggle
    val userType by viewModel.userType.collectAsState()
    val familyMembers by viewModel.familyMembers.collectAsState()
    val isFamilyMode = userType == "family"

    // Transaction notifications
    val notifications = remember { listOf<TransactionNotification>() }

    // ===== LINKED BANKS BOTTOM SHEET =====
    if (showBanksSheet) {
        ModalBottomSheet(
            onDismissRequest = { showBanksSheet = false },
            containerColor = DarkSurface,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                Text("Your Linked Banks", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text("All accounts you've added", color = TextSecondary, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(16.dp))

                if (bankCards.isEmpty()) {
                    EmptyState(icon = Icons.Default.AccountBalance, title = "No banks linked yet", subtitle = "Add your first bank account")
                } else {
                    bankCards.forEach { card ->
                        BankListItem(card)
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = { onNavigateToRoute("accounts/add") },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = ButtonDefaults.outlinedButtonBorder.copy(
                        brush = Brush.horizontalGradient(listOf(EmeraldPrimary, Color(0xFF00C853)))
                    )
                ) {
                    Icon(Icons.Default.Add, "Add", tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Add Bank Account", color = EmeraldPrimary, fontWeight = FontWeight.SemiBold)
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // ===== NOTIFICATIONS BOTTOM SHEET =====
    if (showNotificationsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showNotificationsSheet = false },
            containerColor = DarkSurface,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                Text("Transaction Notifications", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Recent bank transactions detected", color = TextSecondary, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(16.dp))

                if (notifications.isEmpty()) {
                    EmptyState(icon = Icons.Default.Notifications, title = "No new notifications", subtitle = "Transactions will appear here when detected from SMS")
                } else {
                    notifications.forEach { notif ->
                        TransactionNotifItem(notif)
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // ===== MAIN CONTENT =====
    Box(
        modifier = Modifier.fillMaxSize().background(DarkBackground)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(scrollState)
        ) {
            // ===== TOP BAR =====
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 12.dp, top = 16.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(40.dp),
                    shape = CircleShape,
                    color = EmeraldPrimary.copy(alpha = 0.15f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Person, "Account", tint = EmeraldPrimary, modifier = Modifier.size(22.dp))
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        if (isFamilyMode) "Family Accounts" else "My Accounts",
                        color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp
                    )
                    if (isFamilyMode) {
                        Text("${familyMembers.size} member${if (familyMembers.size != 1) "s" else ""}", color = TextSecondary, fontSize = 12.sp)
                    }
                }

                // Bank icon
                IconButton(onClick = { showBanksSheet = true }) {
                    Icon(Icons.Default.AccountBalance, "Banks", tint = Color(0xFF42A5F5), modifier = Modifier.size(24.dp))
                }
                // Bell icon
                IconButton(onClick = { showNotificationsSheet = true }) {
                    BadgedBox(
                        badge = {
                            if (notifications.isNotEmpty()) {
                                Badge(containerColor = Color(0xFFEF5350)) {
                                    Text("${notifications.size}", fontSize = 10.sp)
                                }
                            }
                        }
                    ) {
                        Icon(Icons.Default.Notifications, "Notifications", tint = TextSecondary, modifier = Modifier.size(24.dp))
                    }
                }
                // + button
                Surface(
                    modifier = Modifier.size(40.dp),
                    shape = CircleShape,
                    color = Color(0xFF2979FF),
                    onClick = { onNavigateToRoute("accounts/add") }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Add, "Add", tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ===== SWITCH: FAMILY or INDIVIDUAL content =====
            if (isFamilyMode) {
                FamilyAccountsContent(
                    members = familyMembers,
                    onAddMember = { onNavigateToRoute("family/member/step1") }
                )
            } else {
                run {
            // ===== INDIVIDUAL TAB: CARD CAROUSEL OR LOTTIE EMPTY STATE =====
            if (bankCards.isEmpty()) {
                // ===== LOTTIE EMPTY STATE =====
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val composition by rememberLottieComposition(LottieCompositionSpec.Asset("card_empty.json"))
                    val progress by animateLottieCompositionAsState(
                        composition,
                        iterations = LottieConstants.IterateForever
                    )
                    LottieAnimation(
                        composition = composition,
                        progress = { progress },
                        modifier = Modifier.size(200.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "No Accounts Yet",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Add your first bank account to start\ntracking your finances",
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp
                    )
                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = { onNavigateToRoute("accounts/add") },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(listOf(EmeraldPrimary, Color(0xFF00C853))),
                                    RoundedCornerShape(16.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Add, "Add", tint = Color.White, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Add Bank Account", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }
                        }
                    }
                }
            } else {
                // ===== HORIZONTAL PAGER CAROUSEL =====
                val pagerState = rememberPagerState(pageCount = { bankCards.size })

                HorizontalPager(
                    state = pagerState,
                    contentPadding = PaddingValues(horizontal = 32.dp),
                    pageSpacing = 12.dp,
                    modifier = Modifier.fillMaxWidth().height(220.dp)
                ) { page ->
                    val card = bankCards[page]
                    var isFlipped by remember { mutableStateOf(false) }

                    // Scale + alpha for side cards
                    val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).absoluteValue
                    val scale = lerp(1f, 0.85f, pageOffset.coerceIn(0f, 1f))
                    val alpha = lerp(1f, 0.5f, pageOffset.coerceIn(0f, 1f))

                    // Flip animation
                    val rotation by animateFloatAsState(
                        targetValue = if (isFlipped) 180f else 0f,
                        animationSpec = tween(600, easing = EaseInOutCubic),
                        label = "flip"
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                                this.alpha = alpha
                                rotationY = rotation
                                cameraDistance = 12f * density
                            }
                            .clickable { isFlipped = !isFlipped }
                    ) {
                        if (rotation <= 90f) {
                            // ===== FRONT SIDE: Card =====
                            CardFront(card, balanceVisible)
                        } else {
                            // ===== BACK SIDE: Transactions (mirrored) =====
                            Box(modifier = Modifier.graphicsLayer { rotationY = 180f }) {
                                CardBack(card, viewModel, onNavigateToRoute)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Page indicator dots
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    repeat(bankCards.size) { index ->
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 3.dp)
                                .size(if (index == pagerState.currentPage) 8.dp else 6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (index == pagerState.currentPage) Color(0xFF2979FF)
                                    else Color(0xFF2979FF).copy(alpha = 0.3f)
                                )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // ===== BALANCE & STATS (only if accounts exist) =====
            if (hasAccounts) {
                // ===== EYE TOGGLE =====
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Total Balance", color = TextSecondary, fontSize = 14.sp)
                    IconButton(
                        onClick = { balanceVisible = !balanceVisible },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            if (balanceVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            "Toggle Balance",
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Text(
                    text = if (balanceVisible) "₹${String.format("%,.2f", totalBalance)}" else "₹ ****",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 32.sp,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Income / Spent row
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    Column {
                        Text("Income today", color = TextSecondary, fontSize = 12.sp)
                        Text(
                            if (balanceVisible) "+₹${String.format("%,.0f", todayIncome)}" else "+₹ ****",
                            color = Color(0xFF4CAF50),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp
                        )
                    }
                    Column {
                        Text("Spent today", color = TextSecondary, fontSize = 12.sp)
                        Text(
                            if (balanceVisible) "-₹${String.format("%,.0f", todaySpent)}" else "-₹ ****",
                            color = Color(0xFFEF5350),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ===== TODAY / THIS MONTH STATS (only if accounts exist) =====
            if (hasAccounts) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    StatSummaryCard("Today", if (balanceVisible) "₹${String.format("%,.0f", todaySpent)}" else "****", "spent", Color(0xFFEF5350), Modifier.weight(1f))
                    StatSummaryCard("This Month", thisMonthTxnCount.toString(), "transactions", Color(0xFF42A5F5), Modifier.weight(1f))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ===== RECENT TRANSACTIONS (GLOBAL) =====
            val recentTransactions by viewModel.recentTransactions.collectAsState()

            if (recentTransactions.isNotEmpty()) {
                Text(
                    "Recent Transactions",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))

                Column(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    recentTransactions.forEach { notif ->
                        TransactionNotifItem(notif)
                    }
                }
            } else {
                EmptyState(icon = Icons.Default.Receipt, title = "No transactions yet", subtitle = "Add a transaction or wait for SMS")
            }

            Spacer(modifier = Modifier.height(100.dp))

            } // end run block (individual)
            } // end if/else (family vs individual)

        } // Column
    } // Box
}

// ===== HELPER: lerp =====
private fun lerp(start: Float, end: Float, fraction: Float): Float {
    return start + (end - start) * fraction
}

// ============================================================
// ===== CARD FRONT =====
// ============================================================

@Composable
private fun CardFront(card: BankCard, balanceVisible: Boolean) {
    val context = LocalContext.current
    // SVG-capable image loader
    val imageLoader = remember {
        ImageLoader.Builder(context)
            .components { add(SvgDecoder.Factory()) }
            .build()
    }

    Card(
        modifier = Modifier.fillMaxSize(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(card.gradientColors),
                    RoundedCornerShape(20.dp)
                )
                .padding(20.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Bank header: Logo + Name | Contactless icon
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Bank logo from assets
                        if (card.logoPath != null) {
                            AsyncImage(
                                model = ImageRequest.Builder(context)
                                    .data("file:///android_asset/${card.logoPath}")
                                    .crossfade(true)
                                    .build(),
                                imageLoader = imageLoader,
                                contentDescription = card.bankName,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Fit
                            )
                        } else {
                            // Fallback: first letter in circle
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    card.bankName.take(1).uppercase(),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(card.bankName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(card.type, color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp)
                        }
                    }
                    // Contactless icon ≋
                    Text("≋", color = Color.White.copy(alpha = 0.5f), fontSize = 24.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.weight(1f))

                // Balance
                Text("Balance", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                Text(
                    if (balanceVisible) "₹${String.format("%,.2f", card.balance)}" else "₹ ****",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Account number + Card network icon
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(card.accountNumber, color = Color.White.copy(alpha = 0.6f), fontSize = 14.sp)
                    // Card network icon (Visa/Mastercard/RuPay)
                    if (card.networkIconPath != null) {
                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data("file:///android_asset/${card.networkIconPath}")
                                .crossfade(true)
                                .build(),
                            imageLoader = imageLoader,
                            contentDescription = "Card Network",
                            modifier = Modifier.height(24.dp).width(40.dp),
                            contentScale = ContentScale.Fit
                        )
                    }
                }
            }
        }
    }
}

// ============================================================
// ===== CARD BACK (Transactions) =====
// ============================================================

@Composable
private fun CardBack(card: BankCard, viewModel: AccountsViewModel, onNavigateToRoute: (String) -> Unit) {

    Card(
        modifier = Modifier.fillMaxSize(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp)
        ) {
            // Header with Details button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "Recent Transactions",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Text(card.bankName, color = TextSecondary, fontSize = 12.sp)
                }
                // Details button
                TextButton(
                    onClick = { onNavigateToRoute("account/analysis/${card.id}") },
                    colors = ButtonDefaults.textButtonColors(contentColor = EmeraldPrimary)
                ) {
                    Text("Details", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.Default.Info, "Details", modifier = Modifier.size(16.dp))
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (card.transactions.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("📭", fontSize = 28.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("No transactions yet", color = TextSecondary, fontSize = 13.sp)
                    }
                }
            } else {
                card.transactions.take(4).forEach { txn ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .background(
                                    if (txn.type == "credit") Color(0xFF4CAF50).copy(alpha = 0.15f)
                                    else Color(0xFFEF5350).copy(alpha = 0.15f),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                if (txn.type == "credit") Icons.Default.ArrowDownward else Icons.Default.ArrowUpward,
                                txn.type,
                                tint = if (txn.type == "credit") Color(0xFF4CAF50) else Color(0xFFEF5350),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(txn.title, color = Color.White, fontSize = 13.sp)
                            Text(txn.time, color = TextSecondary, fontSize = 10.sp)
                        }
                        Text(
                            "${if (txn.type == "credit") "+" else "-"}₹${String.format("%.0f", txn.amount)}",
                            color = if (txn.type == "credit") Color(0xFF4CAF50) else Color(0xFFEF5350),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}

// ============================================================
// ===== SUB COMPONENTS =====
// ============================================================



@Composable
private fun BankListItem(card: BankCard) {
    val context = LocalContext.current
    val imageLoader = remember {
        ImageLoader.Builder(context)
            .components { add(SvgDecoder.Factory()) }
            .build()
    }

    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), color = Color.White.copy(alpha = 0.05f)) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            if (card.logoPath != null) {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data("file:///android_asset/${card.logoPath}")
                        .crossfade(true)
                        .build(),
                    imageLoader = imageLoader,
                    contentDescription = card.bankName,
                    modifier = Modifier.size(32.dp).clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Fit
                )
            } else {
                Box(
                    modifier = Modifier.size(32.dp).background(EmeraldPrimary.copy(alpha = 0.2f), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(card.bankName.take(1).uppercase(), color = EmeraldPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(card.bankName, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                Text("${card.type} • ${card.accountNumber}", color = TextSecondary, fontSize = 12.sp)
            }
            Text("₹${String.format("%.0f", card.balance)}", color = EmeraldPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
    }
}

@Composable
private fun TransactionNotifItem(notif: TransactionNotification) {
    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), color = Color.White.copy(alpha = 0.05f)) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(
                modifier = Modifier.size(40.dp), shape = CircleShape,
                color = if (notif.type == "credit") Color(0xFF4CAF50).copy(alpha = 0.15f) else Color(0xFFEF5350).copy(alpha = 0.15f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        if (notif.type == "credit") Icons.Default.ArrowDownward else Icons.Default.ArrowUpward,
                        notif.type,
                        tint = if (notif.type == "credit") Color(0xFF4CAF50) else Color(0xFFEF5350),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(notif.title, color = Color.White, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                Text("${notif.bank} • ${notif.time}", color = TextSecondary, fontSize = 11.sp)
            }
            Text(
                "${if (notif.type == "credit") "+" else "-"}₹${String.format("%.0f", notif.amount)}",
                color = if (notif.type == "credit") Color(0xFF4CAF50) else Color(0xFFEF5350),
                fontWeight = FontWeight.Bold, fontSize = 14.sp
            )
        }
    }
}

@Composable
private fun StatSummaryCard(label: String, value: String, sublabel: String, color: Color, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, shape = RoundedCornerShape(16.dp), color = DarkSurface) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(label, color = TextSecondary, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 28.sp)
            Text(sublabel, color = TextSecondary, fontSize = 12.sp)
        }
    }
}

@Composable
private fun EmptyState(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier.size(64.dp), shape = CircleShape,
            color = EmeraldPrimary.copy(alpha = 0.1f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, title, tint = EmeraldPrimary, modifier = Modifier.size(30.dp))
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(title, color = Color.White, fontWeight = FontWeight.Medium, fontSize = 16.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(subtitle, color = TextSecondary, fontSize = 13.sp, textAlign = TextAlign.Center)
    }
}



// ============================================================
// ===== FAMILY ACCOUNTS CONTENT (shown when Family mode on) =====
// ============================================================

@Composable
private fun FamilyAccountsContent(
    members: List<FamilyMemberEntity>,
    onAddMember: () -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = 20.dp)) {

        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Family Members", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Surface(
                onClick = onAddMember,
                shape = RoundedCornerShape(12.dp),
                color = EmeraldPrimary.copy(alpha = 0.15f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Default.PersonAdd, "Add", tint = EmeraldPrimary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add Member", color = EmeraldPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (members.isEmpty()) {
            // Empty state
            Column(
                modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    modifier = Modifier.size(72.dp), shape = CircleShape,
                    color = EmeraldPrimary.copy(alpha = 0.1f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.FamilyRestroom, "Family",
                            tint = EmeraldPrimary, modifier = Modifier.size(36.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text("No Family Members Yet", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Add a family member to see their\naccounts and finances here",
                    color = TextSecondary, fontSize = 13.sp,
                    textAlign = TextAlign.Center, lineHeight = 19.sp
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = onAddMember,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) {
                    Icon(Icons.Default.PersonAdd, "Add", tint = Color.White, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Add Your First Member", color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            }
        } else {
            // Member cards
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                members.forEach { member ->
                    FamilyMemberAccountCard(member = member)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedButton(
                onClick = onAddMember,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp),
                border = ButtonDefaults.outlinedButtonBorder.copy(
                    brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
                        listOf(EmeraldPrimary, Color(0xFF00C853))
                    )
                )
            ) {
                Icon(Icons.Default.Add, "Add", tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add Another Member", color = EmeraldPrimary, fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(modifier = Modifier.height(100.dp))
    }
}

@Composable
private fun FamilyMemberAccountCard(member: FamilyMemberEntity) {
    val avatarIcon = when (member.avatarIconKey) {
        "woman", "girl"   -> Icons.Default.Face
        "elderly"         -> Icons.Default.Elderly
        "boy"             -> Icons.Default.Boy
        "child"           -> Icons.Default.ChildCare
        "star"            -> Icons.Default.Star
        else              -> Icons.Default.Person
    }
    val relationColors = mapOf(
        "Spouse" to Color(0xFFEC407A), "Parent" to Color(0xFFFF7043),
        "Child" to Color(0xFF42A5F5),  "Sibling" to Color(0xFF7E57C2),
        "Self" to EmeraldPrimary
    )
    val relationColor = relationColors[member.relation] ?: EmeraldPrimary

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = DarkSurface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar circle
            Surface(
                modifier = Modifier.size(52.dp), shape = CircleShape,
                color = relationColor.copy(alpha = 0.15f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(avatarIcon, member.name, tint = relationColor, modifier = Modifier.size(26.dp))
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(member.name, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(shape = RoundedCornerShape(6.dp), color = relationColor.copy(alpha = 0.18f)) {
                        Text(member.relation, color = relationColor, fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                    }
                    if (!member.phone.isNullOrBlank()) {
                        Text("• +91 ${member.phone}", color = TextSecondary, fontSize = 11.sp)
                    }
                }
            }

            // Status indicator
            val isLinked = member.status == "accepted"
            Surface(
                shape = CircleShape,
                color = if (isLinked) EmeraldPrimary.copy(0.15f) else TextSecondary.copy(0.1f)
            ) {
                Icon(
                    if (isLinked) Icons.Default.Link else Icons.Default.PersonOutline,
                    if (isLinked) "Linked" else "Not linked",
                    tint = if (isLinked) EmeraldPrimary else TextSecondary,
                    modifier = Modifier.padding(8.dp).size(18.dp)
                )
            }
        }
    }
}
