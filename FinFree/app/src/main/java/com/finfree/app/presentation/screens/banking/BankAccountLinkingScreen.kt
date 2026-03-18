package com.finfree.app.presentation.screens.banking

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finfree.app.presentation.theme.*

@Composable
fun BankAccountLinkingScreen(onBack: () -> Unit = {}) {
    val scrollState = rememberScrollState()

    Column(modifier = Modifier.fillMaxSize().background(DarkBackground).verticalScroll(scrollState)) {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White) }
            Text("Bank Accounts", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
        }

        // Info card
        Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = StatusInfo.copy(alpha = 0.1f))) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🔒", fontSize = 24.sp); Spacer(modifier = Modifier.width(8.dp))
                    Text("Account Aggregator Framework", color = StatusInfo, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text("RBI-regulated secure data sharing. Your bank data stays encrypted and is never stored on our servers.", color = Color.White, fontSize = 13.sp, lineHeight = 18.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Linked accounts
        Text("Linked Accounts", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, modifier = Modifier.padding(horizontal = 20.dp))
        Spacer(modifier = Modifier.height(8.dp))

        // Empty state
        Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = DarkSurface)) {
            Column(modifier = Modifier.fillMaxWidth().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("🏦", fontSize = 40.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text("No accounts linked yet", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                Text("Link your bank for auto-tracking", color = TextSecondary, fontSize = 13.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Popular banks
        Text("Popular Banks", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, modifier = Modifier.padding(horizontal = 20.dp))
        Spacer(modifier = Modifier.height(8.dp))

        listOf("🏦 HDFC Bank" to "Savings, FD, CC", "🏦 SBI" to "Savings, Loans", "🏦 ICICI Bank" to "Savings, CC", "🏦 Axis Bank" to "Savings, FD", "🏦 Kotak" to "811 Savings", "🏦 Yes Bank" to "Savings").forEach { (bank, types) ->
            Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 3.dp), shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = DarkSurface)) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(bank, color = Color.White, fontWeight = FontWeight.Medium, fontSize = 15.sp, modifier = Modifier.weight(1f))
                    Text(types, color = TextSecondary, fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = {}, modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).height(50.dp), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)) {
            Text("Link Bank Account", fontWeight = FontWeight.SemiBold)
        }
        Spacer(modifier = Modifier.height(100.dp))
    }
}
