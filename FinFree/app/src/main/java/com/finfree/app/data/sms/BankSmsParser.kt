package com.finfree.app.data.sms

/**
 * BankSmsParser — Regex-based bank SMS/notification text parser.
 *
 * Parses incoming bank notification text to:
 * 1. Identify transaction type (EXPENSE/INCOME/MANDATE) using keyword matching.
 * 2. Extract transaction amount using 4 regex patterns tried in order.
 * 3. Extract available balance if mentioned in the message.
 * 4. Extract account last 4 digits using multiple patterns (incl. long account numbers).
 *
 * SUPPORTED AMOUNT FORMATS:
 *   "Rs. 1,200.50"  |  "INR 500"  |  "₹ 25,000"  |  "1200 Rs"
 *
 * BALANCE EXTRACTION:
 *   "Avl Bal Rs. 12,345.67"  |  "Available Balance: INR 5000"
 *
 * MANDATE DETECTION:
 *   "UPI AutoPay Mandate...Rs.15000.00 - 607311512883 -IPPB"
 */
object BankSmsParser {

    // --- Transaction Type Keywords ---

    /** Keywords indicating EXPENSE (money debited). Case-insensitive. */
    private val EXPENSE_KEYWORDS = listOf(
        "debited", "debit", "spent", "paid", "payment of", "withdrawn",
        "purchase", "charged", "used for", "transferred", "dr", "sent"
    )

    /** Keywords indicating INCOME (money credited). Case-insensitive. */
    private val INCOME_KEYWORDS = listOf(
        "credited", "credit", "deposited", "received", "refund",
        "cashback", "added", "cr"
    )

    /** Keywords indicating a UPI AutoPay mandate setup. */
    private val MANDATE_KEYWORDS = listOf(
        "upi autopay mandate", "autopay mandate", "mandate successfully created",
        "mandate is successfully created", "frequency is successfully created"
    )

    // --- Amount Extraction Regex Patterns (tried in order) ---

    /** Pattern 1: Rs. 1,200.50 / Rs 500 / Rs.500 */
    private val AMOUNT_REGEX_1 = Regex(
        """Rs\.?\s*(\d{1,3}(?:,\d{3})*(?:\.\d{1,2})?)""",
        RegexOption.IGNORE_CASE
    )

    /** Pattern 2: INR 1,200.50 / INR500 */
    private val AMOUNT_REGEX_2 = Regex(
        """INR\s*(\d{1,3}(?:,\d{3})*(?:\.\d{1,2})?)""",
        RegexOption.IGNORE_CASE
    )

    /** Pattern 3: ₹ 1,200.50 / ₹500 */
    private val AMOUNT_REGEX_3 = Regex(
        """₹\s*(\d{1,3}(?:,\d{3})*(?:\.\d{1,2})?)"""
    )

    /** Pattern 4: 1200 Rs / 500 INR / 25000 rupees */
    private val AMOUNT_REGEX_4 = Regex(
        """(\d{1,3}(?:,\d{3})*(?:\.\d{1,2})?)\s*(?:Rs|INR|rupees)""",
        RegexOption.IGNORE_CASE
    )

    /** All patterns in priority order. */
    private val AMOUNT_PATTERNS = listOf(
        AMOUNT_REGEX_1, AMOUNT_REGEX_2, AMOUNT_REGEX_3, AMOUNT_REGEX_4
    )

    // --- Balance Extraction Regex ---

    /**
     * Matches: "Avl Bal Rs. 12,345.67", "Available Balance: INR 5000",
     *          "Balance ₹25,000", "Avl. Bal. Rs 1200"
     */
    private val BALANCE_REGEX = Regex(
        """(?:Avl\.?\s*Bal\.?|Available\s+Balance|Balance)\s*[:\-]?\s*(?:Rs\.?|INR|₹)?\s*(\d{1,3}(?:,\d{3})*(?:\.\d{1,2})?)""",
        RegexOption.IGNORE_CASE
    )

    // --- Account Last 4 Digits Regex (Multiple patterns, tried in order) ---

    /**
     * Pattern A (Standard): "A/c XX1234", "A/c ending 5678", "account **7890", "card x1234"
     */
    private val ACCOUNT_REGEX_STANDARD = Regex(
        """(?:a/c|acct|account|card)\s*(?:no\.?\s*)?(?:ending\s*|xx|x|\*{2,})\s*(\d{4})""",
        RegexOption.IGNORE_CASE
    )

    /**
     * Pattern B (Dash-separated long number): "- 607311512883 -IPPB" or "- 607311512883 -"
     * Captures the last 4 digits of the long number.
     */
    private val ACCOUNT_REGEX_DASH_NUMBER = Regex(
        """-\s*(\d{9,18})\s*-""",
        RegexOption.IGNORE_CASE
    )

    /**
     * Pattern C (Bare long account number at end of message or surrounded by spaces):
     * "607311512883" — a 9–18 digit number that is likely an account number.
     * We take the last 4 digits from this match.
     */
    private val ACCOUNT_REGEX_BARE_LONG = Regex(
        """\b(\d{9,18})\b"""
    )

    // --- UPI Reference Regex ---

    /**
     * Matches: "UPI Ref 123456789012", "UPI Ref No. 123456789",
     *          "UPI/123456789012", "Ref No 123456"
     */
    private val UPI_REF_REGEX = Regex(
        """(?:UPI\s*(?:Ref|/)|Ref\s*(?:No\.?\s*)?:?\s*)\s*(\d{6,14})""",
        RegexOption.IGNORE_CASE
    )

    // --- Merchant/Payee Name Regex ---

    /**
     * Matches: "to AMAZON PAY", "at Swiggy", "by PHONEPE",
     *          "paid to Zomato", "transfer to John", "towards google clo"
     */
    private val MERCHANT_REGEX = Regex(
        """(?:to|at|by|from|paid to|transferred to|trf to|towards)\s+([A-Za-z][A-Za-z0-9\s&'.\\-]{1,30})""",
        RegexOption.IGNORE_CASE
    )

    // --- Mandate-specific Regex ---

    /** Payee from mandate: "towards google clo from" */
    private val MANDATE_PAYEE_REGEX = Regex(
        """towards\s+(.+?)\s+from\b""",
        RegexOption.IGNORE_CASE
    )

    /** Start date from mandate: "from 140326" (DDMMYY) */
    private val MANDATE_START_DATE_REGEX = Regex(
        """\bfrom\s+(\d{6})\b""",
        RegexOption.IGNORE_CASE
    )

    /** End date from mandate: "to 311236" (DDMMYY) */
    private val MANDATE_END_DATE_REGEX = Regex(
        """\bto\s+(\d{6})\b""",
        RegexOption.IGNORE_CASE
    )

    /** Bank code at end of mandate: "-IPPB" or "- IPPB" */
    private val MANDATE_BANK_CODE_REGEX = Regex(
        """-\s*([A-Z]{2,10})\s*$""",
        RegexOption.IGNORE_CASE
    )

    /**
     * Keywords that indicate this is NOT a transaction SMS — skip immediately.
     * NOTE: "mandate created/registered" is intentionally EXCLUDED from here so
     * UPI AutoPay mandate SMS messages are detected and processed.
     */
    private val EXCLUSION_KEYWORDS = listOf(
        "otp", "one time password", "verification code", "verify your",
        "auto-pay activated", "autopay cancelled", "autopay registered",
        "emi registered", "standing instruction",
        "apply now", "pre-approved", "loan approved",
        "dear customer, welcome", "thank you for registering",
        "update kyc", "link aadhaar", "link pan"
    )

    fun parse(message: String): ParsedTransaction? {
        val lowerMessage = message.lowercase()

        // Step 0: Exclusion filter — skip OTP, promo messages (NOT mandates)
        if (EXCLUSION_KEYWORDS.any { lowerMessage.contains(it) }) return null

        // Step 0.5: UPI AutoPay Mandate detection — handle before regular parsing
        if (MANDATE_KEYWORDS.any { lowerMessage.contains(it) }) {
            return parseUpiMandate(message)
        }

        // Step 1: Determine transaction type
        val type = detectTransactionType(message) ?: return null

        // Step 2: Extract amount using regex patterns in order
        val amount = extractAmount(message) ?: return null

        // Step 3: Validate amount
        if (amount <= 0.0) return null

        // Step 4: Extract available balance (optional)
        val balance = extractBalance(message)

        // Step 5: Extract account last 4 digits (optional) — tries 3 patterns
        val accountLast4 = extractAccountLastFour(message)

        // Step 6: Extract UPI reference (optional)
        val upiRef = extractUpiRef(message)

        // Step 7: Extract merchant/payee name (optional)
        val merchant = extractMerchant(message)

        // Step 8: Return structured result
        return ParsedTransaction(
            amount = amount,
            type = type,
            rawMessage = message,
            availableBalance = balance,
            accountLastFour = accountLast4,
            upiRefId = upiRef,
            merchantName = merchant,
            timestamp = System.currentTimeMillis()
        )
    }

    /**
     * Parses a UPI AutoPay mandate SMS and returns a ParsedTransaction with
     * type = MANDATE containing mandate-specific metadata.
     *
     * Example: "UPI AutoPay Mandate with aspresented Frequency is successfully created
     *           towards google clo from 140326 to 311236 for Rs.15000.00 - 607311512883 -IPPB"
     *
     * Extracts:
     *   - amount = 15000.00
     *   - payee  = "google clo"
     *   - startDate = "140326" (DDMMYY)
     *   - endDate   = "311236" (DDMMYY)
     *   - accountLastFour = "2883" (last 4 of 607311512883)
     *   - bankCode = "IPPB"
     */
    private fun parseUpiMandate(message: String): ParsedTransaction? {
        val amount = extractAmount(message) ?: return null
        if (amount <= 0.0) return null

        val payee = MANDATE_PAYEE_REGEX.find(message)?.groupValues?.get(1)?.trim()
        val startDate = MANDATE_START_DATE_REGEX.find(message)?.groupValues?.get(1)
        val endDate = MANDATE_END_DATE_REGEX.find(message)?.groupValues?.get(1)

        // Extract long account number (e.g., 607311512883) → last 4 = "2883"
        val accountLast4 = extractAccountLastFour(message)

        // Extract bank code like "IPPB"
        val bankCode = MANDATE_BANK_CODE_REGEX.find(message)?.groupValues?.get(1)?.trim()

        // Build a human-readable note for storage
        val note = buildString {
            append("UPI AutoPay Mandate")
            if (payee != null) append(" → $payee")
            if (startDate != null && endDate != null) append(" | $startDate–$endDate")
            if (bankCode != null) append(" | Bank: $bankCode")
        }

        return ParsedTransaction(
            amount = amount,
            type = TransactionType.MANDATE,
            rawMessage = message,
            availableBalance = null,
            accountLastFour = accountLast4,
            upiRefId = null,
            merchantName = payee,
            mandateStartDate = startDate,
            mandateEndDate = endDate,
            mandateBankCode = bankCode,
            mandateNote = note,
            timestamp = System.currentTimeMillis()
        )
    }

    /**
     * Detects whether the message describes an expense or income transaction.
     */
    private fun detectTransactionType(message: String): TransactionType? {
        val lowerMessage = message.lowercase()

        val hasExpense = EXPENSE_KEYWORDS.any { lowerMessage.contains(it) }
        val hasIncome = INCOME_KEYWORDS.any { lowerMessage.contains(it) }

        if (hasExpense && hasIncome) {
            if (lowerMessage.contains("refund")) return TransactionType.INCOME
            return TransactionType.EXPENSE
        }

        return when {
            hasExpense -> TransactionType.EXPENSE
            hasIncome -> TransactionType.INCOME
            else -> null
        }
    }

    /**
     * Extracts the monetary amount from the message text.
     * Tries 4 regex patterns in priority order, returns the first match.
     */
    private fun extractAmount(message: String): Double? {
        for (pattern in AMOUNT_PATTERNS) {
            val match = pattern.find(message)
            if (match != null) {
                val rawAmount = match.groupValues[1]
                val amount = rawAmount.replace(",", "").toDoubleOrNull()
                if (amount != null && amount > 0) return amount
            }
        }
        return null
    }

    /**
     * Extracts the available balance from the message, if mentioned.
     */
    private fun extractBalance(message: String): Double? {
        val match = BALANCE_REGEX.find(message) ?: return null
        return match.groupValues[1].replace(",", "").toDoubleOrNull()
    }

    /**
     * Extracts the last 4 digits of the account/card number using 3 patterns tried in order:
     *
     * Pattern A: "A/c XX1234" → "1234"     (standard bank SMS format)
     * Pattern B: "- 607311512883 -" → "2883" (dash-wrapped long number)
     * Pattern C: bare long number "607311512883" → "2883"
     */
    fun extractAccountLastFour(message: String): String? {
        // Pattern A: standard "A/c XX1234", "card ending 5678", etc.
        ACCOUNT_REGEX_STANDARD.find(message)?.let {
            return it.groupValues[1]
        }

        // Pattern B: dash-wrapped long number "- 607311512883 -IPPB"
        ACCOUNT_REGEX_DASH_NUMBER.find(message)?.let { match ->
            val number = match.groupValues[1]
            if (number.length >= 4) return number.takeLast(4)
        }

        // Pattern C: bare long account number (9–18 digits) anywhere in message
        ACCOUNT_REGEX_BARE_LONG.find(message)?.let { match ->
            val number = match.groupValues[1]
            if (number.length >= 9) return number.takeLast(4)
        }

        return null
    }

    /**
     * Extracts UPI reference ID from the message.
     */
    private fun extractUpiRef(message: String): String? {
        val match = UPI_REF_REGEX.find(message) ?: return null
        return match.groupValues[1]
    }

    /**
     * Extracts merchant/payee name from the message.
     */
    private fun extractMerchant(message: String): String? {
        val match = MERCHANT_REGEX.find(message) ?: return null
        val name = match.groupValues[1].trim()
        val noiseWords = setOf("your", "the", "a", "an", "for", "on", "in")
        return if (name.lowercase() in noiseWords || name.length < 2) null else name
    }
}

/**
 * Represents the type of bank transaction.
 */
enum class TransactionType {
    /** Money debited — user spent money. */
    EXPENSE,
    /** Money credited — user received money. */
    INCOME,
    /** UPI AutoPay mandate setup — recurring payment authorized. */
    MANDATE
}

/**
 * Data class holding the result of parsing a bank SMS message.
 *
 * @property amount The transaction amount (e.g., 1200.50).
 * @property type Whether this is an EXPENSE, INCOME, or MANDATE.
 * @property rawMessage The original SMS text for reference/debugging.
 * @property availableBalance The balance mentioned in the SMS, if any.
 * @property accountLastFour Last 4 digits of account number extracted from SMS.
 * @property upiRefId UPI reference ID, if present.
 * @property merchantName Merchant or payee name, if detected.
 * @property mandateStartDate Start date of UPI mandate (DDMMYY), if type=MANDATE.
 * @property mandateEndDate End date of UPI mandate (DDMMYY), if type=MANDATE.
 * @property mandateBankCode Bank code from mandate SMS (e.g., "IPPB"), if type=MANDATE.
 * @property mandateNote Human-readable mandate summary note.
 * @property timestamp Epoch milliseconds when the transaction was parsed.
 */
data class ParsedTransaction(
    val amount: Double,
    val type: TransactionType,
    val rawMessage: String,
    val availableBalance: Double? = null,
    val accountLastFour: String? = null,
    val upiRefId: String? = null,
    val merchantName: String? = null,
    // Mandate-specific fields (only populated when type == MANDATE)
    val mandateStartDate: String? = null,
    val mandateEndDate: String? = null,
    val mandateBankCode: String? = null,
    val mandateNote: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)
