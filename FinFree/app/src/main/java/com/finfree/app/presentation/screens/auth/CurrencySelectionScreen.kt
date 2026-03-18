package com.finfree.app.presentation.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finfree.app.presentation.theme.*

data class CurrencyOption(
    val symbol: String,
    val code: String,
    val name: String,
    val flag: String
)

@Composable
fun CurrencySelectionScreen(
    onBack: () -> Unit = {},
    onContinue: (currencyCode: String) -> Unit = {}
) {
    var selectedCurrency by remember { mutableStateOf("INR") }
    var searchQuery by remember { mutableStateOf("") }
    val scrollState = rememberScrollState()

    val currencies = listOf(
        CurrencyOption("₹", "INR", "Indian Rupee", "🇮🇳"),
        CurrencyOption("$", "USD", "US Dollar", "🇺🇸"),
        CurrencyOption("€", "EUR", "Euro", "🇪🇺"),
        CurrencyOption("£", "GBP", "British Pound", "🇬🇧"),
        CurrencyOption("¥", "JPY", "Japanese Yen", "🇯🇵"),
        CurrencyOption("A$", "AUD", "Australian Dollar", "🇦🇺"),
        CurrencyOption("C$", "CAD", "Canadian Dollar", "🇨🇦"),
        CurrencyOption("Fr", "CHF", "Swiss Franc", "🇨🇭"),
        CurrencyOption("¥", "CNY", "Chinese Yuan", "🇨🇳"),
        CurrencyOption("R", "ZAR", "South African Rand", "🇿🇦"),
        CurrencyOption("د.إ", "AED", "UAE Dirham", "🇦🇪"),
        CurrencyOption("ر.س", "SAR", "Saudi Riyal", "🇸🇦"),
        CurrencyOption("₱", "PHP", "Philippine Peso", "🇵🇭"),
        CurrencyOption("฿", "THB", "Thai Baht", "🇹🇭"),
        CurrencyOption("₩", "KRW", "South Korean Won", "🇰🇷"),
        CurrencyOption("R$", "BRL", "Brazilian Real", "🇧🇷")
    )

    val filteredCurrencies = if (searchQuery.isBlank()) currencies
    else currencies.filter {
        it.code.contains(searchQuery, ignoreCase = true) ||
                it.name.contains(searchQuery, ignoreCase = true)
    }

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

        // Progress (between step 1 and step 2)
        Column(modifier = Modifier.fillMaxWidth()) {
            Text("Step 2 of 6", color = TextSecondary, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { 2f / 6f },
                modifier = Modifier.fillMaxWidth().height(4.dp),
                color = EmeraldPrimary,
                trackColor = DarkSurfaceVariant,
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Choose your currency",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "We'll use this to display amounts",
            fontSize = 16.sp,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Search bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search currency...") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = EmeraldPrimary,
                unfocusedBorderColor = DarkSurfaceVariant,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                cursorColor = EmeraldPrimary
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Currency list
        Column(
            modifier = Modifier.weight(1f).verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            filteredCurrencies.forEach { currency ->
                val isSelected = selectedCurrency == currency.code
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedCurrency = currency.code },
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected)
                        EmeraldPrimary.copy(alpha = 0.15f)
                    else
                        DarkSurfaceVariant.copy(alpha = 0.4f),
                    border = if (isSelected)
                        androidx.compose.foundation.BorderStroke(1.5.dp, EmeraldPrimary)
                    else null
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(currency.flag, fontSize = 24.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "${currency.code} — ${currency.name}",
                                color = if (isSelected) EmeraldPrimary else Color.White,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                fontSize = 15.sp
                            )
                        }
                        Text(
                            currency.symbol,
                            color = if (isSelected) EmeraldPrimary else TextSecondary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { onContinue(selectedCurrency) },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
            enabled = selectedCurrency.isNotEmpty()
        ) {
            Text("Continue", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
