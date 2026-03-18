package com.finfree.app.data.notifications.workers

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.finfree.app.data.notifications.LocalNotificationHelper
import kotlinx.coroutines.flow.first

/**
 * DailyTipWorker — Sends a random daily financial tip at 8 PM.
 *
 * Tips are curated for Indian users and cover budgeting, saving,
 * investing basics, and smart spending habits.
 * Cycles through tips without repeating until all are shown.
 */
class DailyTipWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    companion object {
        private const val TAG = "DailyTip"
        private const val PREF_NAME = "finfree_daily_tips"
        private const val KEY_TIP_INDEX = "current_tip_index"

        private val TIPS = listOf(
            "💡 50-30-20 Rule: 50% needs, 30% wants, 20% savings. A simple budget that works!",
            "💰 Emergency fund should cover 3-6 months of expenses. Start with ₹1000!",
            "📊 Track every ₹10 spend. Small leaks sink big ships!",
            "🏦 SIP of ₹500/month in index funds can grow to ₹10L+ in 20 years",
            "💳 Credit card? Pay full balance every month. Minimum payment = trap!",
            "🎯 Write your financial goals down. Written goals are 42% more likely to be achieved",
            "🛍️ Wait 24 hours before any purchase over ₹1000. Impulse buying kills budgets",
            "📱 Delete shopping apps from your phone. Out of sight, out of mind!",
            "☕ That daily ₹150 coffee = ₹54,750/year. Small changes, big savings!",
            "🏠 Rent should be max 30% of your income. More than that? Time to rethink",
            "📈 Start investing at 25, not 35. The 10-year head start doubles your wealth",
            "🎁 Gift experiences, not things. Cheaper and more memorable!",
            "💊 Health insurance is NOT optional. One hospital stay can wipe out years of savings",
            "🔔 Set bill payment alerts. Late fees are literally throwing money away",
            "📝 Review subscriptions monthly. Cancel what you don't use actively",
            "🥗 Meal prep on Sundays. Save ₹3000-5000/month on food delivery!",
            "🚗 Public transport twice a week saves ₹2000+ monthly on fuel",
            "📚 Invest in yourself — a ₹500 book can change your earning potential forever",
            "🏷️ Use the 'cost per use' rule: ₹5000 jacket worn 100 times = ₹50/use. Worth it!",
            "💪 Financial freedom is not about how much you earn, it's about how much you keep",
            "🎯 Review your goals every month. Adjust, don't abandon!",
            "🏦 FD rates are below inflation. Your money loses value sitting in FD",
            "📊 Track your net worth monthly. What gets measured, gets managed",
            "💰 Every ₹100 saved today is worth ₹500+ in 20 years with compounding",
            "🛡️ Have a separate 'fun money' budget. Guilt-free spending keeps you sane!",
            "📱 Turn off one-click buying on all shopping apps",
            "💳 Keep utilization below 30% of credit limit for best credit score",
            "🤝 Split bills fairly with friends. Resentment over money ruins friendships",
            "📈 Diversify: Don't put all eggs in one basket. Mix FD, SIP, gold, PPF",
            "🎉 Celebrate small wins! Paid off a loan? Reached a goal? You earned it!"
        )
    }

    override suspend fun doWork(): Result {
        try {
            // Check user preferences
            val notificationPrefs = com.finfree.app.data.preferences.NotificationPreferences(applicationContext)
            val isEnabled = notificationPrefs.dailyTipEnabled.first()
            if (!isEnabled) {
                Log.d(TAG, "Daily tips are disabled in settings. Skipping.")
                return Result.success()
            }

            val prefs = applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            var tipIndex = prefs.getInt(KEY_TIP_INDEX, 0)

            val tip = TIPS[tipIndex % TIPS.size]

            LocalNotificationHelper.showNotification(
                context = applicationContext,
                channelId = LocalNotificationHelper.CHANNEL_TIPS,
                notificationId = 4000,
                title = "Daily Money Tip",
                body = tip,
                emoji = "💡"
            )

            // Advance to next tip
            prefs.edit().putInt(KEY_TIP_INDEX, (tipIndex + 1) % TIPS.size).apply()
            Log.d(TAG, "Sent tip #$tipIndex")
        } catch (e: Exception) {
            Log.e(TAG, "Daily tip failed", e)
        }
        return Result.success()
    }
}
