package com.finfree.app.presentation.screens.debt

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finfree.app.data.local.AppDatabase
import com.finfree.app.data.local.entity.DebtEntity
import com.finfree.app.presentation.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddDebtSheet(
    onDismiss: () -> Unit = {},
    onSaved: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    var name by remember { mutableStateOf("") }
    var totalAmount by remember { mutableStateOf("") }
    var paidAmount by remember { mutableStateOf("") }
    var interestRate by remember { mutableStateOf("") }
    var emi by remember { mutableStateOf("") }
    var dueDate by remember { mutableStateOf("") }
    var selectedEmoji by remember { mutableStateOf("💳") }
    var selectedType by remember { mutableStateOf("owe") }
    var isSaving by remember { mutableStateOf(false) }

    val emojis = listOf("💳", "🎓", "🚗", "🏠", "📱", "💊", "🛍️", "🏦")
    val types = listOf("owe" to "I Owe", "owed" to "Owed to Me")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = DarkSurface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(horizontal = 24.dp)
                .padding(bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Add Debt 💳", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp)

            // Emoji selector
            Text("Emoji", color = TextSecondary, fontSize = 13.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                emojis.forEach { emoji ->
                    Surface(
                        onClick = { selectedEmoji = emoji },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selectedEmoji == emoji) EmeraldPrimary.copy(alpha = 0.2f) else DarkSurfaceVariant,
                        border = if (selectedEmoji == emoji)
                            androidx.compose.foundation.BorderStroke(1.5.dp, EmeraldPrimary)
                        else null
                    ) {
                        Text(emoji, modifier = Modifier.padding(10.dp), fontSize = 20.sp)
                    }
                }
            }

            // Type selector
            Text("Type", color = TextSecondary, fontSize = 13.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                types.forEach { (value, label) ->
                    FilterChip(
                        selected = selectedType == value,
                        onClick = { selectedType = value },
                        label = { Text(label) },
                        shape = RoundedCornerShape(12.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldPrimary,
                            selectedLabelColor = Color.White,
                            containerColor = DarkSurfaceVariant,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            borderColor = Color.Transparent,
                            selectedBorderColor = Color.Transparent,
                            enabled = true,
                            selected = selectedType == value
                        )
                    )
                }
            }

            // Name
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Debt Name") },
                placeholder = { Text("e.g., Credit Card HDFC", color = TextSecondary.copy(alpha = 0.5f)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = EmeraldPrimary,
                    unfocusedBorderColor = DarkSurfaceVariant,
                    focusedLabelColor = EmeraldPrimary,
                    unfocusedLabelColor = TextSecondary,
                    cursorColor = EmeraldPrimary,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                singleLine = true
            )

            // Total amount & Paid amount
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = totalAmount,
                    onValueChange = { totalAmount = it.filter { c -> c.isDigit() } },
                    label = { Text("Total Amount") },
                    placeholder = { Text("₹", color = TextSecondary.copy(alpha = 0.5f)) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EmeraldPrimary, unfocusedBorderColor = DarkSurfaceVariant,
                        focusedLabelColor = EmeraldPrimary, unfocusedLabelColor = TextSecondary,
                        cursorColor = EmeraldPrimary, focusedTextColor = Color.White, unfocusedTextColor = Color.White
                    ),
                    singleLine = true
                )
                OutlinedTextField(
                    value = paidAmount,
                    onValueChange = { paidAmount = it.filter { c -> c.isDigit() } },
                    label = { Text("Paid So Far") },
                    placeholder = { Text("₹0", color = TextSecondary.copy(alpha = 0.5f)) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EmeraldPrimary, unfocusedBorderColor = DarkSurfaceVariant,
                        focusedLabelColor = EmeraldPrimary, unfocusedLabelColor = TextSecondary,
                        cursorColor = EmeraldPrimary, focusedTextColor = Color.White, unfocusedTextColor = Color.White
                    ),
                    singleLine = true
                )
            }

            // Interest rate & EMI
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = interestRate,
                    onValueChange = { interestRate = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Interest %") },
                    placeholder = { Text("12.5", color = TextSecondary.copy(alpha = 0.5f)) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EmeraldPrimary, unfocusedBorderColor = DarkSurfaceVariant,
                        focusedLabelColor = EmeraldPrimary, unfocusedLabelColor = TextSecondary,
                        cursorColor = EmeraldPrimary, focusedTextColor = Color.White, unfocusedTextColor = Color.White
                    ),
                    singleLine = true
                )
                OutlinedTextField(
                    value = emi,
                    onValueChange = { emi = it.filter { c -> c.isDigit() } },
                    label = { Text("EMI/Month") },
                    placeholder = { Text("₹", color = TextSecondary.copy(alpha = 0.5f)) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EmeraldPrimary, unfocusedBorderColor = DarkSurfaceVariant,
                        focusedLabelColor = EmeraldPrimary, unfocusedLabelColor = TextSecondary,
                        cursorColor = EmeraldPrimary, focusedTextColor = Color.White, unfocusedTextColor = Color.White
                    ),
                    singleLine = true
                )
            }

            // Due date
            OutlinedTextField(
                value = dueDate,
                onValueChange = { dueDate = it },
                label = { Text("Next Due Date") },
                placeholder = { Text("YYYY-MM-DD", color = TextSecondary.copy(alpha = 0.5f)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = EmeraldPrimary, unfocusedBorderColor = DarkSurfaceVariant,
                    focusedLabelColor = EmeraldPrimary, unfocusedLabelColor = TextSecondary,
                    cursorColor = EmeraldPrimary, focusedTextColor = Color.White, unfocusedTextColor = Color.White
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Save button
            Button(
                onClick = {
                    if (name.isBlank() || totalAmount.isBlank()) {
                        Toast.makeText(context, "Name and total amount required", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    isSaving = true
                    scope.launch {
                        try {
                            withContext(Dispatchers.IO) {
                                val db = AppDatabase.getInstance(context)
                                val entity = DebtEntity(
                                    id = UUID.randomUUID().toString(),
                                    userId = "current_user",
                                    name = name.trim(),
                                    emoji = selectedEmoji,
                                    totalAmount = totalAmount.toIntOrNull() ?: 0,
                                    paidAmount = paidAmount.toIntOrNull() ?: 0,
                                    interestRate = interestRate.toDoubleOrNull() ?: 0.0,
                                    emi = emi.toIntOrNull() ?: 0,
                                    dueDate = dueDate.trim(),
                                    type = selectedType,
                                    status = "active",
                                    createdAt = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
                                )
                                db.debtDao().insertDebt(entity)
                            }
                            Toast.makeText(context, "Debt added!", Toast.LENGTH_SHORT).show()
                            onSaved()
                        } catch (e: Exception) {
                            Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                        } finally {
                            isSaving = false
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                enabled = !isSaving && name.isNotBlank() && totalAmount.isNotBlank()
            ) {
                if (isSaving) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                } else {
                    Text("💾 Save Debt", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }
    }
}
