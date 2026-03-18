package com.finfree.app.data.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.finfree.app.MainActivity
import com.finfree.app.R

/**
 * LocalNotificationHelper — Creates and shows local notifications.
 *
 * Notification Channels:
 * - BILLS: Bill reminders (1 day before due)
 * - BUDGET: Budget alerts (50%, 80%, 100% thresholds)
 * - GOALS: Goal milestone celebrations
 * - DEBT: Debt due date reminders
 * - GENERAL: Daily tips, streak reminders
 */
object LocalNotificationHelper {

    // Channel IDs
    const val CHANNEL_BILLS = "finfree_bills"
    const val CHANNEL_BUDGET = "finfree_budget"
    const val CHANNEL_GOALS = "finfree_goals"
    const val CHANNEL_DEBT = "finfree_debt"
    const val CHANNEL_GENERAL = "finfree_general"
    const val CHANNEL_TIPS = "finfree_tips"
    const val CHANNEL_STREAK = "finfree_streak"
    const val CHANNEL_WEEKLY = "finfree_weekly"
    const val CHANNEL_ONBOARDING = "finfree_onboarding"

    /**
     * Create all notification channels (call on app startup).
     * Required for Android 8.0+ (API 26+).
     */
    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val manager = context.getSystemService(NotificationManager::class.java)

        val channels = listOf(
            NotificationChannel(CHANNEL_BILLS, "Bill Reminders", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Upcoming bill payments and due date reminders"
            },
            NotificationChannel(CHANNEL_BUDGET, "Budget Alerts", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Alerts when you approach or exceed budget limits"
            },
            NotificationChannel(CHANNEL_GOALS, "Goal Milestones", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "Celebrate your savings goal achievements"
            },
            NotificationChannel(CHANNEL_DEBT, "Debt Reminders", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Reminders for debt payment deadlines"
            },
            NotificationChannel(CHANNEL_GENERAL, "General", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "Daily tips and streak reminders"
            },
            NotificationChannel(CHANNEL_TIPS, "Money Tips", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "Daily financial tips and advice"
            },
            NotificationChannel(CHANNEL_STREAK, "Streak Alerts", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Reminders to keep your tracking streak alive"
            },
            NotificationChannel(CHANNEL_WEEKLY, "Weekly Summaries", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "Weekly and monthly spending summaries"
            },
            NotificationChannel(CHANNEL_ONBOARDING, "Getting Started", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "Tips to help you get the most out of FinFree"
            }
        )

        channels.forEach { manager.createNotificationChannel(it) }
    }

    /**
     * Show a local notification.
     */
    fun showNotification(
        context: Context,
        channelId: String,
        notificationId: Int,
        title: String,
        body: String,
        emoji: String = "💰"
    ) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, notificationId, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("$emoji $title")
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(
                if (channelId in listOf(CHANNEL_BILLS, CHANNEL_BUDGET, CHANNEL_DEBT))
                    NotificationCompat.PRIORITY_HIGH
                else NotificationCompat.PRIORITY_DEFAULT
            )
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val manager = context.getSystemService(NotificationManager::class.java)
        manager.notify(notificationId, notification)
    }
}
