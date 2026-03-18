package com.finfree.app.data.notifications.workers

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.finfree.app.data.local.AppDatabase
import com.finfree.app.data.notifications.LocalNotificationHelper
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit



/**
 * DebtDueWorker — Checks for upcoming debt payments and sends reminders.
 *
 * Runs daily at 10 AM via WorkManager.
 * Notifies for debts due today, tomorrow, in 3 days, or overdue.
 */
class DebtDueWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    companion object {
        const val TAG = "DebtDueWorker"
    }

    override suspend fun doWork(): Result {
        return try {
            Log.d(TAG, "Checking for debt due dates...")

            val db = AppDatabase.getInstance(applicationContext)
            val debtDao = db.debtDao()

            val today = LocalDate.now()
            val debts = debtDao.getActiveDebtsSync()

            var notifId = 4000
            for (debt in debts) {
                if (debt.dueDate.isBlank()) continue

                val dueDate = try {
                    LocalDate.parse(debt.dueDate, DateTimeFormatter.ISO_LOCAL_DATE)
                } catch (e: Exception) { continue }

                val daysUntilDue = ChronoUnit.DAYS.between(today, dueDate)

                when {
                    daysUntilDue < 0L -> {
                        LocalNotificationHelper.showNotification(
                            applicationContext,
                            LocalNotificationHelper.CHANNEL_DEBT,
                            notifId++,
                            "Overdue Payment! 🚨",
                            "${debt.emoji} ${debt.name} — ₹${debt.emi} was due ${-daysUntilDue} days ago!",
                            "🚨"
                        )
                    }
                    daysUntilDue == 0L -> {
                        LocalNotificationHelper.showNotification(
                            applicationContext,
                            LocalNotificationHelper.CHANNEL_DEBT,
                            notifId++,
                            "Payment Due Today! ⚠️",
                            "${debt.emoji} ${debt.name} — ₹${debt.emi} EMI is due today.",
                            "⚠️"
                        )
                    }
                    daysUntilDue == 1L -> {
                        LocalNotificationHelper.showNotification(
                            applicationContext,
                            LocalNotificationHelper.CHANNEL_DEBT,
                            notifId++,
                            "Payment Due Tomorrow",
                            "${debt.emoji} ${debt.name} — ₹${debt.emi} EMI due tomorrow.",
                            "📋"
                        )
                    }
                    daysUntilDue == 3L -> {
                        LocalNotificationHelper.showNotification(
                            applicationContext,
                            LocalNotificationHelper.CHANNEL_DEBT,
                            notifId++,
                            "Payment in 3 Days",
                            "${debt.emoji} ${debt.name} — ₹${debt.emi} EMI due in 3 days.",
                            "💳"
                        )
                    }
                }
            }

            Log.d(TAG, "Debt due check complete")
            Result.success()
        } catch (e: Exception) {
            Log.e(TAG, "Debt due check failed", e)
            Result.retry()
        }
    }
}
