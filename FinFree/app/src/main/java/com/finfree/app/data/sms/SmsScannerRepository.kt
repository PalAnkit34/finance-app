package com.finfree.app.data.sms

import android.content.ContentResolver
import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.util.Log
import com.finfree.app.data.local.dao.AccountDao
import com.finfree.app.data.local.entity.AccountEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

// ======================== DATA MODELS ========================

/**
 * Represents a bank detected from scanning the SMS inbox.
 */
data class DetectedBank(
    val bankName: String,
    val icon: String,
    val color: String,
    val senderIds: Set<String>,
    val transactionCount: Int,
    val isLinked: Boolean = false,
    val linkedAccountId: String? = null
)

/**
 * Master entry mapping sender ID patterns to bank metadata.
 */
data class BankSenderInfo(
    val bankName: String,
    val senderPatterns: List<String>,
    val icon: String = "🏦",
    val color: String = "#3B82F6",
    val defaultType: String = "Bank"
)

// ======================== REPOSITORY ========================

/**
 * SmsScannerRepository — Scans the SMS inbox using ContentResolver,
 * matches messages against a master list of 50+ Indian bank sender IDs,
 * and groups results by bank with transaction counts.
 *
 * Cross-references detected banks with the user_accounts table to split
 * into Linked vs Detected-but-Not-Added categories.
 */
@Singleton
class SmsScannerRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val accountDao: AccountDao
) {
    companion object {
        private const val TAG = "SmsScannerRepo"

        /**
         * Master list of Indian bank sender ID patterns.
         * Sender IDs in SMS are usually in format: XX-BANKCODE (e.g., AD-HDFCBK, VK-SBIBNK)
         * We match the suffix part (after the dash).
         */
        val BANK_SENDER_DATABASE: List<BankSenderInfo> = listOf(
            // --- Major Private Banks ---
            BankSenderInfo("HDFC Bank", listOf("HDFCBK", "HDFCBN", "HDFCCC"), "🏦", "#004B87"),
            BankSenderInfo("ICICI Bank", listOf("ICICIB", "ICICIB", "ICICIS"), "🏦", "#F58220"),
            BankSenderInfo("Axis Bank", listOf("AXISBK", "AXISBN"), "🏦", "#800020"),
            BankSenderInfo("Kotak Mahindra Bank", listOf("KOTAKB", "KOTAKBT", "KMBLBN"), "🏦", "#ED1C24"),
            BankSenderInfo("Yes Bank", listOf("YESBK", "YESBNK"), "🏦", "#00529B"),
            BankSenderInfo("IndusInd Bank", listOf("IDBIBK", "INDBNK"), "🏦", "#8B0000"),
            BankSenderInfo("IDFC First Bank", listOf("IDFCFB", "IDFCBK"), "🏦", "#E31937"),
            BankSenderInfo("Federal Bank", listOf("FEDBK", "FEDBNK"), "🏦", "#002D72"),
            BankSenderInfo("RBL Bank", listOf("RBLBNK", "RBLBK"), "🏦", "#E4002B"),
            BankSenderInfo("Bandhan Bank", listOf("BANDHB", "BNDHBN"), "🏦", "#ED1B2F"),
            BankSenderInfo("IDBI Bank", listOf("IDBIBK", "IDBIBN"), "🏦", "#00205B"),
            BankSenderInfo("South Indian Bank", listOf("SIBANK", "SIBBNK"), "🏦", "#1B3A6B"),

            // --- Public Sector Banks ---
            BankSenderInfo("State Bank of India", listOf("SBIBNK", "SBISMS", "SBIINB", "CBSSBI", "SBIPSG"), "🏦", "#1F4E79"),
            BankSenderInfo("Bank of Baroda", listOf("BOBBSM", "BABORB", "BOBBNK"), "🏦", "#F15A22"),
            BankSenderInfo("Punjab National Bank", listOf("PNBSMS", "PNBBNK"), "🏦", "#0F2B5B"),
            BankSenderInfo("Union Bank of India", listOf("UNIONB", "UBOISL"), "🏦", "#003366"),
            BankSenderInfo("Canara Bank", listOf("CANABN", "CANBNK"), "🏦", "#FF6600"),
            BankSenderInfo("Bank of India", listOf("BOIIND", "BOIBNK"), "🏦", "#006400"),
            BankSenderInfo("Indian Bank", listOf("INDBNK", "INDBSM"), "🏦", "#003DA5"),
            BankSenderInfo("Central Bank of India", listOf("CBIBNK", "CBISMS"), "🏦", "#B22222"),
            BankSenderInfo("Indian Overseas Bank", listOf("IOBSMS", "IOBBNK"), "🏦", "#FF4500"),
            BankSenderInfo("UCO Bank", listOf("UCOBSM", "UCOBNK"), "🏦", "#006633"),
            BankSenderInfo("Bank of Maharashtra", listOf("BOMBNK", "BOMSMS"), "🏦", "#8B4513"),
            BankSenderInfo("Punjab & Sind Bank", listOf("PSBBNK", "PSBSMS"), "🏦", "#1C1C1C"),

            // --- Payment Banks ---
            BankSenderInfo("Paytm Payments Bank", listOf("PYTMPB", "PAYTMB"), "📱", "#002970"),
            BankSenderInfo("Airtel Payments Bank", listOf("ARTLPB", "AIRTEL"), "📱", "#ED1C24"),
            BankSenderInfo("India Post Payments Bank", listOf("IPPBBN", "NSDLPB", "IPPBSM"), "📱", "#D4001A"),
            BankSenderInfo("Fino Payments Bank", listOf("FINOPB", "FINOBN"), "📱", "#2E3192"),
            BankSenderInfo("Jio Payments Bank", listOf("JIOPBK", "JIOBNK"), "📱", "#0A3A7D"),

            // --- Small Finance Banks ---
            BankSenderInfo("AU Small Finance Bank", listOf("AUSFBK", "AUBANK"), "🏦", "#EC1C24"),
            BankSenderInfo("Equitas Small Finance Bank", listOf("EQTSFB", "EQTBNK"), "🏦", "#F7931E"),
            BankSenderInfo("Ujjivan Small Finance Bank", listOf("UJJSFB", "UJJBNK"), "🏦", "#00B140"),

            // --- UPI / Payment Apps ---
            BankSenderInfo("PhonePe", listOf("PHONPE", "PHONPS"), "📱", "#5F259F"),
            BankSenderInfo("Google Pay", listOf("GOOGLP", "GPAY"), "📱", "#4285F4"),
            BankSenderInfo("Amazon Pay", listOf("AMZNPY", "AMAZON"), "📱", "#FF9900"),
            BankSenderInfo("CRED", listOf("CREDAP", "CREDPG"), "💳", "#1C1C1C"),

            // --- NBFCs / Credit Cards ---
            BankSenderInfo("Bajaj Finserv", listOf("BAJFIN", "BAJFSV"), "💳", "#00326E"),
            BankSenderInfo("Tata Capital", listOf("TATCAP", "TATBNK"), "💳", "#003366"),
            BankSenderInfo("SBI Card", listOf("SBICARD", "SBICRD"), "💳", "#1A237E")
        )
    }

    /**
     * Scans the SMS inbox and returns detected banks with transaction counts.
     * Cross-references with user_accounts to determine linked status.
     *
     * @return Pair of (linkedBanks, unlinkedBanks)
     */
    suspend fun scanSmsInbox(): Pair<List<DetectedBank>, List<DetectedBank>> = withContext(Dispatchers.IO) {
        try {
            val smsMessages = readSmsInbox()
            val senderCounts = groupBySender(smsMessages)
            val detectedBanks = matchToBanks(senderCounts)
            val accounts = accountDao.getAllAccounts().first()

            categorizeLinkedVsUnlinked(detectedBanks, accounts)
        } catch (e: Exception) {
            Log.e(TAG, "SMS scan failed", e)
            Pair(emptyList(), emptyList())
        }
    }

    /**
     * Reads all SMS from inbox using ContentResolver.
     * Returns list of (senderAddress, messageBody) pairs.
     */
    private fun readSmsInbox(): List<Pair<String, String>> {
        val results = mutableListOf<Pair<String, String>>()
        val uri = Uri.parse("content://sms/inbox")
        val projection = arrayOf("address", "body")

        var cursor: Cursor? = null
        try {
            cursor = context.contentResolver.query(
                uri, projection, null, null, "date DESC"
            )

            cursor?.let {
                val addressIdx = it.getColumnIndexOrThrow("address")
                val bodyIdx = it.getColumnIndexOrThrow("body")

                while (it.moveToNext()) {
                    val address = it.getString(addressIdx) ?: continue
                    val body = it.getString(bodyIdx) ?: continue
                    results.add(address.uppercase() to body)
                }
            }
        } catch (e: SecurityException) {
            Log.e(TAG, "READ_SMS permission not granted", e)
        } catch (e: Exception) {
            Log.e(TAG, "Error reading SMS", e)
        } finally {
            cursor?.close()
        }

        Log.d(TAG, "Read ${results.size} SMS messages from inbox")
        return results
    }

    /**
     * Groups SMS by sender address → count of messages per sender.
     * Also stores sample messages for later parsing.
     */
    private fun groupBySender(messages: List<Pair<String, String>>): Map<String, MutableList<String>> {
        val grouped = mutableMapOf<String, MutableList<String>>()
        for ((address, body) in messages) {
            val senderCode = extractSenderCode(address)
            if (senderCode != null) {
                grouped.getOrPut(senderCode) { mutableListOf() }.add(body)
            }
        }
        return grouped
    }

    /**
     * Extracts the bank sender code from an SMS address.
     * Addresses like "AD-HDFCBK", "VK-SBIBNK", "BZ-KOTAKB" → "HDFCBK", "SBIBNK", "KOTAKB"
     */
    private fun extractSenderCode(address: String): String? {
        val upper = address.uppercase().trim()
        // Pattern: XX-BANKCODE (2 letter prefix + dash + bank code)
        val dashIndex = upper.indexOf('-')
        if (dashIndex in 1..3 && dashIndex < upper.length - 1) {
            return upper.substring(dashIndex + 1)
        }
        // Some senders don't have dash: just return if looks like a sender ID
        if (upper.length in 4..10 && upper.all { it.isLetter() }) {
            return upper
        }
        return null
    }

    /**
     * Matches grouped sender codes to known banks from the master list.
     * Returns a list of DetectedBank with aggregated transaction counts and sender IDs.
     */
    private fun matchToBanks(senderGroups: Map<String, MutableList<String>>): List<DetectedBank> {
        val bankMap = mutableMapOf<String, DetectedBank>()

        for ((senderCode, messages) in senderGroups) {
            // Find which bank this sender code belongs to
            val bankInfo = BANK_SENDER_DATABASE.find { info ->
                info.senderPatterns.any { pattern ->
                    senderCode.contains(pattern, ignoreCase = true) ||
                    pattern.contains(senderCode, ignoreCase = true)
                }
            } ?: continue

            // Count only transaction SMS (not OTPs, promos)
            val txnCount = messages.count { msg ->
                BankSmsParser.parse(msg) != null
            }

            if (txnCount == 0) continue

            // Aggregate for this bank
            val existing = bankMap[bankInfo.bankName]
            if (existing != null) {
                bankMap[bankInfo.bankName] = existing.copy(
                    senderIds = existing.senderIds + senderCode,
                    transactionCount = existing.transactionCount + txnCount
                )
            } else {
                bankMap[bankInfo.bankName] = DetectedBank(
                    bankName = bankInfo.bankName,
                    icon = bankInfo.icon,
                    color = bankInfo.color,
                    senderIds = setOf(senderCode),
                    transactionCount = txnCount
                )
            }
        }

        return bankMap.values.sortedByDescending { it.transactionCount }
    }

    /**
     * Splits detected banks into Linked vs Unlinked by comparing
     * detected sender IDs with AccountEntity.senderIds.
     */
    private fun categorizeLinkedVsUnlinked(
        detectedBanks: List<DetectedBank>,
        accounts: List<AccountEntity>
    ): Pair<List<DetectedBank>, List<DetectedBank>> {
        val linked = mutableListOf<DetectedBank>()
        val unlinked = mutableListOf<DetectedBank>()

        for (bank in detectedBanks) {
            // Check if any account has matching sender IDs
            val matchedAccount = accounts.find { account ->
                if (account.senderIds.isBlank()) return@find false
                val accountSenderIds = account.senderIds.split(",").map { it.trim().uppercase() }
                bank.senderIds.any { detectedId ->
                    accountSenderIds.any { acctId ->
                        acctId.contains(detectedId, ignoreCase = true) ||
                        detectedId.contains(acctId, ignoreCase = true)
                    }
                }
            }

            // Also check by bank name similarity
            val nameMatch = if (matchedAccount == null) {
                accounts.find { account ->
                    account.name.contains(bank.bankName.take(4), ignoreCase = true) ||
                    bank.bankName.contains(account.name.take(4), ignoreCase = true)
                }
            } else null

            val finalMatch = matchedAccount ?: nameMatch

            if (finalMatch != null) {
                linked.add(bank.copy(isLinked = true, linkedAccountId = finalMatch.id))
            } else {
                unlinked.add(bank)
            }
        }

        return Pair(linked, unlinked)
    }

    /**
     * Returns the raw SMS messages for a specific set of sender IDs.
     * Used by the sync engine to parse and import transactions.
     */
    suspend fun getSmsBySenderIds(senderIds: Set<String>): List<String> = withContext(Dispatchers.IO) {
        val allSms = readSmsInbox()
        allSms.filter { (address, _) ->
            val code = extractSenderCode(address)
            code != null && senderIds.any { sid ->
                code.contains(sid, ignoreCase = true) ||
                sid.contains(code, ignoreCase = true)
            }
        }.map { it.second }
    }
}
