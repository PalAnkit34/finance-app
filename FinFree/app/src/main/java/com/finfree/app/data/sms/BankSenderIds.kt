package com.finfree.app.data.sms

/**
 * BankSenderIds — Hardcoded transaction-relevant SMS sender IDs for top 23 Indian banks.
 *
 * Source: indian_bank_sender_ids_detailed.json
 * Includes: upi, transaction_alerts, debit_card, credit_card
 * Excludes: otp, general (as per user request)
 */
object BankSenderIds {

    /**
     * Bank code → set of transaction-relevant sender IDs.
     */
    private val bankSenderMap: Map<String, Set<String>> = mapOf(
        "SBI" to setOf(
            "AD-SBIPSG", "JK-SBIUPI", "VM-SBIYNO", "AX-SBIUPI",    // UPI
            "AD-SBIINB", "VM-SBIINB", "JK-SBIINB",                  // Transaction
            "AD-SBICRD", "VM-SBICRD", "ATMSBI",                      // Debit Card
            "AD-SBICAC", "VM-SBICAC", "SBICARD"                      // Credit Card
        ),
        "HDFC" to setOf(
            "AD-HDFCBK", "VM-HDFCBK", "AX-HDFCBK",
            "VM-HDBANK", "AD-HDBANK", "HDBANK",
            "HDFCCC", "VM-HDFCCC"
        ),
        "ICICI" to setOf(
            "AD-ICICIB", "VM-ICICIB", "AX-ICICIB",
            "ATMICA", "VM-ATMICA", "ICICDN",
            "ICICCI", "VM-ICICCI"
        ),
        "AXIS" to setOf(
            "AD-AXISBK", "VM-AXISBK", "AX-AXISBK",
            "VM-AXSBNK", "AXSBNK",
            "AXISCC", "VM-AXISCC"
        ),
        "KOTAK" to setOf(
            "AD-KOTAKB", "VM-KOTAKB", "AX-KOTAKB",
            "VM-KOTAK", "KOTAK",
            "KOTAKC", "VM-KOTAKC"
        ),
        "PNB" to setOf(
            "AD-PNBSMS", "VM-PNBSMS", "AX-PNBSMS",
            "AD-PNBALR", "VM-PNBALR", "PNBALR",
            "PNBATM", "VM-PNBATM",
            "PNBCRD", "VM-PNBCRD"
        ),
        "BOB" to setOf(
            "AD-BOBALR", "VM-BOBALR", "AX-BOBALR",
            "AD-BOBART", "VM-BOBART", "BOBART",
            "BOBATM", "VM-BOBATM",
            "BOBCRD", "VM-BOBCRD"
        ),
        "BOI" to setOf(
            "AD-BOISMS", "VM-BOISMS", "AX-BOISMS",
            "AD-BOIALR", "VM-BOIALR", "BOIALR",
            "BOIATM", "VM-BOIATM",
            "BOICRD", "VM-BOICRD"
        ),
        "CANARA" to setOf(
            "AD-CANARB", "VM-CANARB", "AX-CANARB",
            "AD-CNRBNK", "VM-CNRBNK", "CNRBNK",
            "CNRATM", "VM-CNRATM",
            "CNRCRD", "VM-CNRCRD"
        ),
        "UNION" to setOf(
            "AD-UBIBNK", "VM-UBIBNK", "AX-UBIBNK",
            "AD-UBISMS", "VM-UBISMS", "UBISMS",
            "UBIATM", "VM-UBIATM",
            "UBICRD", "VM-UBICRD"
        ),
        "INDIAN" to setOf(
            "AD-INBANK", "VM-INBANK", "AX-INBANK",
            "AD-INDBNK", "VM-INDBNK", "INDBNK",
            "INDATM", "VM-INDATM",
            "INDCRD", "VM-INDCRD"
        ),
        "YES" to setOf(
            "AD-YESBNK", "VM-YESBNK", "AX-YESBNK",
            "AD-YESBAN", "VM-YESBAN", "YESBAN",
            "YESATM", "VM-YESATM",
            "YESCRD", "VM-YESCRD"
        ),
        "INDUSIND" to setOf(
            "AD-INDBNK", "VM-INDBNK", "AX-INDBNK",
            "AD-IDBINB", "VM-IDBINB", "IDBINB",
            "INDCRD", "VM-INDCRD"
        ),
        "IDFC" to setOf(
            "AD-IDFCFB", "VM-IDFCFB", "AX-IDFCFB",
            "AD-IDFCBK", "VM-IDFCBK", "IDFCBK",
            "IDFATM", "VM-IDFATM",
            "IDFCCC", "VM-IDFCCC"
        ),
        "FEDERAL" to setOf(
            "AD-FEDERA", "VM-FEDERA", "AX-FEDERA",
            "AD-FEDBNK", "VM-FEDBNK", "FEDBNK",
            "FEDATM", "VM-FEDATM",
            "FEDCRD", "VM-FEDCRD"
        ),
        "RBL" to setOf(
            "AD-RBLBNK", "VM-RBLBNK", "AX-RBLBNK",
            "AD-RBLBAN", "VM-RBLBAN", "RBLBAN",
            "RBLATM", "VM-RBLATM",
            "RBLCRD", "VM-RBLCRD"
        ),
        "PAYTM" to setOf(
            "AD-PAYTMB", "VM-PAYTMB", "AX-PAYTMB",
            "AD-PYTMSG", "VM-PYTMSG", "PYTMSG"
        ),
        "HSBC" to setOf(
            "AD-HSBCIN", "VM-HSBCIN",
            "AD-HSBCBK", "VM-HSBCBK", "HSBCBK",
            "HSBCDC", "VM-HSBCDC",
            "HSBCCC", "VM-HSBCCC"
        ),
        "SCB" to setOf(
            "AD-SCBANK", "VM-SCBANK",
            "AD-SCBALR", "VM-SCBALR", "SCBALR",
            "SCBATM", "VM-SCBATM",
            "SCBCRD", "VM-SCBCRD"
        ),
        "CITI" to setOf(
            "AD-CITIBK", "VM-CITIBK",
            "AD-CITIBN", "VM-CITIBN", "CITIBN",
            "CITIATM", "VM-CITIATM",
            "CITICC", "VM-CITICC"
        ),
        "AU" to setOf(
            "AD-AUBANK", "VM-AUBANK", "AX-AUBANK",
            "AD-AUSFBK", "VM-AUSFBK", "AUSFBK",
            "AUATM", "VM-AUATM",
            "AUCRD", "VM-AUCRD"
        ),
        "BANDHAN" to setOf(
            "AD-BANDAN", "VM-BANDAN", "AX-BANDAN",
            "AD-BDNBNK", "VM-BDNBNK", "BDNBNK",
            "BDNATM", "VM-BDNATM",
            "BDNCRD", "VM-BDNCRD"
        ),
        "IDBI" to setOf(
            "AD-IDBIBN", "VM-IDBIBN", "AX-IDBIBN",
            "AD-IDBSMS", "VM-IDBSMS", "IDBSMS",
            "IDBATM", "VM-IDBATM",
            "IDBCRD", "VM-IDBCRD"
        ),
    )

    // ===== BANK NAME → BANK CODE =====
    private val bankNameToCode = mapOf(
        "sbi" to "SBI", "state bank" to "SBI",
        "hdfc" to "HDFC",
        "icici" to "ICICI",
        "axis" to "AXIS",
        "kotak" to "KOTAK",
        "pnb" to "PNB", "punjab national" to "PNB",
        "bob" to "BOB", "bank of baroda" to "BOB",
        "boi" to "BOI", "bank of india" to "BOI",
        "canara" to "CANARA",
        "union" to "UNION", "union bank" to "UNION",
        "indian bank" to "INDIAN",
        "yes bank" to "YES", "yes" to "YES",
        "indusind" to "INDUSIND",
        "idfc" to "IDFC", "idfc first" to "IDFC",
        "federal" to "FEDERAL",
        "rbl" to "RBL",
        "paytm" to "PAYTM",
        "hsbc" to "HSBC",
        "standard chartered" to "SCB",
        "citibank" to "CITI", "citi" to "CITI",
        "au small" to "AU", "au bank" to "AU",
        "bandhan" to "BANDHAN",
        "idbi" to "IDBI",
    )

    /**
     * Get sender IDs for a bank by its code (e.g., "SBI", "HDFC").
     */
    fun getSenderIdsByCode(bankCode: String): Set<String> {
        return bankSenderMap[bankCode.uppercase()] ?: emptySet()
    }

    /**
     * Get sender IDs for a bank by its name (e.g., "State Bank of India", "HDFC Bank").
     */
    fun getSenderIdsByName(bankName: String): Set<String> {
        val lower = bankName.lowercase().trim()
        val code = bankNameToCode.entries.find { lower.contains(it.key) }?.value ?: return emptySet()
        return getSenderIdsByCode(code)
    }

    /**
     * Reverse lookup: sender ID → bank code.
     * Returns null if not found.
     */
    fun getBankCodeFromSenderId(senderId: String): String? {
        val upper = senderId.uppercase().trim()
        return bankSenderMap.entries.find { (_, ids) ->
            ids.any { upper.contains(it.uppercase()) }
        }?.key
    }

    /**
     * Get comma-separated sender IDs string for saving to AccountEntity.
     */
    fun getSenderIdsString(bankName: String): String {
        return getSenderIdsByName(bankName).joinToString(",")
    }
}
