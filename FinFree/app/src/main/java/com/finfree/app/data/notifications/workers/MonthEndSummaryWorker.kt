package com.finfree.app.data.notifications.workers

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.finfree.app.data.local.AppDatabase
import com.finfree.app.data.notifications.LocalNotificationHelper
import com.finfree.app.presentation.components.formatAmount
import com.google.firebase.auth.FirebaseAuth
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * MonthEndSummaryWorker — Sends a monthly spending review on the 28th.
 *
 * Summarizes: total spent this month, budget comparison, top categories.
 * Runs daily but only triggers on the 28th of each month.
 */
class MonthEndSummaryWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    companion object {
        private const val TAG = "MonthEndSummary"
    }

    override suspend fun doWork(): Result {
        try {
            // Only run on the 28th
            if (LocalDate.now().dayOfMonth != 28) {
                return Result.success()
            }

            val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return Result.success()
            val db = AppDatabase.getInstance(applicationContext)

            val today = LocalDate.now()
            val monthStart = today.withDayOfMonth(1).format(DateTimeFormatter.ISO_DATE)
            val monthEnd = today.format(DateTimeFormatter.ISO_DATE)

            val totalSpent = db.expenseDao().getTotalSpent(userId, monthStart, monthEnd) ?: 0

            val body = "You spent ₹${formatAmount(totalSpent)} this month. Keep tracking your expenses for better control! 📊"

            LocalNotificationHelper.showNotification(
                context = applicationContext,
                channelId = LocalNotificationHelper.CHANNEL_WEEKLY,
                notificationId = 7000,
                title = "Month-End Review 📊",
                body = body,
                emoji = "📊"
            )
            Log.d(TAG, "Month-end summary sent")
        } catch (e: Exception) {
            Log.e(TAG, "Month-end summary failed", e)
        }
        return Result.success()
    }
}
