package com.finfree.app.data.notifications

import android.util.Log
import com.onesignal.OneSignal

/**
 * OneSignal push notification helper for FinFree.
 *
 * Notification types supported:
 * - Bill reminders (1 day before due)
 * - Budget alerts (80%/100% thresholds)
 * - Goal milestones (25%, 50%, 75%, 100%)
 * - Daily money tips
 * - Streak reminders (no activity for 24h)
 */
object NotificationHelper {

    private const val TAG = "FinFreeNotifications"

    /**
     * Set the external user ID after login (links push to user).
     * Call after Firebase Auth login.
     */
    fun login(userId: String) {
        try {
            OneSignal.login(userId)
            Log.d(TAG, "OneSignal login: $userId")
        } catch (e: Exception) {
            Log.e(TAG, "OneSignal login failed", e)
        }
    }

    /**
     * Clear user ID on logout.
     */
    fun logout() {
        try {
            OneSignal.logout()
            Log.d(TAG, "OneSignal logout")
        } catch (e: Exception) {
            Log.e(TAG, "OneSignal logout failed", e)
        }
    }

    /**
     * Tag user with data for targeted notifications.
     */
    fun setTag(key: String, value: String) {
        try {
            OneSignal.User.addTag(key, value)
            Log.d(TAG, "Tag set: $key=$value")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to set tag", e)
        }
    }

    /**
     * Set multiple tags at once.
     */
    fun setTags(tags: Map<String, String>) {
        try {
            OneSignal.User.addTags(tags)
            Log.d(TAG, "Tags set: $tags")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to set tags", e)
        }
    }

    /**
     * Tags for smart notification targeting.
     */
    fun setUserProfile(
        incomeRange: String? = null,
        language: String = "en",
        hasGoals: Boolean = false,
        streakDays: Int = 0
    ) {
        val tags = mutableMapOf<String, String>()
        incomeRange?.let { tags["income_range"] = it }
        tags["language"] = language
        tags["has_goals"] = hasGoals.toString()
        tags["streak_days"] = streakDays.toString()
        setTags(tags)
    }

    /**
     * Add email subscription for email notifications.
     */
    fun setEmail(email: String) {
        try {
            OneSignal.User.addEmail(email)
            Log.d(TAG, "Email set: $email")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to set email", e)
        }
    }

    /**
     * Add SMS subscription for SMS notifications.
     */
    fun setSmsNumber(smsNumber: String) {
        try {
            OneSignal.User.addSms(smsNumber)
            Log.d(TAG, "SMS set: $smsNumber")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to set SMS", e)
        }
    }
}
