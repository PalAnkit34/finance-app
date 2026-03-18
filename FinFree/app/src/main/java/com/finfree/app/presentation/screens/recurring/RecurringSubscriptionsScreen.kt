package com.finfree.app.presentation.screens.recurring

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.finfree.app.data.local.entity.RecurringSubscriptionEntity
import com.finfree.app.presentation.theme.*
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecurringSubscriptionsScreen(
    onBack: () -> Unit,
    viewModel: RecurringSubscriptionsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var showAddSheet by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Subscriptions & Bills", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddSheet = true },
                containerColor = EmeraldPrimary,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Add, "Add Subscription")
            }
        },
        containerColor = DarkBackground
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {
            // ----- TOTAL BURN HEADER -----
            item {
                TotalBurnHeader(
                    totalRecurring = state.totalRecurring,
                    totalSpent = state.totalSpent,
                    modifier = Modifier.padding(20.dp)
                )
            }

            // ----- CALENDAR STRIP -----
            item {
                Text(
                    "Upcoming Due Dates",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )
                CalendarStrip(
                    items = state.digitalSubscriptions + state.essentialBills,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            // ----- DIGITAL SUBSCRIPTIONS -----
            if (state.digitalSubscriptions.isNotEmpty()) {
                item {
                    Text(
                        "Digital Subscriptions",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                    )
                }
                items(state.digitalSubscriptions) { sub ->
                    SubscriptionItemCard(
                        subscription = sub,
                        onToggleAutoPay = { enabled -> viewModel.toggleAutoPay(sub, enabled) },
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                    )
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }

            // ----- ESSENTIAL RECURRING -----
            if (state.essentialBills.isNotEmpty()) {
                item {
                    Text(
                        "Essential Recurring",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                    )
                }
                items(state.essentialBills) { bill ->
                    EssentialBillCard(
                        bill = bill,
                        onMarkPaid = { viewModel.markAsPaid(bill) },
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                    )
                }
            }
        }

        if (showAddSheet) {
            com.finfree.app.presentation.screens.recurring.components.AddSubscriptionBottomSheet(
                onDismiss = { showAddSheet = false },
                onAdd = { name, amount, type, date, vpa, note ->
                    viewModel.addSubscription(name, amount, type, date, vpa, note)
                    showAddSheet = false
                }
            )
        }
    }
}

@Composable
fun TotalBurnHeader(totalRecurring: Int, totalSpent: Int, modifier: Modifier = Modifier) {
    val progress = if (totalRecurring > 0) totalSpent.toFloat() / totalRecurring.toFloat() else 0f
    
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1A3C)) // Deep Indigo
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text("Total Monthly Recurring", color = TextSecondary, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text("₹$totalRecurring", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(24.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Spent: ₹$totalSpent", color = TextSecondary, fontSize = 12.sp)
                Text("Remaining: ₹${totalRecurring - totalSpent}", color = TextSecondary, fontSize = 12.sp)
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                color = EmeraldPrimary,
                trackColor = Color.White.copy(alpha = 0.1f)
            )
        }
    }
}

@Composable
fun CalendarStrip(items: List<RecurringSubscriptionEntity>, modifier: Modifier = Modifier) {
    val today = LocalDate.now()
    val upcomingDays = (0..14).map { today.plusDays(it.toLong()) }
    
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(upcomingDays) { date ->
            val hasBill = items.any { 
                Instant.ofEpochMilli(it.dueDateMillis).atZone(ZoneId.systemDefault()).toLocalDate() == date 
            }
            val isToday = date == today
            
            Column(
                modifier = Modifier
                    .width(56.dp)
                    .height(72.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (isToday) EmeraldPrimary else DarkSurface)
                    .padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    date.format(DateTimeFormatter.ofPattern("EEE")),
                    color = if (isToday) Color.White else TextSecondary,
                    fontSize = 12.sp
                )
                Text(
                    date.dayOfMonth.toString(),
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                if (hasBill) {
                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(if (isToday) Color.White else Color(0xFFFF6B6B)))
                } else {
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }
    }
}

@Composable
fun SubscriptionItemCard(
    subscription: RecurringSubscriptionEntity,
    onToggleAutoPay: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val brandConfig = getBrandConfig(subscription.name)
    val dueDate = Instant.ofEpochMilli(subscription.dueDateMillis).atZone(ZoneId.systemDefault()).toLocalDate()
    val isPaid = subscription.status == "paid"

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(brandConfig.color.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Text(brandConfig.emoji, fontSize = 24.sp)
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            // Details
            Column(modifier = Modifier.weight(1f)) {
                Text(subscription.name, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                val statusText = if (isPaid) "Paid" else "Due ${dueDate.format(DateTimeFormatter.ofPattern("MMM dd"))}"
                Text(statusText, color = if (isPaid) EmeraldPrimary else TextSecondary, fontSize = 13.sp)
            }
            
            // Amount & Toggle
            Column(horizontalAlignment = Alignment.End) {
                Text("₹${subscription.amount}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Switch(
                    checked = subscription.isAutoPayEnabled,
                    onCheckedChange = onToggleAutoPay,
                    modifier = Modifier.height(24.dp)
                )
            }
        }
    }
}

@Composable
fun EssentialBillCard(
    bill: RecurringSubscriptionEntity,
    onMarkPaid: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val dueDate = Instant.ofEpochMilli(bill.dueDateMillis).atZone(ZoneId.systemDefault()).toLocalDate()
    val isPaid = bill.status == "paid"

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF6C5CE7).copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🏠", fontSize = 28.sp)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(bill.name, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                    Text("Due ${dueDate.format(DateTimeFormatter.ofPattern("MMM dd, yyyy"))}", color = TextSecondary, fontSize = 13.sp)
                }
                Text("₹${bill.amount}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = { /* Placeholder for receipt DL */ },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Receipt", color = Color.White)
                }
                
                Button(
                    onClick = {
                        if (!isPaid) {
                            launchUpiIntent(context, bill.payeeVpa, bill.name, bill.amount.toString(), bill.transactionNote)
                            // Ideally handled via SMS Broadcast Receiver, but adding fallback just in case
                            onMarkPaid() 
                        }
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isPaid) DarkSurface else EmeraldPrimary,
                        contentColor = if (isPaid) EmeraldPrimary else Color.White
                    ),
                    enabled = !isPaid
                ) {
                    Text(if (isPaid) "Paid ✓" else "Pay Now", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

private fun launchUpiIntent(context: Context, payeeVpa: String, payeeName: String, amount: String, note: String) {
    if (payeeVpa.isEmpty()) return
    val uriStr = "upi://pay?pa=$payeeVpa&pn=${Uri.encode(payeeName)}&am=$amount&cu=INR&tn=${Uri.encode(note)}"
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uriStr))
    val chooser = Intent.createChooser(intent, "Pay with")
    try {
        context.startActivity(chooser)
    } catch (e: Exception) {
        // Handle exception (no UPI app found)
    }
}

data class BrandConfig(val color: Color, val emoji: String)

fun getBrandConfig(name: String): BrandConfig {
    val lower = name.lowercase()
    return when {
        lower.contains("netflix") -> BrandConfig(Color(0xFFE50914), "🎬")
        lower.contains("youtube") -> BrandConfig(Color(0xFFFF0000), "▶️")
        lower.contains("spotify") -> BrandConfig(Color(0xFF1DB954), "🎵")
        lower.contains("prime") -> BrandConfig(Color(0xFF00A8E1), "📦")
        lower.contains("gym") -> BrandConfig(Color(0xFFFF8A5C), "💪")
        lower.contains("rent") -> BrandConfig(Color(0xFF6C5CE7), "🏠")
        else -> BrandConfig(Color(0xFF95E1D3), "💳")
    }
}
