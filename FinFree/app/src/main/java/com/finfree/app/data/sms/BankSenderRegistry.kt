package com.finfree.app.data.sms

/**
 * BankInfo — Data class representing a bank with its display info and SMS sender identifiers.
 *
 * @property bankName Full official name (e.g., "Kotak Mahindra Bank Limited").
 * @property displayName Short display name (e.g., "Kotak").
 * @property senderIds All known SMS sender IDs for this bank (e.g., "AX-KOTAKB", "AD-KOTAKB").
 */
data class BankInfo(
    val bankName: String,
    val displayName: String,
    val senderIds: List<String>
)

/**
 * BankSenderRegistry — Singleton registry of all major Indian banks and their SMS sender IDs.
 *
 * Sender ID format: [2-letter-prefix]-[BANKCODE]
 * Common prefixes: AX, AD, VK, BZ, IM, TX, JK, TP
 *
 * Usage:
 *   - BankSelectionScreen uses [allBanks] to populate the bank list.
 *   - BankNotificationListener uses [findBankBySenderId] to match incoming notifications.
 *   - Matching is CASE-INSENSITIVE.
 */
object BankSenderRegistry {

    /** Complete list of supported banks with their sender IDs. */
    val allBanks: List<BankInfo> = listOf(
        BankInfo(
            bankName = "Kotak Mahindra Bank Limited",
            displayName = "Kotak",
            senderIds = listOf(
                "AX-KOTAKB", "AD-KOTAKB", "VK-KOTAKB", "BZ-KOTAKB",
                "AX-KOTAK", "AD-KOTAK", "AX-KOTAKBK", "AD-KOTAKBK",
                "IM-KOTAK", "TX-KOTAK"
            )
        ),
        BankInfo(
            bankName = "HDFC Bank Limited",
            displayName = "HDFC",
            senderIds = listOf(
                "AX-HDFCBK", "AD-HDFCBK", "VK-HDFCBK", "BZ-HDFCBK",
                "AX-HDFC", "AD-HDFC", "IM-HDFCBK", "TX-HDFCBK"
            )
        ),
        BankInfo(
            bankName = "State Bank of India",
            displayName = "SBI",
            senderIds = listOf(
                "AX-SBIBNK", "AD-SBIBNK", "AX-SBIPSG", "AD-SBIPSG",
                "AX-SBIINB", "VK-SBIBNK", "BZ-SBIBNK", "IM-SBIBNK",
                "TX-SBIBNK"
            )
        ),
        BankInfo(
            bankName = "ICICI Bank Limited",
            displayName = "ICICI",
            senderIds = listOf(
                "AX-ICICIB", "AD-ICICIB", "VK-ICICIB", "BZ-ICICIB",
                "AX-ICICI", "AD-ICICI", "IM-ICICIB", "TX-ICICIB"
            )
        ),
        BankInfo(
            bankName = "Axis Bank Limited",
            displayName = "Axis",
            senderIds = listOf(
                "AX-AXISBK", "AD-AXISBK", "VK-AXISBK", "BZ-AXISBK",
                "IM-AXISBK", "TX-AXISBK"
            )
        ),
        BankInfo(
            bankName = "Punjab National Bank",
            displayName = "PNB",
            senderIds = listOf(
                "AX-PNBSMS", "AD-PNBSMS", "VK-PNBSMS", "BZ-PNBSMS",
                "IM-PNBSMS"
            )
        ),
        BankInfo(
            bankName = "Bank of Baroda",
            displayName = "BOB",
            senderIds = listOf(
                "AX-BOBSMS", "AD-BOBSMS", "VK-BOBSMS", "BZ-BOBSMS",
                "IM-BOBSMS"
            )
        ),
        BankInfo(
            bankName = "Canara Bank",
            displayName = "Canara",
            senderIds = listOf(
                "AX-CANBIB", "AD-CANBIB", "VK-CANBIB", "BZ-CANBIB",
                "IM-CANBIB"
            )
        ),
        BankInfo(
            bankName = "Union Bank of India",
            displayName = "Union",
            senderIds = listOf(
                "AX-UNIONB", "AD-UNIONB", "VK-UNIONB", "BZ-UNIONB",
                "IM-UNIONB"
            )
        ),
        BankInfo(
            bankName = "IndusInd Bank Limited",
            displayName = "IndusInd",
            senderIds = listOf(
                "AX-INDUSB", "AD-INDUSB", "VK-INDUSB", "BZ-INDUSB",
                "IM-INDUSB", "AX-INDUSBK"
            )
        ),
        BankInfo(
            bankName = "YES Bank Limited",
            displayName = "YES",
            senderIds = listOf(
                "AX-YESBNK", "AD-YESBNK", "VK-YESBNK", "BZ-YESBNK",
                "IM-YESBNK"
            )
        ),
        BankInfo(
            bankName = "IDFC FIRST Bank Limited",
            displayName = "IDFC",
            senderIds = listOf(
                "AX-IDFCFB", "AD-IDFCFB", "VK-IDFCFB", "BZ-IDFCFB",
                "IM-IDFCFB", "AX-IDFCFr"
            )
        ),
        BankInfo(
            bankName = "IDBI Bank Limited",
            displayName = "IDBI",
            senderIds = listOf(
                "AX-IDBIBK", "AD-IDBIBK", "VK-IDBIBK", "BZ-IDBIBK",
                "IM-IDBIBK"
            )
        ),
        BankInfo(
            bankName = "Bank of India",
            displayName = "BOI",
            senderIds = listOf(
                "AX-BOIIND", "AD-BOIIND", "VK-BOIIND", "IM-BOIIND"
            )
        ),
        BankInfo(
            bankName = "Bank of Maharashtra",
            displayName = "BOM",
            senderIds = listOf(
                "AX-BOMSMS", "AD-BOMSMS", "VK-BOMSMS", "IM-BOMSMS"
            )
        ),
        BankInfo(
            bankName = "Central Bank of India",
            displayName = "Central",
            senderIds = listOf(
                "AX-CBIBNK", "AD-CBIBNK", "VK-CBIBNK", "IM-CBIBNK"
            )
        ),
        BankInfo(
            bankName = "Indian Bank",
            displayName = "Indian",
            senderIds = listOf(
                "AX-INDBNK", "AD-INDBNK", "VK-INDBNK", "IM-INDBNK"
            )
        ),
        BankInfo(
            bankName = "UCO Bank",
            displayName = "UCO",
            senderIds = listOf(
                "AX-UCOBSM", "AD-UCOBSM", "VK-UCOBSM", "IM-UCOBSM"
            )
        ),
        BankInfo(
            bankName = "Indian Overseas Bank",
            displayName = "IOB",
            senderIds = listOf(
                "AX-IOBSMS", "AD-IOBSMS", "VK-IOBSMS", "IM-IOBSMS"
            )
        ),
        BankInfo(
            bankName = "Punjab & Sind Bank",
            displayName = "PSB",
            senderIds = listOf(
                "AX-PSBSMS", "AD-PSBSMS", "VK-PSBSMS", "IM-PSBSMS"
            )
        ),
        BankInfo(
            bankName = "Federal Bank Limited",
            displayName = "Federal",
            senderIds = listOf(
                "AX-FEDBNK", "AD-FEDBNK", "VK-FEDBNK", "IM-FEDBNK"
            )
        ),
        BankInfo(
            bankName = "RBL Bank Limited",
            displayName = "RBL",
            senderIds = listOf(
                "AX-RBLBNK", "AD-RBLBNK", "VK-RBLBNK", "IM-RBLBNK"
            )
        ),
        BankInfo(
            bankName = "Bandhan Bank Limited",
            displayName = "Bandhan",
            senderIds = listOf(
                "AX-BANDHB", "AD-BANDHB", "VK-BANDHB", "IM-BANDHB"
            )
        ),
        BankInfo(
            bankName = "Jammu & Kashmir Bank Limited",
            displayName = "J&K",
            senderIds = listOf(
                "AX-JKBANK", "AD-JKBANK", "VK-JKBANK", "IM-JKBANK"
            )
        ),
        BankInfo(
            bankName = "South Indian Bank Limited",
            displayName = "SIB",
            senderIds = listOf(
                "AX-SIBSMS", "AD-SIBSMS", "VK-SIBSMS", "IM-SIBSMS"
            )
        ),
        BankInfo(
            bankName = "Karnataka Bank Limited",
            displayName = "Karnataka",
            senderIds = listOf(
                "AX-KTKBNK", "AD-KTKBNK", "VK-KTKBNK", "IM-KTKBNK"
            )
        ),
        BankInfo(
            bankName = "Karur Vysya Bank Limited",
            displayName = "KVB",
            senderIds = listOf(
                "AX-KVBSMS", "AD-KVBSMS", "VK-KVBSMS", "IM-KVBSMS"
            )
        ),
        BankInfo(
            bankName = "Au Small Finance Bank Limited",
            displayName = "Au SFB",
            senderIds = listOf(
                "AX-AUSFBK", "AD-AUSFBK", "VK-AUSFBK", "IM-AUSFBK"
            )
        ),
        BankInfo(
            bankName = "Paytm Payments Bank Limited",
            displayName = "Paytm",
            senderIds = listOf(
                "AX-PYTMSB", "AD-PYTMSB", "VK-PYTMSB", "IM-PAYTMB"
            )
        ),

        // ========== UPI PROVIDERS ==========
        BankInfo(
            bankName = "Google Pay (Tez)",
            displayName = "GPay",
            senderIds = listOf(
                "AX-GOOPAY", "AD-GOOPAY", "AX-GOOGLE", "AD-GOOGLE",
                "AX-GOGLPY", "BZ-GOOGLP", "VM-GOOPAY", "VK-GOOPAY",
                "AX-GPAY", "AD-GPAY"
            )
        ),
        BankInfo(
            bankName = "PhonePe",
            displayName = "PhonePe",
            senderIds = listOf(
                "AX-PHONPE", "AD-PHONPE", "AX-PHONEPE", "AD-PHONEPE",
                "VK-PHONPE", "BZ-PHONPE", "IM-PHONPE", "AX-PHNPE"
            )
        ),
        BankInfo(
            bankName = "Paytm UPI",
            displayName = "Paytm UPI",
            senderIds = listOf(
                "AX-PAYTM", "AD-PAYTM", "VK-PAYTM", "BZ-PAYTM",
                "IM-PAYTM", "AX-PYTM", "AD-PYTM"
            )
        ),
        BankInfo(
            bankName = "Amazon Pay",
            displayName = "Amazon Pay",
            senderIds = listOf(
                "AX-AMZPAY", "AD-AMZPAY", "AX-AMAZON", "AD-AMAZON",
                "VK-AMZPAY", "BZ-AMZPAY", "IM-AMZPAY"
            )
        )
    )

    /**
     * Flat lookup map: sender ID (uppercase) → BankInfo.
     * Built once at initialization for O(1) lookups.
     */
    private val senderIdMap: Map<String, BankInfo> by lazy {
        buildMap {
            allBanks.forEach { bank ->
                bank.senderIds.forEach { id ->
                    put(id.uppercase(), bank)
                }
            }
        }
    }

    /**
     * Finds the bank that matches the given notification title/sender.
     *
     * Matching logic: checks if the title CONTAINS any registered sender ID
     * (case-insensitive). For example:
     *   - title "AX-KOTAKB-S" contains "AX-KOTAKB" → returns Kotak BankInfo
     *   - title "AD-HDFCBK" exactly matches → returns HDFC BankInfo
     *
     * @param title The notification title or sender address.
     * @return BankInfo if matched, null otherwise.
     */
    fun findBankBySenderId(title: String): BankInfo? {
        val upperTitle = title.uppercase()
        return senderIdMap.entries.firstOrNull { (id, _) ->
            upperTitle.contains(id)
        }?.value
    }

    /**
     * Checks if the given title contains any of the specified sender IDs.
     *
     * @param title The notification title/sender.
     * @param senderIds The set of sender IDs to match against.
     * @return True if any sender ID is found in the title.
     */
    fun matchesSenderIds(title: String, senderIds: Set<String>): Boolean {
        val upperTitle = title.uppercase()
        return senderIds.any { id ->
            upperTitle.contains(id.uppercase())
        }
    }
}
