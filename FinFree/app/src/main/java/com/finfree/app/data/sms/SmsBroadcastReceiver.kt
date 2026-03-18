package com.finfree.app.data.sms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import android.util.Log

import com.finfree.app.data.local.dao.AccountDao
import com.finfree.app.data.local.entity.AccountEntity
import com.finfree.app.data.notifications.LocalNotificationHelper
import com.finfree.app.data.auth.FirebaseAuthHelper
import com.finfree.app.data.repository.RecurringSubscriptionRepository
import com.finfree.app.data.repository.TransactionRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * SmsBroadcastReceiver — Intercepts incoming SMS messages in real-time.
 *
 * Flow:
 * 1. Android delivers SMS_RECEIVED broadcast
 * 2. goAsync() extends processing window beyond 10 seconds
 * 3. Extract sender address + message body
 * 4. Quick-filter: skip non-financial SMS (OTP, promo, mandate)
 * 5. Fetch auto-tracking Accounts from Room
 * 6. Match SMS sender against tracked account sender IDs
 * 7. Fallback: match by bank name in message body
 * 8. If match → parse with BankSmsParser → save to Room DB
 * 9. Send local notification on successful transaction
 *
 * CRITICAL FIXES APPLIED:
 * - goAsync() prevents process kill during DB writes
 * - Removed BROADCAST_SMS permission from manifest (blocks delivery)
 * - Added body-based fallback matching for phone number senders
 * - Added exclusion filter for OTP/promo/mandate SMS
 */
@AndroidEntryPoint
class SmsBroadcastReceiver : BroadcastReceiver() {

    @Inject lateinit var accountDao: AccountDao
    @Inject lateinit var transactionRepository: TransactionRepository
    @Inject lateinit var recurringSubscriptionRepository: RecurringSubscriptionRepository
    @Inject lateinit var authHelper: FirebaseAuthHelper

    private val receiverScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    companion object {
        private const val TAG = "SmsBroadcastReceiver"

        /** Keywords that indicate this is NOT a transaction SMS — skip immediately.
         * NOTE: mandate-related keywords are intentionally EXCLUDED from this list
         * so that UPI AutoPay mandate SMS messages are detected and processed. */
        private val EXCLUSION_KEYWORDS = listOf(
            "otp", "one time password", "verification code", "verify your",
            "auto-pay activated", "autopay cancelled",
            "emi registered",
            "offer", "cashback offer", "discount", "reward points",
            "apply now", "pre-approved", "loan approved",
            "kyc", "update kyc", "link aadhaar", "pan card",
            "dear customer, welcome", "thank you for registering"
        )

        /** Minimum keywords a message must contain to be considered financial. */
        private val FINANCIAL_KEYWORDS = listOf(
            "debited", "credited", "withdrawn", "deposited",
            "transaction", "txn", "a/c", "acct",
            "rs.", "rs ", "inr", "₹",
            "avl bal", "available balance", "avail bal",
            "upi", "neft", "imps", "rtgs", "atm",
            "paid", "received", "spent", "purchase", "payment"
        )
    }

    override fun onReceive(context: Context?, intent: Intent?) {
        if (context == null || intent == null) return
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return

        // CRITICAL: goAsync() extends processing time beyond default 10 seconds
        val pendingResult = goAsync()

        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        if (messages.isNullOrEmpty()) {
            pendingResult.finish()
            return
        }

        // Group message parts by sender (multi-part SMS)
        val groupedMessages = mutableMapOf<String, StringBuilder>()
        for (sms in messages) {
            val sender = sms.displayOriginatingAddress ?: continue
            val body = sms.displayMessageBody ?: continue
            groupedMessages.getOrPut(sender) { StringBuilder() }.append(body)
        }

        receiverScope.launch {
            try {
                processAllMessages(context, groupedMessages)
            } catch (e: Exception) {
                Log.e(TAG, "❌ Fatal error processing SMS batch", e)
            } finally {
                // CRITICAL: Always finish to release wakelock
                pendingResult.finish()
            }
        }
    }

    /**
     * Process all grouped SMS messages against tracked accounts.
     */
    private suspend fun processAllMessages(
        context: Context,
        groupedMessages: Map<String, StringBuilder>
    ) {
        val trackingAccounts = accountDao.getAutoTrackingAccountsSync()

        if (trackingAccounts.isEmpty()) {
            Log.d(TAG, "⚠️ No accounts with auto-tracking enabled, skipping SMS scan")
            return
        }

        Log.d(TAG, "📱 Processing ${groupedMessages.size} SMS from ${trackingAccounts.size} tracked accounts")

        for ((sender, body) in groupedMessages) {
            val fullMessage = body.toString()
            val lowerMessage = fullMessage.lowercase()

            Log.d(TAG, "📨 SMS from: $sender | Length: ${fullMessage.length}")

            // Step 1: Quick exclusion — skip OTP, promo, mandate messages
            if (shouldExclude(lowerMessage)) {
                Log.d(TAG, "  ⏭️ Excluded: matches exclusion keyword")
                continue
            }

            // Step 2: Quick financial check — must contain at least 2 financial keywords
            if (!isLikelyFinancial(lowerMessage)) {
                Log.d(TAG, "  ⏭️ Skipped: not a financial message")
                continue
            }

            Log.d(TAG, "  ✅ Passed filters — attempting account match")

            // Step 3: Find matching account (3-level matching)
            val matchedAccount = findMatchingAccount(sender, fullMessage, trackingAccounts)

            if (matchedAccount != null) {
                Log.d(TAG, "  🏦 Matched account: ${matchedAccount.name}")
                processTransaction(context, sender, fullMessage, matchedAccount)
            } else {
                Log.d(TAG, "  ❓ No account match for sender: $sender")
                // Future: save to PendingSms table for manual review
            }
        }
    }

    /**
     * 3-level account matching:
     * Level 1: Sender ID match (most reliable — VK-HDFCBK type codes)
     * Level 2: Bank name in sender string (e.g., sender contains "HDFC")
     * Level 3: Bank name in message body (fallback for phone number senders)
     */
    private fun findMatchingAccount(
        sender: String,
        message: String,
        accounts: List<AccountEntity>
    ): AccountEntity? {
        val upperSender = sender.uppercase()
        val upperMessage = message.uppercase()

        // Level 1: Match by stored sender IDs
        for (account in accounts) {
            val senderIds = account.senderIds
                .split(",")
                .map { it.trim().uppercase() }
                .filter { it.isNotBlank() }
                .toSet()

            if (senderIds.isEmpty()) continue

            // Check if SMS sender contains any of the stored sender IDs
            if (senderIds.any { id -> upperSender.contains(id) }) {
                Log.d(TAG, "    → Level 1 match (sender ID) for ${account.name}")
                return account
            }
        }

        // Level 2: Account/bank name in sender string
        for (account in accounts) {
            val upperName = account.name.uppercase()
            if (upperName.isNotBlank() && upperName.length >= 3 && upperSender.contains(upperName)) {
                Log.d(TAG, "    → Level 2 match (name in sender) for ${account.name}")
                return account
            }
        }

        // Level 3: Account/bank name in message body (fallback for phone number senders)
        for (account in accounts) {
            val upperName = account.name.uppercase()
            if (upperName.isNotBlank() && upperName.length >= 3 && upperMessage.contains(upperName)) {
                Log.d(TAG, "    → Level 3 match (name in body) for ${account.name}")
                return account
            }

            // Also check against BankSenderRegistry display names
            val bankInfo = BankSenderRegistry.allBanks.find {
                it.bankName.equals(account.name, ignoreCase = true) ||
                it.displayName.equals(account.name, ignoreCase = true)
            }
            if (bankInfo != null) {
                val displayUpper = bankInfo.displayName.uppercase()
                if (upperSender.contains(displayUpper) || upperMessage.contains(displayUpper)) {
                    Log.d(TAG, "    → Level 3 match (registry display name '${bankInfo.displayName}') for ${account.name}")
                    return account
                }
            }
        }

        // Level 4: Account last-4 digit match
        // Extracts account number from SMS body and matches last 4 digits against stored accountLastFour
        val smsAccountLast4 = BankSmsParser.extractAccountLastFour(message)
        if (smsAccountLast4 != null) {
            for (account in accounts) {
                val accountLast4 = account.accountLastFour.trim()
                if (accountLast4.length == 4 && accountLast4 == smsAccountLast4) {
                    Log.d(TAG, "    → Level 4 match (account last-4 '$smsAccountLast4') for ${account.name}")
                    return account
                }
            }
        }

        return null
    }

    /**
     * Parse the SMS and save the transaction to the database.
     */
    private suspend fun processTransaction(
        context: Context,
        sender: String,
        message: String,
        account: AccountEntity
    ) {
        try {
            // Step 1: Try regex parsing
            val parsed = BankSmsParser.parse(message)

            if (parsed == null) {
                Log.w(TAG, "  ⚠️ Regex parsing failed for message from $sender")
                Log.d(TAG, "    Message preview: ${message.take(100)}...")
                return
            }

            Log.d(TAG, "  💰 Parsed: ${parsed.type} ₹${parsed.amount} | Account hint: ${parsed.accountLastFour ?: "N/A"} | Merchant: ${parsed.merchantName ?: "N/A"}")

            // ===== MANDATE TYPE: save as autopay/recurring entry =====
            if (parsed.type == TransactionType.MANDATE) {
                Log.i(TAG, "  🔁 UPI AutoPay Mandate detected: ₹${parsed.amount} → ${parsed.merchantName ?: "Unknown"} | ${account.name}")

                // Save as recurring subscription with mandate metadata
                try {
                    val userId = authHelper.currentUser?.uid
                    if (userId != null) {
                        val mandateName = parsed.merchantName?.let { "AutoPay: $it" } ?: "UPI AutoPay Mandate"
                        val mandateNote = parsed.mandateNote ?: parsed.rawMessage.take(100)
                        recurringSubscriptionRepository.addMandateEntry(
                            name = mandateName,
                            amount = parsed.amount.toInt(),
                            note = mandateNote,
                            userId = userId
                        )
                        Log.i(TAG, "  ✅ Mandate saved as recurring subscription: $mandateName")
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "  ⚠️ Failed to save mandate as recurring", e)
                }

                // Notification for mandate
                try {
                    LocalNotificationHelper.showNotification(
                        context = context,
                        channelId = LocalNotificationHelper.CHANNEL_GENERAL,
                        notificationId = System.currentTimeMillis().toInt(),
                        title = "🔁 UPI AutoPay Setup",
                        body = "₹${String.format("%.2f", parsed.amount)} AutoPay mandate created" +
                               (parsed.merchantName?.let { " → $it" } ?: "") +
                               " | ${account.name}",
                        emoji = "🔁"
                    )
                } catch (e: Exception) {
                    Log.e(TAG, "  ⚠️ Mandate notification failed (non-fatal)", e)
                }
                return  // Don't process as a regular debit/credit
            }

            // ===== Regular EXPENSE / INCOME =====

            // Step 2: Save transaction to DB and update balance atomically
            transactionRepository.processTransactionForAccount(
                amount = parsed.amount,
                type = parsed.type,
                account = account,
                rawMessage = parsed.rawMessage,
                availableBalance = parsed.availableBalance
            )

            Log.i(TAG, "  ✅ Transaction saved: ${account.name} — ${parsed.type}: ₹${parsed.amount}")

            // Step 2.5: Smart Detection for Recurring Subscriptions (Auto-Mark Paid)
            try {
                if (parsed.type == TransactionType.EXPENSE) {
                    val userId = authHelper.currentUser?.uid
                    if (userId != null) {
                        val parsedAmountInt = parsed.amount.toInt()

                        val nowMillis = System.currentTimeMillis()
                        val tenDaysMillis = nowMillis + (10L * 24 * 60 * 60 * 1000)

                        val upcomingBills = recurringSubscriptionRepository.getUpcomingPendingBills(nowMillis - (5L * 24 * 60 * 60 * 1000), tenDaysMillis)

                        val matchedBill = upcomingBills.find { bill ->
                            val amountMatches = bill.amount == parsedAmountInt
                            val nameMatches = parsed.merchantName != null &&
                                    (parsed.merchantName.contains(bill.name, ignoreCase = true) ||
                                     bill.name.contains(parsed.merchantName, ignoreCase = true))
                            amountMatches && (nameMatches || parsed.merchantName == null)
                        }

                        if (matchedBill != null) {
                            recurringSubscriptionRepository.markAsPaid(matchedBill.id, nowMillis)
                            Log.i(TAG, "  🎯 Smart Detection: Marked bill '${matchedBill.name}' as Paid.")
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "  ⚠️ Error during smart recurring detection", e)
            }

            // Step 3: Send local notification
            try {
                val isDebit = parsed.type == TransactionType.EXPENSE
                val emoji = if (isDebit) "💸" else "💰"
                val typeLabel = if (isDebit) "debited" else "credited"
                LocalNotificationHelper.showNotification(
                    context = context,
                    channelId = LocalNotificationHelper.CHANNEL_GENERAL,
                    notificationId = System.currentTimeMillis().toInt(),
                    title = "Transaction Detected",
                    body = "₹${String.format("%.2f", parsed.amount)} $typeLabel — ${account.name}",
                    emoji = emoji
                )
            } catch (e: Exception) {
                Log.e(TAG, "  ⚠️ Notification failed (non-fatal)", e)
            }

        } catch (e: Exception) {
            Log.e(TAG, "  ❌ Error processing transaction for ${account.name}", e)
        }
    }

    /**
     * Check if SMS should be excluded (OTP, promo, mandate, etc.)
     */
    private fun shouldExclude(lowerMessage: String): Boolean {
        return EXCLUSION_KEYWORDS.any { lowerMessage.contains(it) }
    }

    /**
     * Quick check: must contain at least 2 financial keywords to be considered a bank transaction.
     */
    private fun isLikelyFinancial(lowerMessage: String): Boolean {
        return FINANCIAL_KEYWORDS.count { lowerMessage.contains(it) } >= 2
    }
}
