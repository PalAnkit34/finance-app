package com.finfree.app.data.notifications

import android.content.Context
import android.util.Log
import androidx.work.*
import com.finfree.app.data.notifications.workers.DebtDueWorker
import com.finfree.app.data.notifications.workers.OnboardingDripWorker
import com.finfree.app.data.notifications.workers.DailyTipWorker
import com.finfree.app.data.notifications.workers.StreakReminderWorker
import com.finfree.app.data.notifications.workers.WeeklySummaryWorker
import com.finfree.app.data.notifications.workers.MonthEndSummaryWorker
import com.finfree.app.data.notifications.workers.FeatureDiscoveryWorker
import java.util.Calendar
import java.util.concurrent.TimeUnit

/**
 * NotificationScheduler — Schedules all notification workers via WorkManager.
 *
 * Schedule:
 * - DebtDueWorker:           Daily at 10:00 AM
 * - OnboardingDripWorker:    Daily at 10:00 AM (first 7 days only)
 * - DailyTipWorker:          Daily at 8:00 PM
 * - StreakReminderWorker:     Daily at 9:30 PM
 * - WeeklySummaryWorker:     Daily at 7:00 PM (triggers only on Sundays)
 * - MonthEndSummaryWorker:   Daily at 8:00 PM (triggers only on 28th)
 * - FeatureDiscoveryWorker:  Daily at 12:00 PM (triggers every 3 days)
 *
 * All workers use ExistingPeriodicWorkPolicy.KEEP to avoid duplicates.
 */
object NotificationScheduler {

    private const val TAG = "NotificationScheduler"

    // Work names for existing workers
    private const val DEBT_WORK_NAME = "finfree_debt_due"

    // Work names for new engagement workers
    private const val ONBOARDING_WORK_NAME = "finfree_onboarding_drip"
    private const val DAILY_TIP_WORK_NAME = "finfree_daily_tip"
    private const val STREAK_WORK_NAME = "finfree_streak_reminder"
    private const val WEEKLY_WORK_NAME = "finfree_weekly_summary"
    private const val MONTH_END_WORK_NAME = "finfree_month_end_summary"
    private const val FEATURE_WORK_NAME = "finfree_feature_discovery"

    /**
     * Schedule all notification workers.
     * Call once on app startup (FinFreeApplication.onCreate).
     */
    fun scheduleAll(context: Context) {
        Log.d(TAG, "Scheduling all notification workers...")

        // === EXISTING WORKERS ===
        scheduleDebtDue(context)

        // === ENGAGEMENT WORKERS ===
        scheduleOnboardingDrip(context)
        scheduleDailyTip(context)
        scheduleStreakReminder(context)
        scheduleWeeklySummary(context)
        scheduleMonthEndSummary(context)
        scheduleFeatureDiscovery(context)

        Log.d(TAG, "All workers scheduled (7 total)")
    }

    /**
     * Cancel all scheduled notification workers.
     */
    fun cancelAll(context: Context) {
        val workManager = WorkManager.getInstance(context)
        workManager.cancelUniqueWork(DEBT_WORK_NAME)
        workManager.cancelUniqueWork(ONBOARDING_WORK_NAME)
        workManager.cancelUniqueWork(DAILY_TIP_WORK_NAME)
        workManager.cancelUniqueWork(STREAK_WORK_NAME)
        workManager.cancelUniqueWork(WEEKLY_WORK_NAME)
        workManager.cancelUniqueWork(MONTH_END_WORK_NAME)
        workManager.cancelUniqueWork(FEATURE_WORK_NAME)
        Log.d(TAG, "All workers cancelled")
    }

    // ===== EXISTING WORKERS =====

    private fun scheduleDebtDue(context: Context) {
        val request = PeriodicWorkRequestBuilder<DebtDueWorker>(
            1, TimeUnit.DAYS
        )
            .setInitialDelay(calculateDelay(10, 0), TimeUnit.MILLISECONDS)
            .setConstraints(
                Constraints.Builder()
                    .setRequiresBatteryNotLow(true)
                    .build()
            )
            .addTag("debt_due")
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            DEBT_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    // ===== NEW ENGAGEMENT WORKERS =====

    private fun scheduleOnboardingDrip(context: Context) {
        val request = PeriodicWorkRequestBuilder<OnboardingDripWorker>(
            1, TimeUnit.DAYS
        )
            .setInitialDelay(calculateDelay(10, 0), TimeUnit.MILLISECONDS)
            .setConstraints(
                Constraints.Builder()
                    .setRequiresBatteryNotLow(true)
                    .build()
            )
            .addTag("onboarding_drip")
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            ONBOARDING_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    private fun scheduleDailyTip(context: Context) {
        val request = PeriodicWorkRequestBuilder<DailyTipWorker>(
            1, TimeUnit.DAYS
        )
            .setInitialDelay(calculateDelay(20, 0), TimeUnit.MILLISECONDS)
            .setConstraints(
                Constraints.Builder()
                    .setRequiresBatteryNotLow(true)
                    .build()
            )
            .addTag("daily_tip")
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            DAILY_TIP_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    private fun scheduleStreakReminder(context: Context) {
        val request = PeriodicWorkRequestBuilder<StreakReminderWorker>(
            1, TimeUnit.DAYS
        )
            .setInitialDelay(calculateDelay(21, 30), TimeUnit.MILLISECONDS)
            .setConstraints(
                Constraints.Builder()
                    .setRequiresBatteryNotLow(true)
                    .build()
            )
            .addTag("streak_reminder")
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            STREAK_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    private fun scheduleWeeklySummary(context: Context) {
        val request = PeriodicWorkRequestBuilder<WeeklySummaryWorker>(
            1, TimeUnit.DAYS
        )
            .setInitialDelay(calculateDelay(19, 0), TimeUnit.MILLISECONDS)
            .setConstraints(
                Constraints.Builder()
                    .setRequiresBatteryNotLow(true)
                    .build()
            )
            .addTag("weekly_summary")
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WEEKLY_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    private fun scheduleMonthEndSummary(context: Context) {
        val request = PeriodicWorkRequestBuilder<MonthEndSummaryWorker>(
            1, TimeUnit.DAYS
        )
            .setInitialDelay(calculateDelay(20, 0), TimeUnit.MILLISECONDS)
            .setConstraints(
                Constraints.Builder()
                    .setRequiresBatteryNotLow(true)
                    .build()
            )
            .addTag("month_end_summary")
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            MONTH_END_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    private fun scheduleFeatureDiscovery(context: Context) {
        val request = PeriodicWorkRequestBuilder<FeatureDiscoveryWorker>(
            1, TimeUnit.DAYS
        )
            .setInitialDelay(calculateDelay(12, 0), TimeUnit.MILLISECONDS)
            .setConstraints(
                Constraints.Builder()
                    .setRequiresBatteryNotLow(true)
                    .build()
            )
            .addTag("feature_discovery")
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            FEATURE_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    // ===== UTILITY =====

    /**
     * Calculate delay in ms from now to the next occurrence of [hour]:[minute].
     * If the target time has already passed today, schedule for tomorrow.
     */
    private fun calculateDelay(hour: Int, minute: Int): Long {
        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        // If target time already passed today, schedule for tomorrow
        if (target.before(now)) {
            target.add(Calendar.DAY_OF_YEAR, 1)
        }

        return target.timeInMillis - now.timeInMillis
    }
}
