package com.finfree.app.presentation.screens.expenses

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finfree.app.data.local.entity.ExpenseEntity
import com.finfree.app.presentation.theme.*

/**
 * EditExpenseSheet — Bottom sheet for editing an existing expense or income.
 * Pre-fills all fields from the provided ExpenseEntity.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditExpenseSheet(
    expense: ExpenseEntity,
    onDismiss: () -> Unit = {},
    onUpdate: (id: String, amount: Int, category: String, note: String, paymentMethod: String, type: String) -> Unit = { _, _, _, _, _, _ -> },
    onDelete: (ExpenseEntity) -> Unit = {}
) {
    val isIncome = expense.type == "income"

    val expenseCategories = listOf(
        CategoryOption("🍕", "Food"),
        CategoryOption("🛍️", "Shopping"),
        CategoryOption("🚗", "Transport"),
        CategoryOption("💡", "Bills"),
        CategoryOption("🎬", "Entertainment"),
        CategoryOption("💊", "Health"),
        CategoryOption("📚", "Education"),
        CategoryOption("📦", "Other")
    )

    val incomeCategories = listOf(
        CategoryOption("💼", "Salary"),
        CategoryOption("💻", "Freelance"),
        CategoryOption("📈", "Investment"),
        CategoryOption("🏢", "Business"),
        CategoryOption("🏠", "Rental"),
        CategoryOption("🎁", "Gift"),
        CategoryOption("💰", "Refund"),
        CategoryOption("📦", "Other")
    )

    val categories = if (isIncome) incomeCategories else expenseCategories
    val paymentMethods = if (isIncome) {
        listOf("Bank Transfer", "UPI", "Cash", "Cheque", "Other")
    } else {
        listOf("UPI", "Card", "Cash", "Other")
    }

    var amount by remember { mutableStateOf(expense.amount.toString()) }
    var selectedCategory by remember {
        mutableStateOf(categories.find { it.name == expense.category } ?: categories.last())
    }
    var note by remember { mutableStateOf(expense.note) }
    var selectedPayment by remember { mutableStateOf(expense.paymentMethod) }
    var isSaving by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete ${if (isIncome) "Income" else "Expense"}?", color = Color.White) },
            text = { Text("This action cannot be undone.", color = TextSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    onDelete(expense)
                    showDeleteConfirm = false
                }) {
                    Text("Delete", color = StatusError)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            containerColor = DarkSurface
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = DarkSurface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = {
            Surface(
                modifier = Modifier
                    .padding(top = 12.dp)
                    .width(40.dp)
                    .height(4.dp),
                shape = RoundedCornerShape(2.dp),
                color = DarkSurfaceVariant
            ) {}
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isIncome) "✏️ Edit Income" else "✏️ Edit Expense",
                    color = if (isIncome) EmeraldPrimary else Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
                Row {
                    IconButton(onClick = { showDeleteConfirm = true }) {
                        Icon(Icons.Default.Delete, "Delete", tint = StatusError)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, "Close", tint = TextSecondary)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Amount input
            OutlinedTextField(
                value = amount,
                onValueChange = { newVal ->
                    if (newVal.all { it.isDigit() } && newVal.length <= 7) {
                        amount = newVal
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                textStyle = androidx.compose.ui.text.TextStyle(
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isIncome) EmeraldPrimary else Color.White,
                    textAlign = TextAlign.Center
                ),
                prefix = {
                    Text(
                        text = if (isIncome) "+ ₹ " else "₹ ",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isIncome) EmeraldPrimary else StatusError
                    )
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = EmeraldPrimary,
                    unfocusedBorderColor = DarkSurfaceVariant,
                    cursorColor = EmeraldPrimary
                )
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Category pills
            Text("Category", color = TextSecondary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    val isSelected = selectedCategory == cat
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedCategory = cat },
                        label = { Text("${cat.emoji} ${cat.name}", fontSize = 13.sp) },
                        shape = RoundedCornerShape(20.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldPrimary.copy(alpha = 0.15f),
                            selectedLabelColor = EmeraldPrimary,
                            containerColor = DarkSurfaceVariant.copy(alpha = 0.5f),
                            labelColor = Color.White
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            borderColor = Color.Transparent,
                            selectedBorderColor = EmeraldPrimary,
                            enabled = true,
                            selected = isSelected
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Note field
            OutlinedTextField(
                value = note,
                onValueChange = { if (it.length <= 100) note = it },
                label = { Text("Note") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                supportingText = { Text("${note.length}/100", color = TextSecondary) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = EmeraldPrimary,
                    unfocusedBorderColor = DarkSurfaceVariant,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = EmeraldPrimary,
                    focusedLabelColor = EmeraldPrimary,
                    unfocusedLabelColor = TextSecondary
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Date display (read only)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "📅", fontSize = 18.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = expense.date, color = Color.White, fontSize = 14.sp)
                if (!expense.locationName.isNullOrBlank()) {
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(text = "📍", fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = expense.locationName, color = EmeraldPrimary.copy(alpha = 0.7f), fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Payment method
            Text("Payment Method", color = TextSecondary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                paymentMethods.forEach { method ->
                    val isSelected = selectedPayment == method
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedPayment = method },
                        label = { Text(method, fontSize = 12.sp) },
                        shape = RoundedCornerShape(12.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldPrimary.copy(alpha = 0.15f),
                            selectedLabelColor = EmeraldPrimary,
                            containerColor = DarkSurfaceVariant.copy(alpha = 0.5f),
                            labelColor = Color.White
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            borderColor = Color.Transparent,
                            selectedBorderColor = EmeraldPrimary,
                            enabled = true,
                            selected = isSelected
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Update button
            Button(
                onClick = {
                    isSaving = true
                    val amountInt = amount.toIntOrNull() ?: 0
                    onUpdate(expense.id, amountInt, selectedCategory.name, note, selectedPayment, expense.type)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                enabled = amount.isNotEmpty() && (amount.toIntOrNull() ?: 0) > 0
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Update ✓", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
