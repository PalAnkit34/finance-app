package com.finfree.app.data.sms

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import com.finfree.app.data.local.dao.AccountDao
import com.finfree.app.data.notifications.LocalNotificationHelper
import com.finfree.app.data.repository.TransactionRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * BankNotificationListener — Intercepts incoming notifications to detect
 * bank SMS messages and auto-log transactions.
 *
 * HOW IT WORKS:
 * 1. Android's NotificationListenerService receives ALL posted notifications.
 * 2. We check if the notification is from an SMS app OR a banking app.
 * 3. If it's from an unknown package, we still try to parse the message
 *    if the content looks like a bank SMS (contains keywords like debited/credited/Rs).
 * 4. Matched messages are parsed by [BankSmsParser] for regex extraction.
 * 5. Parsed transactions are saved to Room and the balance is updated.
 *
 * PERMISSIONS REQUIRED:
 * - The user must enable this service in:
 *   Settings → Notifications → Notification access → FinFree → ON
 * - No READ_SMS permission needed.
 */
@AndroidEntryPoint
class BankNotificationListener : NotificationListenerService() {

    @Inject lateinit var transactionRepository: TransactionRepository
    @Inject lateinit var accountDao: AccountDao
    @Inject lateinit var bankPreferences: BankPreferences // Kept for legacy compatibility if needed

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    companion object {
        private const val TAG = "BankNotifListener"

        /**
         * Package names of SMS/messaging apps across all major Indian phone OEMs.
         */
        private val SMS_PACKAGES = setOf(
            // Google
            "com.google.android.apps.messaging",
            // Samsung
            "com.samsung.android.messaging",
            // AOSP / Generic
            "com.android.mms",
            "com.android.messaging",
            // OnePlus / Oppo / Realme (ColorOS / OxygenOS)
            "com.oneplus.mms",
            "com.oppo.mms",
            "com.coloros.mms",
            // Xiaomi / Redmi / POCO (MIUI / HyperOS)
            "com.xiaomi.mms",
            "com.miui.mms",
            "com.xiaomi.midrop",
            // Vivo / iQOO (FuntouchOS / OriginOS)
            "com.vivo.mms",
            "com.iqoo.mms",
            "com.bbk.mms",
            // Motorola / Lenovo
            "com.motorola.mms",
            // Nokia / HMD
            "com.hmd.mms",
            // Nothing
            "com.nothing.mms",
            // Qualcomm AOSP
            "org.codeaurora.sms",
            // Truecaller (many Indians use as default SMS)
            "com.truecaller",
            // Microsoft SMS Organizer (popular in India)
            "com.microsoft.android.smsorganizer",
            // Pulse / QKSMS / Signal with SMS
            "xyz.klinker.messenger",
            "com.moez.QKSMS",
            "org.thoughtcrime.securesms",
        )

        /**
         * Package names of major Indian banking apps.
         * These apps also send transaction notifications directly.
         */
        private val BANK_APP_PACKAGES = setOf(
            // SBI
            "com.sbi.lotusintouch", "com.sbi.SBIFreedomPlus",
            // HDFC
            "com.snapwork.hdfc", "com.hdfc.retail",
            // ICICI
            "com.csam.icici.bank.imobile", "com.icicibank.pockets",
            // Axis
            "com.axis.mobile",
            // Kotak
            "com.msf.koenig.kotak811",
            // PNB
            "com.fss.pnbpsp",
            // BOB
            "com.bankofbaroda.mconnect",
            // IndusInd
            "com.indusind.mobilebanking",
            // Yes Bank
            "com.yesbank",
            // IDFC
            "com.idfcfirstbank.optimus",
            // Canara
            "com.canaaboroda.mobilebanking",
            // Union
            "com.UBI.uplmobile",
            // Paytm Payments Bank
            "net.one97.paytm",
            // PhonePe / GPay (UPI notifications)
            "com.phonepe.app",
            "com.google.android.apps.nbu.paisa.user",
        )

        /**
         * Keywords that strongly indicate a bank SMS.
         * Used as fallback when the notification comes from an unknown package.
         */
        private val BANK_SMS_KEYWORDS = listOf(
            "debited", "credited", "withdrawn", "deposited",
            "transaction", "txn", "a/c", "acct",
            "rs.", "rs ", "inr", "₹",
            "avl bal", "available balance", "avail bal",
            "upi", "neft", "imps", "rtgs", "atm",
        )

        /** Packages to always skip (system/non-financial). */
        private val SKIP_PACKAGES = setOf(
            "com.finfree.app",          // Self
            "com.whatsapp",
            "com.whatsapp.w4b",
            "com.instagram.android",
            "com.facebook.orca",
            "com.snapchat.android",
            "com.spotify.music",
            "com.twitter.android",
            "com.google.android.youtube",
            "com.android.systemui",
            "android",
        )
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        sbn ?: return

        val packageName = sbn.packageName ?: return

        // Skip self and known non-financial apps
        if (packageName in SKIP_PACKAGES) return

        // Extract notification content
        val extras = sbn.notification?.extras ?: return
        val title = extras.getString(Notification.EXTRA_TITLE) ?: ""
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: ""
        val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString() ?: ""
        val subText = extras.getString(Notification.EXTRA_SUB_TEXT) ?: ""
        val senderAddress = extras.getString("android.senderAddress") ?: ""

        val messageContent = bigText.ifBlank { text }
        if (messageContent.isBlank()) return

        // Determine source type
        val isFromSmsApp = packageName in SMS_PACKAGES
        val isFromBankApp = packageName in BANK_APP_PACKAGES
        val looksLikeBankSms = if (!isFromSmsApp && !isFromBankApp) {
            looksLikeBankMessage(messageContent)
        } else false

        // Must be from SMS app, bank app, or look like a bank message
        if (!isFromSmsApp && !isFromBankApp && !looksLikeBankSms) return

        val senderInfo = listOf(title, subText, senderAddress)
            .filter { it.isNotBlank() }
            .joinToString(" ")

        val sourceType = when {
            isFromBankApp -> "BANK_APP"
            isFromSmsApp -> "SMS_APP"
            else -> "FALLBACK"
        }

        Log.d(TAG, "📩 [$sourceType] pkg=$packageName | sender=$senderInfo | msg=${messageContent.take(100)}")

        serviceScope.launch {
            processMessage(senderInfo, messageContent, packageName, isFromBankApp)
        }
    }

    /**
     * Checks if text content looks like a bank SMS using keyword matching.
     */
    private fun looksLikeBankMessage(text: String): Boolean {
        val lower = text.lowercase()
        // Must match at least 2 keywords to reduce false positives
        val matchCount = BANK_SMS_KEYWORDS.count { lower.contains(it) }
        return matchCount >= 2
    }

    /**
     * Processes the notification message:
     * 1. Gets the user's auto-tracking accounts from Room.
     * 2. Checks if the sender info matches any of the tracking accounts.
     * 3. Parses the message using BankSmsParser.
     * 4. Saves the transaction and updates the account balance.
     */
    private suspend fun processMessage(
        senderInfo: String,
        messageContent: String,
        packageName: String,
        isFromBankApp: Boolean
    ) {
        val trackingAccounts = accountDao.getAutoTrackingAccountsSync()

        if (trackingAccounts.isEmpty()) {
            Log.d(TAG, "⚠️ No accounts with auto-tracking enabled, skipping")
            return
        }

        // Find the matching account by sender ID
        val matchedAccount = trackingAccounts.find { account ->
            val senderIds = account.senderIds.split(",").map { it.trim() }.filter { it.isNotBlank() }.toSet()
            isFromSelectedBank(senderInfo, messageContent, account.name, senderIds)
        }

        if (matchedAccount == null) {
            Log.d(TAG, "❌ Message sender ($senderInfo) did not match any tracked account, pkg=$packageName")
            // TODO: If it looks like a bank message, save the Sender ID to "Uncategorized Senders" list
            return
        }

        Log.d(TAG, "✅ Sender matched! Account=${matchedAccount.name}, parsing message...")

        // Parse the message using regex
        val parsed = BankSmsParser.parse(messageContent)
        if (parsed == null) {
            Log.d(TAG, "⚠️ Could not parse transaction from: ${messageContent.take(120)}")
            return
        }

        Log.d(TAG, "💰 Parsed: ${parsed.type} ₹${parsed.amount} | Balance: ${parsed.availableBalance ?: "N/A"}")

        // Save transaction and update balance
        transactionRepository.processTransactionForAccount(
            amount = parsed.amount,
            type = parsed.type,
            account = matchedAccount,
            rawMessage = parsed.rawMessage,
            availableBalance = parsed.availableBalance
        )

        // Send local notification about detected transaction
        try {
            val isDebit = parsed.type == TransactionType.EXPENSE
            val emoji = if (isDebit) "💸" else "💰"
            val typeLabel = if (isDebit) "debited" else "credited"
            LocalNotificationHelper.showNotification(
                context = applicationContext,
                channelId = LocalNotificationHelper.CHANNEL_GENERAL,
                notificationId = System.currentTimeMillis().toInt(),
                title = "Transaction Detected",
                body = "₹${String.format("%.2f", parsed.amount)} $typeLabel from ${matchedAccount.name}",
                emoji = emoji
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed to send transaction notification", e)
        }

        Log.d(TAG, "✅ Transaction saved successfully for ${matchedAccount.name}!")
    }

    /**
     * Checks if the notification message belongs to a specific account.
     * Uses a 3-level matching strategy for maximum coverage.
     */
    private fun isFromSelectedBank(
        senderInfo: String,
        message: String,
        accountName: String,
        senderIds: Set<String>
    ): Boolean {
        val upperSender = senderInfo.uppercase()
        val upperMessage = message.uppercase()

        // Level 1: Match against stored sender IDs for this account (most reliable)
        if (senderIds.isNotEmpty() && BankSenderRegistry.matchesSenderIds(senderInfo, senderIds)) {
            Log.d(TAG, "  → Matched via sender ID")
            return true
        }

        // Level 2: Account name in sender info or message body
        val upperAccountName = accountName.uppercase()
        if (upperAccountName.isNotBlank() && (upperSender.contains(upperAccountName) || upperMessage.contains(upperAccountName))) {
            Log.d(TAG, "  → Matched via account name in content")
            return true
        }

        // Level 3: Known Bank Display name from registry
        val bankInfo = BankSenderRegistry.allBanks.find {
            it.bankName.equals(accountName, ignoreCase = true)
        }
        if (bankInfo != null) {
            val displayUpper = bankInfo.displayName.uppercase()
            if (upperSender.contains(displayUpper) || upperMessage.contains(displayUpper)) {
                Log.d(TAG, "  → Matched via display name '${bankInfo.displayName}'")
                return true
            }
        }

        return false
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        // No action needed
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }
}
