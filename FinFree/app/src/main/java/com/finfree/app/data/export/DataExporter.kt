package com.finfree.app.data.export

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.util.Log
import androidx.core.content.FileProvider
import com.finfree.app.data.local.entity.ExpenseEntity
import java.io.File
import java.io.FileOutputStream
import java.text.NumberFormat
import java.util.Locale

/**
 * DataExporter — Generates CSV and PDF exports of expense data.
 *
 * CSV: Standard comma-separated file with headers.
 * PDF: Formatted report with summary stats + expense table.
 */
object DataExporter {

    private const val TAG = "DataExporter"
    private val currencyFormat = NumberFormat.getCurrencyInstance(Locale("en", "IN"))

    // ===== CSV EXPORT =====

    /**
     * Export expenses to CSV file and return shareable URI.
     */
    fun exportToCsv(
        context: Context,
        expenses: List<ExpenseEntity>,
        fileName: String = "finfree_expenses.csv"
    ): Uri? {
        return try {
            val dir = File(context.cacheDir, "exports")
            dir.mkdirs()
            val file = File(dir, fileName)

            FileOutputStream(file).bufferedWriter().use { writer ->
                // Header
                writer.write("Date,Category,Amount (₹),Note,Payment Method,Source")
                writer.newLine()

                // Data rows
                expenses.sortedByDescending { it.date }.forEach { e ->
                    val note = e.note.replace(",", ";").replace("\"", "'")
                    writer.write("${e.date},${e.category},${e.amount},\"$note\",${e.paymentMethod},${e.source}")
                    writer.newLine()
                }
            }

            Log.d(TAG, "CSV exported: ${file.absolutePath} (${expenses.size} rows)")
            getShareableUri(context, file)
        } catch (e: Exception) {
            Log.e(TAG, "CSV export failed", e)
            null
        }
    }

    // ===== PDF EXPORT =====

    /**
     * Export expenses to PDF report and return shareable URI.
     */
    fun exportToPdf(
        context: Context,
        expenses: List<ExpenseEntity>,
        dateRange: String = "",
        fileName: String = "finfree_report.pdf"
    ): Uri? {
        return try {
            val dir = File(context.cacheDir, "exports")
            dir.mkdirs()
            val file = File(dir, fileName)

            val document = PdfDocument()
            val pageWidth = 595  // A4
            val pageHeight = 842
            var pageNum = 1
            var yPos = 0f

            val titlePaint = Paint().apply {
                color = Color.parseColor("#10B981")
                textSize = 22f
                isFakeBoldText = true
                isAntiAlias = true
            }
            val headerPaint = Paint().apply {
                color = Color.parseColor("#1F2937")
                textSize = 14f
                isFakeBoldText = true
                isAntiAlias = true
            }
            val bodyPaint = Paint().apply {
                color = Color.parseColor("#4B5563")
                textSize = 11f
                isAntiAlias = true
            }
            val subtitlePaint = Paint().apply {
                color = Color.parseColor("#6B7280")
                textSize = 12f
                isAntiAlias = true
            }
            val linePaint = Paint().apply {
                color = Color.parseColor("#E5E7EB")
                strokeWidth = 1f
            }
            val accentBgPaint = Paint().apply {
                color = Color.parseColor("#F0FDF4")
                style = Paint.Style.FILL
            }

            var currentPage: android.graphics.pdf.PdfDocument.Page? = null

            fun newPage(): Canvas {
                val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum++).create()
                val page = document.startPage(pageInfo)
                currentPage = page
                yPos = 40f
                return page.canvas
            }

            fun finishPage(canvas: Canvas) {
                // Footer
                bodyPaint.color = Color.parseColor("#9CA3AF")
                bodyPaint.textSize = 9f
                canvas.drawText("FinFree • Page ${pageNum - 1}", 40f, pageHeight - 20f, bodyPaint)
                bodyPaint.color = Color.parseColor("#4B5563")
                bodyPaint.textSize = 11f

                currentPage?.let { document.finishPage(it) }
            }

            var canvas = newPage()

            // ===== PAGE 1: HEADER + SUMMARY =====

            // Title
            canvas.drawText("FinFree", 40f, yPos + 22f, titlePaint)
            yPos += 30f
            canvas.drawText("Expense Report", 40f, yPos + 14f, headerPaint)
            yPos += 20f
            if (dateRange.isNotBlank()) {
                canvas.drawText("Period: $dateRange", 40f, yPos + 12f, subtitlePaint)
                yPos += 18f
            }
            canvas.drawText("Generated: ${java.time.LocalDate.now()}", 40f, yPos + 12f, subtitlePaint)
            yPos += 30f

            // Divider
            canvas.drawLine(40f, yPos, pageWidth - 40f, yPos, linePaint)
            yPos += 20f

            // Summary stats
            val totalExpense = expenses.sumOf { it.amount }
            val categoryMap = expenses.groupBy { it.category }
                .mapValues { (_, list) -> list.sumOf { it.amount } }
                .toList().sortedByDescending { it.second }
            val avgDaily = if (expenses.isNotEmpty()) {
                val days = expenses.map { it.date }.distinct().size
                if (days > 0) totalExpense / days else totalExpense
            } else 0

            // Summary box
            canvas.drawRect(40f, yPos, pageWidth - 40f, yPos + 70f, accentBgPaint)
            yPos += 20f
            headerPaint.textSize = 13f
            canvas.drawText("Summary", 55f, yPos, headerPaint)
            yPos += 18f
            canvas.drawText("Total Expenses: ₹$totalExpense", 55f, yPos, bodyPaint)
            yPos += 16f
            canvas.drawText("Transactions: ${expenses.size}  •  Avg Daily: ₹$avgDaily  •  Categories: ${categoryMap.size}", 55f, yPos, bodyPaint)
            yPos += 30f

            // Category breakdown
            yPos += 10f
            headerPaint.textSize = 14f
            canvas.drawText("Category Breakdown", 40f, yPos, headerPaint)
            yPos += 20f

            categoryMap.take(10).forEach { (cat, total) ->
                val pct = if (totalExpense > 0) (total * 100 / totalExpense) else 0
                canvas.drawText("$cat", 55f, yPos, bodyPaint)
                canvas.drawText("₹$total ($pct%)", 300f, yPos, bodyPaint)
                yPos += 16f
            }

            yPos += 20f
            canvas.drawLine(40f, yPos, pageWidth - 40f, yPos, linePaint)
            yPos += 20f

            // ===== EXPENSE TABLE =====
            headerPaint.textSize = 14f
            canvas.drawText("Transaction Details", 40f, yPos, headerPaint)
            yPos += 22f

            // Table header
            headerPaint.textSize = 10f
            canvas.drawText("Date", 40f, yPos, headerPaint)
            canvas.drawText("Category", 140f, yPos, headerPaint)
            canvas.drawText("Amount", 280f, yPos, headerPaint)
            canvas.drawText("Note", 370f, yPos, headerPaint)
            yPos += 4f
            canvas.drawLine(40f, yPos, pageWidth - 40f, yPos, linePaint)
            yPos += 14f

            // Table rows
            val sorted = expenses.sortedByDescending { it.date }
            for (expense in sorted) {
                if (yPos > pageHeight - 60) {
                    finishPage(canvas)
                    canvas = newPage()
                    // Re-draw table header on new page
                    canvas.drawText("Date", 40f, yPos, headerPaint)
                    canvas.drawText("Category", 140f, yPos, headerPaint)
                    canvas.drawText("Amount", 280f, yPos, headerPaint)
                    canvas.drawText("Note", 370f, yPos, headerPaint)
                    yPos += 4f
                    canvas.drawLine(40f, yPos, pageWidth - 40f, yPos, linePaint)
                    yPos += 14f
                }

                bodyPaint.textSize = 10f
                canvas.drawText(expense.date, 40f, yPos, bodyPaint)
                canvas.drawText(expense.category, 140f, yPos, bodyPaint)
                canvas.drawText("₹${expense.amount}", 280f, yPos, bodyPaint)
                val note = if (expense.note.length > 25) expense.note.take(25) + "…" else expense.note
                canvas.drawText(note, 370f, yPos, bodyPaint)
                yPos += 14f
            }

            finishPage(canvas)
            document.writeTo(FileOutputStream(file))
            document.close()

            Log.d(TAG, "PDF exported: ${file.absolutePath}")
            getShareableUri(context, file)
        } catch (e: Exception) {
            Log.e(TAG, "PDF export failed", e)
            null
        }
    }

    // ===== EXCEL EXPORT (SpreadsheetML XML) =====

    /**
     * Export expenses to Excel-compatible XML (.xls) using SpreadsheetML.
     * No external library needed — uses Android's built-in XmlSerializer.
     */
    fun exportToExcel(
        context: Context,
        expenses: List<ExpenseEntity>,
        dateRange: String = "",
        fileName: String = "finfree_expenses.xls"
    ): Uri? {
        return try {
            val dir = File(context.cacheDir, "exports")
            dir.mkdirs()
            val file = File(dir, fileName)

            val sorted = expenses.sortedByDescending { it.date }
            val totalExpense = sorted.filter { it.type == "expense" }.sumOf { it.amount }
            val totalIncome = sorted.filter { it.type == "income" }.sumOf { it.amount }
            val categoryMap = sorted.filter { it.type == "expense" }
                .groupBy { it.category }
                .mapValues { (_, list) -> list.sumOf { it.amount } }
                .toList().sortedByDescending { it.second }

            FileOutputStream(file).bufferedWriter().use { w ->
                w.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n")
                w.write("<?mso-application progid=\"Excel.Sheet\"?>\n")
                w.write("<Workbook xmlns=\"urn:schemas-microsoft-com:office:spreadsheet\"\n")
                w.write(" xmlns:ss=\"urn:schemas-microsoft-com:office:spreadsheet\">\n")

                // Styles
                w.write("<Styles>\n")
                w.write("<Style ss:ID=\"Header\"><Font ss:Bold=\"1\" ss:Color=\"#FFFFFF\" ss:Size=\"12\"/><Interior ss:Color=\"#10B981\" ss:Pattern=\"Solid\"/></Style>\n")
                w.write("<Style ss:ID=\"Title\"><Font ss:Bold=\"1\" ss:Size=\"14\" ss:Color=\"#10B981\"/></Style>\n")
                w.write("<Style ss:ID=\"Money\"><NumberFormat ss:Format=\"₹#,##0\"/></Style>\n")
                w.write("<Style ss:ID=\"Alt\"><Interior ss:Color=\"#F8FAFC\" ss:Pattern=\"Solid\"/></Style>\n")
                w.write("</Styles>\n")

                // Sheet 1: Transactions
                w.write("<Worksheet ss:Name=\"Transactions\">\n<Table>\n")

                // Header row
                w.write("<Row ss:StyleID=\"Header\">\n")
                listOf("Date", "Type", "Category", "Amount (₹)", "Note", "Payment Method", "Location").forEach { h ->
                    w.write("<Cell><Data ss:Type=\"String\">$h</Data></Cell>\n")
                }
                w.write("</Row>\n")

                // Data rows
                sorted.forEachIndexed { index, e ->
                    val style = if (index % 2 == 1) " ss:StyleID=\"Alt\"" else ""
                    val note = e.note.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")
                    val loc = e.locationName?.replace("&", "&amp;")?.replace("<", "&lt;") ?: ""
                    w.write("<Row$style>\n")
                    w.write("<Cell><Data ss:Type=\"String\">${e.date}</Data></Cell>\n")
                    w.write("<Cell><Data ss:Type=\"String\">${e.type.uppercase()}</Data></Cell>\n")
                    w.write("<Cell><Data ss:Type=\"String\">${e.category}</Data></Cell>\n")
                    w.write("<Cell ss:StyleID=\"Money\"><Data ss:Type=\"Number\">${e.amount}</Data></Cell>\n")
                    w.write("<Cell><Data ss:Type=\"String\">$note</Data></Cell>\n")
                    w.write("<Cell><Data ss:Type=\"String\">${e.paymentMethod}</Data></Cell>\n")
                    w.write("<Cell><Data ss:Type=\"String\">$loc</Data></Cell>\n")
                    w.write("</Row>\n")
                }

                w.write("</Table>\n</Worksheet>\n")

                // Sheet 2: Summary
                w.write("<Worksheet ss:Name=\"Summary\">\n<Table>\n")
                w.write("<Row ss:StyleID=\"Title\"><Cell><Data ss:Type=\"String\">FinFree Summary Report</Data></Cell></Row>\n")
                if (dateRange.isNotBlank()) {
                    w.write("<Row><Cell><Data ss:Type=\"String\">Period: $dateRange</Data></Cell></Row>\n")
                }
                w.write("<Row><Cell><Data ss:Type=\"String\">Generated: ${java.time.LocalDate.now()}</Data></Cell></Row>\n")
                w.write("<Row></Row>\n") // blank

                w.write("<Row ss:StyleID=\"Header\"><Cell><Data ss:Type=\"String\">Metric</Data></Cell><Cell><Data ss:Type=\"String\">Value</Data></Cell></Row>\n")
                w.write("<Row><Cell><Data ss:Type=\"String\">Total Expense</Data></Cell><Cell ss:StyleID=\"Money\"><Data ss:Type=\"Number\">$totalExpense</Data></Cell></Row>\n")
                w.write("<Row><Cell><Data ss:Type=\"String\">Total Income</Data></Cell><Cell ss:StyleID=\"Money\"><Data ss:Type=\"Number\">$totalIncome</Data></Cell></Row>\n")
                w.write("<Row><Cell><Data ss:Type=\"String\">Net</Data></Cell><Cell ss:StyleID=\"Money\"><Data ss:Type=\"Number\">${totalIncome - totalExpense}</Data></Cell></Row>\n")
                w.write("<Row><Cell><Data ss:Type=\"String\">Transactions</Data></Cell><Cell><Data ss:Type=\"Number\">${sorted.size}</Data></Cell></Row>\n")

                w.write("<Row></Row>\n") // blank
                w.write("<Row ss:StyleID=\"Header\"><Cell><Data ss:Type=\"String\">Category</Data></Cell><Cell><Data ss:Type=\"String\">Amount (₹)</Data></Cell><Cell><Data ss:Type=\"String\">% of Total</Data></Cell></Row>\n")
                categoryMap.forEach { (cat, total) ->
                    val pct = if (totalExpense > 0) (total * 100 / totalExpense) else 0
                    w.write("<Row><Cell><Data ss:Type=\"String\">$cat</Data></Cell><Cell ss:StyleID=\"Money\"><Data ss:Type=\"Number\">$total</Data></Cell><Cell><Data ss:Type=\"String\">${pct}%</Data></Cell></Row>\n")
                }

                w.write("</Table>\n</Worksheet>\n")
                w.write("</Workbook>")
            }

            Log.d(TAG, "Excel exported: ${file.absolutePath} (${expenses.size} rows)")
            getShareableUri(context, file)
        } catch (e: Exception) {
            Log.e(TAG, "Excel export failed", e)
            null
        }
    }

    // ===== SHARING =====

    /**
     * Launch Android share sheet for the exported file.
     */
    fun shareFile(context: Context, uri: Uri, mimeType: String) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share Export"))
    }

    private fun getShareableUri(context: Context, file: File): Uri {
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.provider",
            file
        )
    }
}
