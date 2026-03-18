package com.finfree.app.presentation.screens.recurring.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finfree.app.presentation.theme.*
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddSubscriptionBottomSheet(
    onDismiss: () -> Unit,
    onAdd: (name: String, amount: Int, type: String, dueDateMillis: Long, vpa: String, note: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var isEssential by remember { mutableStateOf(false) }
    var dueDay by remember { mutableStateOf("1") }
    var vpa by remember { mutableStateOf("") }
    
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DarkSurface,
        dragHandle = { BottomSheetDefaults.DragHandle(color = TextSecondary) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 50.dp)
        ) {
            Text("Add Recurring Item", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(24.dp))

            // Popular Suggestions
            Text("Suggestions", color = TextSecondary, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(12.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                val suggestions = listOf(
                    "Netflix" to false, "Spotify" to false, "YouTube Premium" to false, 
                    "Home Rent" to true, "Gym Membership" to true
                )
                items(suggestions) { (suggestionName, essential) ->
                    SuggestionChip(
                        name = suggestionName,
                        onClick = { 
                            name = suggestionName
                            isEssential = essential 
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Service/Bill Name", color = TextSecondary) },
                colors = TextFieldDefaults.outlinedTextFieldColors(
                    focusedBorderColor = EmeraldPrimary,
                    unfocusedBorderColor = TextSecondary.copy(alpha = 0.5f),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Amount (₹)", color = TextSecondary) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        focusedBorderColor = EmeraldPrimary,
                        unfocusedBorderColor = TextSecondary.copy(alpha = 0.5f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.weight(1f)
                )

                OutlinedTextField(
                    value = dueDay,
                    onValueChange = { dueDay = it },
                    label = { Text("Day (1-31)", color = TextSecondary) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        focusedBorderColor = EmeraldPrimary,
                        unfocusedBorderColor = TextSecondary.copy(alpha = 0.5f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("Category Type", color = TextSecondary, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth().height(48.dp).clip(RoundedCornerShape(12.dp)).background(DarkBackground)
            ) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxHeight()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (!isEssential) EmeraldPrimary.copy(alpha = 0.2f) else Color.Transparent)
                        .clickable { isEssential = false },
                    contentAlignment = Alignment.Center
                ) {
                    Text("Digital", color = if (!isEssential) EmeraldPrimary else TextSecondary, fontWeight = FontWeight.Bold)
                }
                Box(
                    modifier = Modifier.weight(1f).fillMaxHeight()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isEssential) EmeraldPrimary.copy(alpha = 0.2f) else Color.Transparent)
                        .clickable { isEssential = true },
                    contentAlignment = Alignment.Center
                ) {
                    Text("Essential", color = if (isEssential) EmeraldPrimary else TextSecondary, fontWeight = FontWeight.Bold)
                }
            }

            if (isEssential) {
                Spacer(modifier = Modifier.height(20.dp))
                OutlinedTextField(
                    value = vpa,
                    onValueChange = { vpa = it },
                    label = { Text("Payee UPI ID (VPA)", color = TextSecondary) },
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        focusedBorderColor = EmeraldPrimary,
                        unfocusedBorderColor = TextSecondary.copy(alpha = 0.5f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = { 
                    val day = dueDay.toIntOrNull()?.coerceIn(1, 31) ?: 1
                    val today = LocalDate.now()
                    var targetDate = today.withDayOfMonth(day.coerceAtMost(today.lengthOfMonth()))
                    if (targetDate.isBefore(today)) {
                        targetDate = targetDate.plusMonths(1)
                    }
                    val dateMillis = targetDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
                    
                    onAdd(
                        name,
                        amount.toIntOrNull() ?: 0,
                        if (isEssential) "essential" else "digital",
                        dateMillis,
                        vpa,
                        "Payment for $name"
                    ) 
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
            ) {
                Text("Add Recurring Item", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

@Composable
fun SuggestionChip(name: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(DarkBackground)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(name, color = Color.White, fontSize = 13.sp)
    }
}
