package com.finfree.app.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finfree.app.presentation.theme.*

@Composable
fun BudgetBar(
    category: String,
    emoji: String,
    spent: Int,
    budget: Int,
    modifier: Modifier = Modifier
) {
    val progress = if (budget > 0) (spent.toFloat() / budget).coerceIn(0f, 1f) else 0f
    val barColor = when {
        progress >= 0.9f -> StatusError
        progress >= 0.7f -> StatusWarning
        else -> EmeraldPrimary
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "$emoji $category",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "₹${formatAmount(spent)} / ₹${formatAmount(budget)}",
                color = TextSecondary,
                fontSize = 13.sp
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp),
            color = barColor,
            trackColor = DarkSurfaceVariant,
            strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
        )
    }
}

@Composable
fun ExpenseRow(
    emoji: String,
    category: String,
    merchant: String,
    amount: Int,
    time: String,
    locationName: String? = null,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurfaceVariant.copy(alpha = 0.5f)),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            // Category emoji
            Surface(
                modifier = Modifier.size(44.dp),
                shape = RoundedCornerShape(12.dp),
                color = DarkSurfaceVariant
            ) {
                Box(
                    contentAlignment = androidx.compose.ui.Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Text(text = emoji, fontSize = 22.sp)
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = merchant,
                    color = Color.White,
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp
                )
                Text(
                    text = "$category • $time",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
                if (!locationName.isNullOrBlank()) {
                    Text(
                        text = "📍 $locationName",
                        color = EmeraldPrimary.copy(alpha = 0.7f),
                        fontSize = 11.sp
                    )
                }
            }

            Text(
                text = "- ₹${formatAmount(amount)}",
                color = StatusError,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp
            )
        }
    }
}

fun formatAmount(amount: Int): String {
    return when {
        amount >= 10000000 -> "${(amount / 10000000.0).let { String.format("%.1f", it) }} Cr"
        amount >= 100000 -> "${(amount / 100000.0).let { String.format("%.1f", it) }} L"
        amount >= 1000 -> String.format("%,d", amount).replace(",", ",")
        else -> amount.toString()
    }
}
