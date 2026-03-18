package com.finfree.app

import android.app.Application
import android.content.Intent
import android.util.Log
import com.finfree.app.data.notifications.EngagementTracker
import com.finfree.app.data.notifications.LocalNotificationHelper
import com.finfree.app.data.notifications.NotificationHelper
import com.finfree.app.data.notifications.NotificationScheduler
import com.onesignal.OneSignal
import com.onesignal.debug.LogLevel
import com.onesignal.notifications.INotificationClickEvent
import com.onesignal.notifications.INotificationClickListener
import com.onesignal.inAppMessages.IInAppMessageClickEvent
import com.onesignal.inAppMessages.IInAppMessageClickListener
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// OneSignal App ID from dashboard
const val ONESIGNAL_APP_ID = "d25e4bd6-0216-4fa3-b490-6af30a6eff57"

@HiltAndroidApp
class FinFreeApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        // === FIX: Catch Firebase Auth SMS User Consent NPE (firebase-auth:23.1.0 known bug) ===
        // The crash occurs in com.google.android.gms.internal.firebase-auth-api.zzaew.zza
        // when SMS_RETRIEVED broadcast has a null message body. This handler catches ONLY that
        // specific NPE and logs it, letting all other crashes pass through normally.
        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            val isFirebaseAuthSmsBug = throwable is RuntimeException &&
                throwable.message?.contains("SMS_RETRIEVED") == true &&
                throwable.cause is NullPointerException &&
                throwable.cause?.stackTrace?.any {
                    it.className.contains("firebase-auth-api") ||
                    it.className.contains("zzaew") ||
                    it.className.contains("zzafa")
                } == true

            if (isFirebaseAuthSmsBug) {
                Log.w("FinFree", "Caught known Firebase Auth SMS NPE (harmless), suppressing crash", throwable)
            } else {
                defaultHandler?.uncaughtException(thread, throwable)
            }
        }

        // OneSignal Verbose Logging (remove in production)
        OneSignal.Debug.logLevel = LogLevel.VERBOSE

        // OneSignal Initialization
        OneSignal.initWithContext(this, ONESIGNAL_APP_ID)

        // Request push notification permission
        CoroutineScope(Dispatchers.IO).launch {
            OneSignal.Notifications.requestPermission(false)
        }

        // Create local notification channels
        LocalNotificationHelper.createChannels(this)

        // Schedule all WorkManager notification workers (10 total)
        NotificationScheduler.scheduleAll(this)

        // Set up notification click + in-app message handlers
        setupNotificationHandlers()

        // Update user engagement tags on each app open
        updateUserTags()

        // Track app opened event for engagement
        EngagementTracker.trackAppOpened()
    }

    /**
     * Set up push notification click handler and in-app message click handler.
     * Deep links notification taps to the correct screen.
     */
    private fun setupNotificationHandlers() {
        // Push notification click → deep link to screen
        OneSignal.Notifications.addClickListener(object : INotificationClickListener {
            override fun onClick(event: INotificationClickEvent) {
                val data = event.notification.additionalData
                val screen = data?.optString("screen", "") ?: ""
                Log.d("OneSignal", "Notification clicked → screen=$screen, data=$data")

                if (screen.isNotEmpty()) {
                    // Launch MainActivity with deep link intent
                    val intent = Intent(this@FinFreeApplication, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                        putExtra("deep_link_screen", screen)
                    }
                    startActivity(intent)
                }
            }
        })

        // In-app message click handler
        OneSignal.InAppMessages.addClickListener(object : IInAppMessageClickListener {
            override fun onClick(event: IInAppMessageClickEvent) {
                val actionId = event.result.actionId
                Log.d("OneSignal", "In-app message clicked → actionId=$actionId")

                if (!actionId.isNullOrEmpty()) {
                    val intent = Intent(this@FinFreeApplication, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                        putExtra("deep_link_screen", actionId)
                    }
                    startActivity(intent)
                }
            }
        })
    }

    /**
     * Update OneSignal tags for smart notification targeting.
     * Tracks: last active time, Firebase user link, app version.
     */
    private fun updateUserTags() {
        try {
            val user = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
            if (user != null) {
                // Link Firebase user to OneSignal
                NotificationHelper.login(user.uid)

                // Set last active timestamp for re-engagement tracking
                NotificationHelper.setTag("last_active", System.currentTimeMillis().toString())
                NotificationHelper.setTag("app_version", "1.0.0")

                // Set email/phone if available
                user.email?.let { NotificationHelper.setEmail(it) }
                user.phoneNumber?.let { NotificationHelper.setSmsNumber(it) }
            }
        } catch (e: Exception) {
            // Silent fail — non-critical
        }
    }
}
