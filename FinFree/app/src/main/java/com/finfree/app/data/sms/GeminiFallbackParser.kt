package com.finfree.app.data.sms

import android.content.Context
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

/**
 * GeminiFallbackParser — Uses Firebase AI (Gemini) to parse complex bank SMS
 * messages that the regex-based BankSmsParser cannot handle.
 *
 * Flow:
 * 1. BankSmsParser.parse() returns null (regex failed)
 * 2. GeminiFallbackParser.parse() sends SMS text to Gemini
 * 3. Gemini returns structured JSON with transaction details
 * 4. JSON is mapped to ParsedTransaction
 *
 * Uses Firebase Vertex AI SDK (firebase-ai dependency).
 */
object GeminiFallbackParser {

    private const val TAG = "GeminiFallbackParser"

    private val model by lazy {
        Firebase.ai(backend = GenerativeBackend.googleAI())
            .generativeModel(
                modelName = "gemini-2.0-flash",
                generationConfig = generationConfig {
                    temperature = 0.1f
                    maxOutputTokens = 256
                }
            )
    }

    private val SYSTEM_PROMPT = """
You are a bank SMS parser for Indian bank transaction messages.
Extract the following from the given SMS message and return ONLY valid JSON:

{
  "type": "EXPENSE" or "INCOME",
  "amount": number (e.g., 1200.50),
  "account_last_four": "1234" or null,
  "upi_ref": "123456789012" or null,
  "merchant": "Swiggy" or null,
  "balance": number or null
}

Rules:
- EXPENSE = money debited/spent/withdrawn/paid/purchased
- INCOME = money credited/received/deposited/refunded
- Amount must be positive
- Extract account last 4 digits from patterns like "A/c XX1234", "card ending 5678"
- Extract UPI reference from "UPI Ref 123456789012"  
- Extract merchant/payee name from "to AMAZON", "at Swiggy", "paid to Zomato"
- If you cannot parse, return: {"error": "unparseable"}
- Return ONLY JSON, no explanation
""".trimIndent()

    /**
     * Parses a bank SMS using Gemini AI.
     *
     * @param message The raw SMS text that regex couldn't parse.
     * @return ParsedTransaction if Gemini successfully parses, null otherwise.
     */
    suspend fun parse(message: String): ParsedTransaction? = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Sending to Gemini AI: ${message.take(80)}...")

            val prompt = "$SYSTEM_PROMPT\n\nSMS Message:\n$message"
            val response = model.generateContent(prompt)
            val text = response.text?.trim() ?: return@withContext null

            Log.d(TAG, "Gemini response: $text")

            // Extract JSON from response (handle markdown code blocks)
            val jsonStr = text
                .removePrefix("```json")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()

            val json = JSONObject(jsonStr)

            // Check for error
            if (json.has("error")) {
                Log.w(TAG, "Gemini couldn't parse: ${json.getString("error")}")
                return@withContext null
            }

            // Map JSON → ParsedTransaction
            val typeStr = json.optString("type", "")
            val type = when (typeStr.uppercase()) {
                "EXPENSE" -> TransactionType.EXPENSE
                "INCOME" -> TransactionType.INCOME
                else -> return@withContext null
            }

            val amount = json.optDouble("amount", 0.0)
            if (amount <= 0.0) return@withContext null

            ParsedTransaction(
                amount = amount,
                type = type,
                rawMessage = message,
                availableBalance = json.optDouble("balance").takeIf { !it.isNaN() },
                accountLastFour = json.optString("account_last_four").takeIf { it.isNotBlank() && it != "null" },
                upiRefId = json.optString("upi_ref").takeIf { it.isNotBlank() && it != "null" },
                merchantName = json.optString("merchant").takeIf { it.isNotBlank() && it != "null" },
                timestamp = System.currentTimeMillis()
            )
        } catch (e: Exception) {
            Log.e(TAG, "Gemini parsing failed", e)
            null
        }
    }
}
