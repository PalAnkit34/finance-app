package com.finfree.app.data.notifications.workers

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.finfree.app.data.local.AppDatabase
import com.finfree.app.data.notifications.LocalNotificationHelper
import com.finfree.app.presentation.components.formatAmount
import com.google.firebase.auth.FirebaseAuth
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters

/**
 * WeeklySummaryWorker — Sends a weekly spending summary every Sunday at 7 PM.
 *
 * Summarizes: total spent this week, number of transactions, top category.
 */
class WeeklySummaryWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    companion object {
        private const val TAG = "WeeklySummary"
    }

    override suspend fun doWork(): Result {
        try {
            // Only run on Sundays
            if (LocalDate.now().dayOfWeek != DayOfWeek.SUNDAY) {
                return Result.success()
            }

            val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return Result.success()
            val db = AppDatabase.getInstance(applicationContext)

            val today = LocalDate.now()
            val weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            val startDate = weekStart.format(DateTimeFormatter.ISO_DATE)
            val endDate = today.format(DateTimeFormatter.ISO_DATE)

            val totalSpent = db.expenseDao().getTotalSpent(userId, startDate, endDate) ?: 0
            val categorySpending = db.expenseDao().getSpendingByCategory(userId, startDate, endDate)
            val topCategory = categorySpending.maxByOrNull { it.total }

            val body = if (totalSpent > 0) {
                val topLine = topCategory?.let { " Top: ${it.category} (₹${formatAmount(it.total)})" } ?: ""
                "This week you spent ₹${formatAmount(totalSpent)}.$topLine Keep tracking! 📊"
            } else {
                "No expenses logged this week. Start fresh tomorrow! 💪"
            }

            LocalNotificationHelper.showNotification(
                context = applicationContext,
                channelId = LocalNotificationHelper.CHANNEL_WEEKLY,
                notificationId = 6000,
                title = "Weekly Summary",
                body = body,
                emoji = "📋"
            )
            Log.d(TAG, "Weekly summary sent: ₹$totalSpent")
        } catch (e: Exception) {
            Log.e(TAG, "Weekly summary failed", e)
        }
        return Result.success()
    }
}
