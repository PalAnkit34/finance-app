package com.finfree.app.data.strictmode

import android.app.*
import android.app.usage.UsageStats
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.util.Log
import android.view.WindowManager
import androidx.compose.ui.platform.ComposeView
import androidx.core.app.NotificationCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.finfree.app.R
import com.finfree.app.data.local.AppDatabase
import com.finfree.app.data.preferences.StrictModePreferences
import com.finfree.app.presentation.screens.budget.strictmode.StrictModeOverlayContent
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Foreground service that monitors foreground apps and shows a blocking overlay
 * when a payment app is opened while the user has exceeded their budget threshold.
 *
 * Uses:
 * - [UsageStatsManager] to detect foreground payment apps (polling every 3 seconds)
 * - [SYSTEM_ALERT_WINDOW] to display a full-screen blocker overlay
 * - Room DB queries to check budget vs spending
 * - DataStore for quick reads of strict mode state
 */
class StrictModeOverlayService : Service(), LifecycleOwner, SavedStateRegistryOwner {

    companion object {
        private const val TAG = "StrictModeService"
        private const val NOTIFICATION_ID = 9999
        private const val CHANNEL_ID = "strict_mode_channel"
        private const val POLL_INTERVAL_MS = 3000L
        private const val UNBLOCK_DURATION_MS = 5 * 60 * 1000L // 5 minutes

        /** Payment app package names to monitor. */
        private val PAYMENT_APPS = setOf(
            "com.google.android.apps.nbu.paisa.user", // GPay
            "com.phonepe.app",                         // PhonePe
            "net.one97.paytm",                         // Paytm
            "in.amazon.mShop.android.shopping",       // Amazon Pay
            "com.whatsapp",                            // WhatsApp Pay
            "com.cred.android",                        // CRED
        )

        fun start(context: Context) {
            val intent = Intent(context, StrictModeOverlayService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, StrictModeOverlayService::class.java))
        }
    }

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateRegistryController = SavedStateRegistryController.create(this)

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val savedStateRegistry: SavedStateRegistry get() = savedStateRegistryController.savedStateRegistry

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var pollingJob: Job? = null
    private var overlayView: ComposeView? = null
    private var isOverlayShowing = false

    private lateinit var windowManager: WindowManager
    private lateinit var strictModePrefs: StrictModePreferences
    private lateinit var database: AppDatabase

    override fun onCreate() {
        super.onCreate()
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.currentState = Lifecycle.State.CREATED

        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        strictModePrefs = StrictModePreferences(applicationContext)
        database = AppDatabase.getInstance(applicationContext)

        createNotificationChannel()
        startForeground(NOTIFICATION_ID, createNotification())
        lifecycleRegistry.currentState = Lifecycle.State.STARTED
        startMonitoring()
    }

    private fun startMonitoring() {
        pollingJob = serviceScope.launch {
            while (isActive) {
                try {
                    checkForegroundApp()
                } catch (e: Exception) {
                    Log.e(TAG, "Error checking foreground app", e)
                }
                delay(POLL_INTERVAL_MS)
            }
        }
    }

    private suspend fun checkForegroundApp() {
        val isEnabled = strictModePrefs.isEnabled.first()
        if (!isEnabled) {
            removeOverlay()
            return
        }

        // Check if currently in unblock window
        val unblockUntil = strictModePrefs.unblockUntil.first()
        if (unblockUntil > 0 && System.currentTimeMillis() < unblockUntil) {
            removeOverlay()
            return
        }

        // Check if a payment app is in foreground
        val foregroundApp = getForegroundApp()
        if (foregroundApp == null || foregroundApp !in PAYMENT_APPS) {
            removeOverlay()
            return
        }

        // Check budget threshold
        val budgetExceeded = isBudgetThresholdExceeded()
        if (budgetExceeded && !isOverlayShowing) {
            showOverlay()
        } else if (!budgetExceeded) {
            removeOverlay()
        }
    }

    private fun getForegroundApp(): String? {
        val usageStatsManager = getSystemService(USAGE_STATS_SERVICE) as? UsageStatsManager
            ?: return null

        val endTime = System.currentTimeMillis()
        val beginTime = endTime - 10_000 // last 10 seconds

        val usageStatsList = usageStatsManager.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY, beginTime, endTime
        )

        if (usageStatsList.isNullOrEmpty()) return null

        return usageStatsList
            .filter { it.lastTimeUsed > 0 }
            .maxByOrNull { it.lastTimeUsed }
            ?.packageName
    }

    private suspend fun isBudgetThresholdExceeded(): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val today = LocalDate.now()
                val currentMonth = today.format(DateTimeFormatter.ofPattern("yyyy-MM"))
                val monthStart = today.withDayOfMonth(1).format(DateTimeFormatter.ISO_DATE)
                val monthEnd = today.withDayOfMonth(today.lengthOfMonth()).format(DateTimeFormatter.ISO_DATE)

                val budgets = database.budgetDao().getBudgetsSync("current_user", currentMonth)
                val totalBudget = budgets.sumOf { it.amount }

                if (totalBudget <= 0) return@withContext false

                val totalSpent = database.expenseDao().getTotalSpent("current_user", monthStart, monthEnd) ?: 0
                val threshold = strictModePrefs.threshold.first()

                val spendPercent = (totalSpent.toFloat() / totalBudget * 100).toInt()
                spendPercent >= threshold
            } catch (e: Exception) {
                Log.e(TAG, "Error checking budget threshold", e)
                false
            }
        }
    }

    private fun showOverlay() {
        if (isOverlayShowing) return
        isOverlayShowing = true

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else
                @Suppress("DEPRECATION")
                WindowManager.LayoutParams.TYPE_SYSTEM_ALERT,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )

        // Make focusable so user can interact with "Use Life" button
        params.flags = params.flags and WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE.inv()

        overlayView = ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@StrictModeOverlayService)
            setViewTreeSavedStateRegistryOwner(this@StrictModeOverlayService)

            setContent {
                StrictModeOverlayContent(
                    onUseLife = {
                        serviceScope.launch {
                            val lives = strictModePrefs.livesRemaining.first()
                            if (lives > 0) {
                                strictModePrefs.useOneLife()
                                strictModePrefs.setUnblockUntil(System.currentTimeMillis() + UNBLOCK_DURATION_MS)

                                // Also update Room DB
                                withContext(Dispatchers.IO) {
                                    database.strictModeDao().useOneLife()
                                    database.strictModeDao().setUnblockUntil(
                                        until = System.currentTimeMillis() + UNBLOCK_DURATION_MS
                                    )
                                }

                                removeOverlay()
                            }
                        }
                    },
                    strictModePrefs = strictModePrefs,
                    database = database
                )
            }
        }

        try {
            windowManager.addView(overlayView, params)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to add overlay", e)
            isOverlayShowing = false
        }
    }

    private fun removeOverlay() {
        if (!isOverlayShowing) return
        overlayView?.let {
            try {
                windowManager.removeView(it)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to remove overlay", e)
            }
        }
        overlayView = null
        isOverlayShowing = false
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Strict Mode",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Budget guardian monitoring"
                setShowBadge(false)
            }
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager?.createNotificationChannel(channel)
        }
    }

    private fun createNotification(): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Budget Guardian Active")
            .setContentText("Monitoring spending to help you stay on track")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .build()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        lifecycleRegistry.currentState = Lifecycle.State.DESTROYED
        removeOverlay()
        pollingJob?.cancel()
        serviceScope.cancel()
        super.onDestroy()
    }
}
