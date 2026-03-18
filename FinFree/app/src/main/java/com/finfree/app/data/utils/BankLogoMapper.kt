package com.finfree.app.data.utils

import androidx.compose.ui.graphics.Color

/**
 * BankLogoMapper — Maps bank names to asset logo paths and auto-assigns card gradient colors.
 *
 * Bank logos are stored in assets/logos/{ifsc_code}/symbol.png
 * Wallet/Card network icons are stored in assets/logos/{name}-icon.svg
 */
object BankLogoMapper {

    // ===== BANK NAME → IFSC FOLDER =====
    private val bankNameToFolder = mapOf(
        // Public Sector
        "sbi" to "sbin", "state bank" to "sbin",
        "pnb" to "punb", "punjab national" to "punb",
        "bob" to "barb", "bank of baroda" to "barb",
        "boi" to "bkid", "bank of india" to "bkid",
        "canara" to "cnrb",
        "union bank" to "ubin",
        "indian bank" to "indb",
        "idbi" to "idib",
        "central bank" to "cbin",
        "iob" to "ioba", "indian overseas" to "ioba",
        // Private Sector
        "hdfc" to "hdfc",
        "icici" to "icic",
        "axis" to "utib",
        "kotak" to "kkbk",
        "yes bank" to "yesb",
        "indusind" to "ibkl",
        "idfc" to "idfb", "idfc first" to "idfb",
        "federal" to "fdrl",
        "rbl" to "ratn",
        "bandhan" to "bdbl",
        "au small" to "aubl", "au bank" to "aubl",
        // Foreign
        "hsbc" to "hdfc", // fallback
        "standard chartered" to "scbl",
        "citibank" to "ciub", "citi" to "ciub",
        // Payments
        "paytm" to "pytm",
        // Others
        "karnataka" to "karb",
        "south indian" to "sibl",
        "tamilnad" to "tmbl",
        "dcb" to "dcbl",
        "nainital" to "ntbl",
        "j&k" to "jaka", "jammu" to "jaka",
    )

    // ===== BANK-SPECIFIC GRADIENT COLORS =====
    private val bankGradients = mapOf(
        "sbin" to listOf(Color(0xFF1A237E), Color(0xFF0D47A1)),    // SBI Deep Blue
        "hdfc" to listOf(Color(0xFF00264D), Color(0xFF004080)),    // HDFC Dark Blue
        "icic" to listOf(Color(0xFFE65100), Color(0xFFBF360C)),    // ICICI Orange
        "utib" to listOf(Color(0xFF880E4F), Color(0xFF6A0028)),    // Axis Maroon
        "kkbk" to listOf(Color(0xFFE53935), Color(0xFFC62828)),    // Kotak Red
        "punb" to listOf(Color(0xFF1B5E20), Color(0xFF2E7D32)),    // PNB Green
        "barb" to listOf(Color(0xFFE65100), Color(0xFFBF360C)),    // BOB Orange
        "bkid" to listOf(Color(0xFF0D47A1), Color(0xFF1565C0)),    // BOI Blue
        "cnrb" to listOf(Color(0xFF1A237E), Color(0xFF283593)),    // Canara Blue
        "ubin" to listOf(Color(0xFF1B5E20), Color(0xFF388E3C)),    // Union Green
        "yesb" to listOf(Color(0xFF0D47A1), Color(0xFF1976D2)),    // Yes Blue
        "ibkl" to listOf(Color(0xFF1A237E), Color(0xFF303F9F)),    // IndusInd Indigo
        "idfb" to listOf(Color(0xFF880E4F), Color(0xFFAD1457)),    // IDFC Magenta
        "fdrl" to listOf(Color(0xFF1565C0), Color(0xFF1E88E5)),    // Federal Blue
        "ratn" to listOf(Color(0xFF4A148C), Color(0xFF6A1B9A)),    // RBL Purple
        "bdbl" to listOf(Color(0xFFE65100), Color(0xFFEF6C00)),    // Bandhan Orange
        "indb" to listOf(Color(0xFF0D47A1), Color(0xFF1976D2)),    // Indian Bank Blue
        "idib" to listOf(Color(0xFF1B5E20), Color(0xFF2E7D32)),    // IDBI Green
        "aubl" to listOf(Color(0xFF4A148C), Color(0xFF7B1FA2)),    // AU Purple
        "pytm" to listOf(Color(0xFF00227B), Color(0xFF003399)),    // Paytm Blue
        "scbl" to listOf(Color(0xFF006400), Color(0xFF228B22)),    // SCB Green
        "ciub" to listOf(Color(0xFF003366), Color(0xFF005599)),    // Citi Blue
    )

    // ===== TYPE-BASED FALLBACK GRADIENTS =====
    private val typeGradients = mapOf(
        "Bank" to listOf(Color(0xFF1A237E), Color(0xFF283593)),
        "Cash" to listOf(Color(0xFF1B5E20), Color(0xFF2E7D32)),
        "UPI" to listOf(Color(0xFF4A148C), Color(0xFF6A1B9A)),
        "Wallet" to listOf(Color(0xFFE65100), Color(0xFFEF6C00)),
        "Credit Card" to listOf(Color(0xFF212121), Color(0xFF424242)),
        "Other" to listOf(Color(0xFF263238), Color(0xFF37474F)),
    )

    // ===== WALLET → ICON =====
    private val walletIcons = mapOf(
        "phonepe" to "logos/phonepe-icon.svg",
        "gpay" to "logos/google-pay-icon.svg",
        "google pay" to "logos/google-pay-icon.svg",
        "paytm" to "logos/paytm-icon.svg",
    )

    // ===== CARD NETWORK → ICON =====
    private val cardNetworkIcons = mapOf(
        "visa" to "logos/visa-icon.svg",
        "mastercard" to "logos/master-card-icon.svg",
        "master card" to "logos/master-card-icon.svg",
        "rupay" to "logos/rupay-logo-icon.svg",
    )

    /**
     * Get the bank logo asset path from bank/account name.
     * Returns "logos/{folder}/symbol.png" or null if no match.
     */
    fun getBankLogoPath(bankName: String): String? {
        val lower = bankName.lowercase().trim()
        val folder = bankNameToFolder.entries.find { lower.contains(it.key) }?.value
        return folder?.let { "logos/$it/symbol.png" }
    }

    /**
     * Get wallet icon path (PhonePe, GPay, Paytm).
     */
    fun getWalletIconPath(walletName: String): String? {
        val lower = walletName.lowercase().trim()
        return walletIcons.entries.find { lower.contains(it.key) }?.value
    }

    /**
     * Get card network icon path (Visa, Mastercard, RuPay).
     */
    fun getCardNetworkIconPath(network: String): String? {
        val lower = network.lowercase().trim()
        return cardNetworkIcons.entries.find { lower.contains(it.key) }?.value
    }

    /**
     * Get the best logo path for any account based on type and name.
     */
    fun getLogoPath(accountName: String, accountType: String, extraDetails: String = "{}"): String? {
        return when (accountType) {
            "Wallet" -> {
                // Try wallet icon first, then bank logo
                getWalletIconPath(accountName)
                    ?: getWalletIconPath(extraDetails)
                    ?: getBankLogoPath(accountName)
            }
            "Credit Card" -> getBankLogoPath(accountName)
            else -> getBankLogoPath(accountName)
        }
    }

    /**
     * Get card network icon for Credit Card accounts.
     * Checks extraDetails JSON for "cardNetwork" field.
     */
    fun getNetworkIconPath(extraDetails: String): String? {
        val lower = extraDetails.lowercase()
        return cardNetworkIcons.entries.find { lower.contains(it.key) }?.value
    }

    /**
     * Get gradient colors for a bank card.
     * First tries bank-specific, then type-based fallback.
     */
    fun getGradient(bankName: String, accountType: String): List<Color> {
        val lower = bankName.lowercase().trim()
        // Try bank-specific gradient
        val folder = bankNameToFolder.entries.find { lower.contains(it.key) }?.value
        if (folder != null && bankGradients.containsKey(folder)) {
            return bankGradients[folder]!!
        }
        // Fallback to type-based
        return typeGradients[accountType] ?: typeGradients["Other"]!!
    }
}
