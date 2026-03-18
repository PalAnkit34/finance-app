package com.finfree.app.data.notifications.workers

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.finfree.app.data.local.AppDatabase
import com.finfree.app.data.notifications.LocalNotificationHelper

/**
 * OnboardingDripWorker — Sends daily onboarding tips for the first 7 days.
 *
 * Runs daily. Checks days since first launch (stored in SharedPreferences).
 * Each day sends a different tip guiding the user to discover key features.
 */
class OnboardingDripWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    companion object {
        private const val TAG = "OnboardingDrip"
        private const val PREF_NAME = "finfree_onboarding"
        private const val KEY_FIRST_LAUNCH = "first_launch_time"
        private const val KEY_LAST_DAY_SENT = "last_day_sent"
    }

    override suspend fun doWork(): Result {
        try {
            val prefs = applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val firstLaunch = prefs.getLong(KEY_FIRST_LAUNCH, 0L)

            if (firstLaunch == 0L) {
                // First time — record launch time
                prefs.edit().putLong(KEY_FIRST_LAUNCH, System.currentTimeMillis()).apply()
                return Result.success()
            }

            val daysSinceLaunch = ((System.currentTimeMillis() - firstLaunch) / (24 * 60 * 60 * 1000)).toInt()
            val lastDaySent = prefs.getInt(KEY_LAST_DAY_SENT, -1)

            // Only send for days 1-7, and only once per day
            if (daysSinceLaunch in 1..7 && daysSinceLaunch != lastDaySent) {
                val (title, body, emoji) = getDripMessage(daysSinceLaunch)

                LocalNotificationHelper.showNotification(
                    context = applicationContext,
                    channelId = LocalNotificationHelper.CHANNEL_ONBOARDING,
                    notificationId = 3000 + daysSinceLaunch,
                    title = title,
                    body = body,
                    emoji = emoji
                )

                prefs.edit().putInt(KEY_LAST_DAY_SENT, daysSinceLaunch).apply()
                Log.d(TAG, "Sent Day $daysSinceLaunch drip notification")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Drip notification failed", e)
        }
        return Result.success()
    }

    private fun getDripMessage(day: Int): Triple<String, String, String> = when (day) {
        1 -> Triple(
            "Set Your First Budget",
            "Control your spending by setting a monthly budget. It takes just 30 seconds!",
            "📊"
        )
        2 -> Triple(
            "Create a Savings Goal",
            "What are you saving for? Vacation, phone, emergency fund? Set a goal and track progress!",
            "🎯"
        )
        3 -> Triple(
            "Enable Auto Tracking",
            "Let FinFree read your bank SMS to auto-detect expenses. No manual entry needed!",
            "🏦"
        )
        4 -> Triple(
            "Try the AI Coach",
            "Ask our AI for personalized money tips based on YOUR spending patterns",
            "🤖"
        )
        5 -> Triple(
            "Check Your Credit Score",
            "See where you stand financially. Knowledge is power!",
            "📈"
        )
        6 -> Triple(
            "Join a Savings Challenge",
            "Compete with others to save more! Try the 30-day no-spend challenge",
            "🏆"
        )
        7 -> Triple(
            "Your First Week Summary",
            "You've been on FinFree for 7 days! Open the app to see your weekly insights",
            "📋"
        )
        else -> Triple("Welcome!", "Open FinFree to start your financial journey", "👋")
    }
}
