package com.finfree.app.data.sms

/**
 * Auto-categorizes UPI transactions based on merchant name or UPI ID.
 * Maps known merchants to budget categories.
 */
object AutoCategorizer {

    private val CATEGORY_KEYWORDS = mapOf(
        "Food" to listOf(
            "swiggy", "zomato", "dominos", "mcdonalds", "kfc", "pizzahut",
            "burger king", "subway", "starbucks", "dunkin", "haldiram",
            "restaurant", "cafe", "dhaba", "biryani", "food"
        ),
        "Groceries" to listOf(
            "bigbasket", "blinkit", "zepto", "jiomart", "dmart",
            "more supermarket", "reliance fresh", "spencer", "grofers",
            "instamart", "grocery", "vegetables", "fruits", "kirana"
        ),
        "Transport" to listOf(
            "uber", "ola", "rapido", "metro", "irctc", "redbus",
            "makemytrip", "goibibo", "yatra", "cleartrip",
            "petrol", "fuel", "hp fuel", "iocl", "bpcl",
            "fastag", "toll", "parking"
        ),
        "Shopping" to listOf(
            "amazon", "flipkart", "myntra", "ajio", "meesho", "nykaa",
            "tatacliq", "snapdeal", "shopclues", "firstcry",
            "decathlon", "croma", "reliance digital", "vijay sales"
        ),
        "Phone" to listOf(
            "jio", "airtel", "vodafone", "idea", "bsnl", "vi prepaid",
            "recharge"
        ),
        "WiFi" to listOf(
            "broadband", "hathway", "act fibernet", "tata play fiber",
            "jio fiber", "airtel xstream"
        ),
        "Electricity" to listOf(
            "electricity", "bescom", "msedcl", "tata power", "adani electricity",
            "torrent power", "bses", "cesc", "uppcl", "discom"
        ),
        "Entertainment" to listOf(
            "netflix", "hotstar", "prime video", "youtube premium",
            "spotify", "gaana", "apple music", "jiocinema",
            "bookmyshow", "pvr", "inox", "cinepolis"
        ),
        "Health" to listOf(
            "1mg", "pharmeasy", "netmeds", "apollo", "practo",
            "hospital", "clinic", "doctor", "pharmacy", "medical"
        ),
        "Education" to listOf(
            "udemy", "coursera", "unacademy", "byju", "vedantu",
            "school", "college", "tuition", "coaching"
        ),
        "Rent" to listOf(
            "rent", "housing", "nobroker", "magicbricks"
        ),
        "Subscription" to listOf(
            "subscription", "membership", "premium", "plan renewal"
        )
    )

    /**
     * Categorize a transaction by merchant name and/or UPI ID.
     *
     * @param merchantName Display name of the merchant (from notification text).
     * @param upiId Optional UPI ID (e.g., merchant@ybl).
     * @return Best-matching budget category, or "Uncategorized".
     */
    fun categorize(merchantName: String, upiId: String? = null): String {
        val combined = "${merchantName.lowercase()} ${upiId?.lowercase() ?: ""}"

        // Find category with most keyword matches for better accuracy
        var bestCategory = "Uncategorized"
        var bestScore = 0

        for ((category, keywords) in CATEGORY_KEYWORDS) {
            val score = keywords.count { combined.contains(it) }
            if (score > bestScore) {
                bestScore = score
                bestCategory = category
            }
        }

        return bestCategory
    }

    /**
     * Extract UPI ID from transaction text.
     * Matches patterns like "name@ybl", "merchant@okicici", "shop@paytm"
     */
    fun extractUpiId(text: String): String? {
        val upiRegex = Regex("""([a-zA-Z0-9._-]+@[a-zA-Z0-9]+)""")
        return upiRegex.find(text)?.value
    }

    /**
     * Extract merchant name from UPI notification text.
     * Handles patterns like "Paid to MERCHANT_NAME" or "Payment to MERCHANT"
     */
    fun extractMerchantName(text: String): String? {
        val patterns = listOf(
            Regex("""(?:paid|payment|sent)\s+(?:to|for)\s+(.+?)(?:\s+(?:on|via|using|$))""", RegexOption.IGNORE_CASE),
            Regex("""(?:received|credited)\s+(?:from)\s+(.+?)(?:\s+(?:on|via|in|$))""", RegexOption.IGNORE_CASE),
            Regex("""(?:to|from)\s+([A-Z][A-Za-z0-9\s&.'-]+?)(?:\s+(?:on|via|ref|$))""")
        )

        for (pattern in patterns) {
            val match = pattern.find(text)
            if (match != null) {
                return match.groupValues[1].trim()
            }
        }
        return null
    }
}
