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
 * FeatureDiscoveryWorker — Suggests features the user hasn't tried yet.
 *
 * Runs every 3 days. Checks which features the user has used
 * (based on data in Room DB) and suggests untried features.
 * Only sends max 1 notification per run.
 */
class FeatureDiscoveryWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    companion object {
        private const val TAG = "FeatureDiscovery"
        private const val PREF_NAME = "finfree_feature_discovery"
        private const val KEY_LAST_FEATURE = "last_suggested_feature"
        private const val KEY_LAST_RUN_DAY = "last_run_day"
    }

    override suspend fun doWork(): Result {
        try {
            val prefs = applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val today = LocalDate.now().toEpochDay()
            val lastRunDay = prefs.getLong(KEY_LAST_RUN_DAY, 0L)

            // Only run every 3 days
            if (today - lastRunDay < 3) {
                return Result.success()
            }

            val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return Result.success()
            val db = AppDatabase.getInstance(applicationContext)

            val monthStart = LocalDate.now().withDayOfMonth(1).format(DateTimeFormatter.ISO_DATE)
            val monthEnd = LocalDate.now().format(DateTimeFormatter.ISO_DATE)
            val currentMonth = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"))

            // Check what features the user has used
            val hasExpenses = (db.expenseDao().getTotalSpent(userId, monthStart, monthEnd) ?: 0) > 0

            // Build list of suggestions for unused features
            val suggestions = mutableListOf<Triple<String, String, String>>()

            if (!hasExpenses) {
                suggestions.add(Triple(
                    "Start Tracking! 📝",
                    "Log your first expense today. It takes just 10 seconds!",
                    "expenses"
                ))
            }
            if (hasExpenses) {
                // User is active — suggest advanced features
                suggestions.addAll(listOf(
                    Triple(
                        "Meet Your AI Coach 🤖",
                        "Get personalized money advice based on YOUR spending patterns",
                        "ai_coach"
                    ),
                    Triple(
                        "Challenge Yourself! 🏆",
                        "Join a savings challenge and compete with others!",
                        "challenges"
                    ),
                    Triple(
                        "Track Your Debts 💳",
                        "Keep track of money you've lent or borrowed from friends",
                        "debt"
                    ),
                    Triple(
                        "Check Credit Score 📈",
                        "See where you stand financially. Knowledge is power!",
                        "credit"
                    ),
                    Triple(
                        "Export Your Data 📤",
                        "Download your financial data as CSV or PDF for records",
                        "export"
                    )
                ))
            }

            if (suggestions.isNotEmpty()) {
                // Avoid repeating the same suggestion
                val lastFeature = prefs.getString(KEY_LAST_FEATURE, "")
                val suggestion = suggestions.firstOrNull { it.third != lastFeature } ?: suggestions.first()

                LocalNotificationHelper.showNotification(
                    context = applicationContext,
                    channelId = LocalNotificationHelper.CHANNEL_GENERAL,
                    notificationId = 8000,
                    title = suggestion.first,
                    body = suggestion.second,
                    emoji = "🔍"
                )

                prefs.edit()
                    .putString(KEY_LAST_FEATURE, suggestion.third)
                    .putLong(KEY_LAST_RUN_DAY, today)
                    .apply()

                Log.d(TAG, "Suggested feature: ${suggestion.third}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Feature discovery failed", e)
        }
        return Result.success()
    }
}
