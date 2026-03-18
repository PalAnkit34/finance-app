package com.finfree.app.presentation.screens.export

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finfree.app.data.export.DataExporter
import com.finfree.app.data.local.AppDatabase
import com.finfree.app.presentation.components.FinFreeEmptyState
import com.finfree.app.presentation.components.FinFreeTopBar
import com.finfree.app.presentation.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * ExportScreen — Allows users to export expenses as CSV or PDF.
 *
 * Features:
 * - Quick range: This Month, Last Month, Last 3 Months, All Time
 * - Format picker: CSV or PDF
 * - Summary preview before export
 * - Share via Android share sheet
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportScreen(
    onBack: () -> Unit = {}
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    // State
    var selectedRange by remember { mutableStateOf(DateRange.THIS_MONTH) }
    var selectedFormat by remember { mutableStateOf(ExportFormat.CSV) }
    var isExporting by remember { mutableStateOf(false) }
    var previewCount by remember { mutableIntStateOf(0) }
    var previewTotal by remember { mutableIntStateOf(0) }

    // Load preview stats when range changes
    LaunchedEffect(selectedRange) {
        withContext(Dispatchers.IO) {
            try {
                val db = AppDatabase.getInstance(context)
                val (start, end) = selectedRange.getDateRange()
                val expenses = db.expenseDao().getExpensesByDateRangeSync("current_user", start, end)
                previewCount = expenses.size
                previewTotal = expenses.sumOf { it.amount }
            } catch (_: Exception) {
                previewCount = 0
                previewTotal = 0
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        // ===== TOP BAR =====
        FinFreeTopBar(
            title = "Export Data",
            showBack = true,
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ===== HERO CARD =====
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(listOf(EmeraldPrimary.copy(alpha = 0.15f), DarkSurface))
                        )
                        .padding(20.dp)
                ) {
                    Column {
                        Icon(
                            Icons.Default.FileUpload,
                            contentDescription = "Export",
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Export Expenses", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text(
                            "Download your transactions as CSV or PDF report.\nShare with your CA or for personal records.",
                            color = TextSecondary,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            // ===== DATE RANGE SELECTOR =====
            SectionHeader("Select Period")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DateRange.entries.forEach { range ->
                    val isSelected = selectedRange == range
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { selectedRange = range },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) EmeraldPrimary.copy(alpha = 0.15f) else DarkSurface,
                        border = if (isSelected) androidx.compose.foundation.BorderStroke(1.dp, EmeraldPrimary) else null
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(range.emoji, fontSize = 18.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                range.label,
                                color = if (isSelected) EmeraldPrimary else TextSecondary,
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // ===== FORMAT PICKER =====
            SectionHeader("Export Format")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ExportFormat.entries.forEach { format ->
                    val isSelected = selectedFormat == format
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedFormat = format },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) format.accentColor.copy(alpha = 0.12f) else DarkSurface
                        ),
                        border = if (isSelected) CardDefaults.outlinedCardBorder().copy(
                            brush = Brush.linearGradient(listOf(format.accentColor, format.accentColor))
                        ) else null
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(format.emoji, fontSize = 32.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                format.label,
                                color = if (isSelected) format.accentColor else Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(format.description, color = TextSecondary, fontSize = 11.sp, textAlign = TextAlign.Center)
                        }
                    }
                }
            }

            // ===== PREVIEW CARD =====
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Preview", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        PreviewStat("Transactions", "$previewCount")
                        PreviewStat("Total Amount", "₹$previewTotal")
                        PreviewStat("Format", selectedFormat.label)
                    }

                    if (previewCount == 0) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No transactions found for this period.", color = StatusWarning, fontSize = 12.sp)
                    }
                }
            }

            // ===== EXPORT BUTTON =====
            Button(
                onClick = {
                    if (previewCount == 0) {
                        Toast.makeText(context, "No transactions to export", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    isExporting = true
                    coroutineScope.launch {
                        try {
                            val db = AppDatabase.getInstance(context)
                            val (start, end) = selectedRange.getDateRange()
                            val expenses = withContext(Dispatchers.IO) {
                                db.expenseDao().getExpensesByDateRangeSync("current_user", start, end)
                            }

                            val dateRangeStr = "${selectedRange.label}: $start → $end"

                            val uri = withContext(Dispatchers.IO) {
                                when (selectedFormat) {
                                    ExportFormat.CSV -> DataExporter.exportToCsv(
                                        context, expenses,
                                        "finfree_${selectedRange.name.lowercase()}.csv"
                                    )
                                    ExportFormat.PDF -> DataExporter.exportToPdf(
                                        context, expenses, dateRangeStr,
                                        "finfree_${selectedRange.name.lowercase()}.pdf"
                                    )
                                    ExportFormat.EXCEL -> DataExporter.exportToExcel(
                                        context, expenses, dateRangeStr,
                                        "finfree_${selectedRange.name.lowercase()}.xls"
                                    )
                                }
                            }

                            if (uri != null) {
                                val mimeType = when (selectedFormat) {
                                    ExportFormat.CSV -> "text/csv"
                                    ExportFormat.PDF -> "application/pdf"
                                    ExportFormat.EXCEL -> "application/vnd.ms-excel"
                                }
                                DataExporter.shareFile(context, uri, mimeType)
                            } else {
                                Toast.makeText(context, "Export failed", Toast.LENGTH_SHORT).show()
                            }
                        } catch (e: Exception) {
                            Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                        } finally {
                            isExporting = false
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                enabled = !isExporting && previewCount > 0
            ) {
                if (isExporting) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Exporting...", fontWeight = FontWeight.Bold)
                } else {
                    Icon(Icons.Default.Share, "Export", modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Export & Share ${selectedFormat.label}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

// ===== COMPOSABLE HELPERS =====

@Composable
private fun SectionHeader(title: String) {
    Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
}

@Composable
private fun PreviewStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = EmeraldPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text(label, color = TextSecondary, fontSize = 11.sp)
    }
}

// ===== ENUMS =====

enum class DateRange(val label: String, val emoji: String) {
    THIS_MONTH("This Month", "📅"),
    LAST_MONTH("Last Month", "📆"),
    LAST_3_MONTHS("3 Months", "🗓️"),
    ALL_TIME("All Time", "📊");

    fun getDateRange(): Pair<String, String> {
        val today = LocalDate.now()
        val formatter = DateTimeFormatter.ISO_LOCAL_DATE
        return when (this) {
            THIS_MONTH -> Pair(today.withDayOfMonth(1).format(formatter), today.format(formatter))
            LAST_MONTH -> {
                val lastMonth = today.minusMonths(1)
                Pair(lastMonth.withDayOfMonth(1).format(formatter), lastMonth.withDayOfMonth(lastMonth.lengthOfMonth()).format(formatter))
            }
            LAST_3_MONTHS -> Pair(today.minusMonths(3).withDayOfMonth(1).format(formatter), today.format(formatter))
            ALL_TIME -> Pair("2020-01-01", today.format(formatter))
        }
    }
}

enum class ExportFormat(val label: String, val emoji: String, val description: String, val accentColor: Color) {
    CSV("CSV", "📋", "Spreadsheet\nfor Sheets", Color(0xFF3B82F6)),
    PDF("PDF", "📄", "Formatted\nreport", Color(0xFFEF4444)),
    EXCEL("Excel", "📊", "Full Excel\nworkbook", Color(0xFF22C55E))
}
