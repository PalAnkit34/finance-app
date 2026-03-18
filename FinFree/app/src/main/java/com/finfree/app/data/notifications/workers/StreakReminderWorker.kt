package com.finfree.app.data.notifications.workers

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.finfree.app.data.local.AppDatabase
import com.finfree.app.data.notifications.LocalNotificationHelper
import com.google.firebase.auth.FirebaseAuth
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * StreakReminderWorker — Alerts users when they haven't logged any activity.
 *
 * Runs daily at 9:30 PM.
 * If no expense was logged today, sends a reminder to keep the streak alive.
 */
class StreakReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    companion object {
        private const val TAG = "StreakReminder"
    }

    override suspend fun doWork(): Result {
        try {
            val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return Result.success()
            val db = AppDatabase.getInstance(applicationContext)
            val today = LocalDate.now().format(DateTimeFormatter.ISO_DATE)

            // Check if user logged any expense today
            val todayTotal = db.expenseDao().getTotalSpent(userId, today, today) ?: 0

            if (todayTotal == 0) {
                // No expense logged today — send streak warning
                val messages = listOf(
                    Triple(
                        "Don't Break Your Streak!",
                        "You haven't logged any expenses today. A quick entry takes 10 seconds! 🔥",
                        "🔥"
                    ),
                    Triple(
                        "Quick Reminder",
                        "Log today's expenses before bed. Small habit, big results! 💪",
                        "⏰"
                    ),
                    Triple(
                        "Your Streak is Waiting!",
                        "Even ₹10 chai counts! Log it and keep your tracking streak alive 🔥",
                        "☕"
                    )
                )
                val (title, body, emoji) = messages.random()

                LocalNotificationHelper.showNotification(
                    context = applicationContext,
                    channelId = LocalNotificationHelper.CHANNEL_STREAK,
                    notificationId = 5000,
                    title = title,
                    body = body,
                    emoji = emoji
                )
                Log.d(TAG, "Sent streak reminder — no activity today")
            } else {
                Log.d(TAG, "User active today (₹$todayTotal spent). No reminder needed.")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Streak reminder failed", e)
        }
        return Result.success()
    }
}
