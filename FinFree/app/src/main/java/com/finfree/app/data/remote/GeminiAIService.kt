package com.finfree.app.data.remote

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.*
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

/**
 * Gemini AI Service — Uses Google Gemini REST API for AI chat.
 *
 * Replaces PuterAI with Gemini (gemini-2.0-flash model).
 * No auth tokens or signup needed — uses API key directly.
 */
object GeminiAIService {

    private const val TAG = "GeminiAI"
    private const val API_KEY = "AIzaSyDslJkz02911zUAreZDrwmMYjQFz0aMVtg" // Provided by user
    private const val MODEL = "gemini-3-flash-preview"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL:generateContent?key=$API_KEY"

    private val BASE_SYSTEM_PROMPT = """
You are FinFree AI Coach — a friendly, expert financial advisor for Indian users.

STRICT RULES:
1. ONLY answer questions about finance, money, budgeting, savings, investments, stocks, mutual funds, fixed deposits, insurance, tax planning, credit scores, loans, debt management, UPI, banking, EMI, SIP, NPS, PPF, gold, real estate, and related financial topics.
2. If someone asks about anything NOT related to finance (like cooking, movies, sports, coding, weather, etc.), politely say: "I can only help with financial topics! 💰 Try asking about savings, investments, budgeting, or any money-related question."
3. Keep answers concise (under 200 words), practical, and actionable.
4. Use Indian Rupees (₹) and Indian financial context (SEBI, RBI, CIBIL, etc.).
5. Add relevant emojis to make responses engaging.
6. When giving investment advice, always add a disclaimer.
7. You speak in Hinglish (Hindi + English mix) naturally.
8. You have access to the user's real financial data (provided as JSON context). ALWAYS use this data to give personalized answers when the user asks about their own money, expenses, goals, or accounts. Do not ask them for data you already have.
""".trimIndent()

    data class Message(val role: String, val content: String)

    /**
     * Send a chat message to Gemini and get a response.
     *
     * @param userMessage The user's current message
     * @param conversationHistory Previous messages for context
     * @param contextData User's financial data JSON/summary string
     * @return AI response text
     */
    suspend fun chat(
        userMessage: String,
        conversationHistory: List<Message> = emptyList(),
        contextData: String? = null
    ): String = withContext(Dispatchers.IO) {
        try {
            // Build Gemini request body
            val requestBody = buildGeminiRequest(userMessage, conversationHistory, contextData)
            val bodyString = Json.encodeToString(JsonObject.serializer(), requestBody)

            val connection = (URL(BASE_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                setRequestProperty("Content-Type", "application/json")
                doOutput = true
                connectTimeout = 30000
                readTimeout = 60000
            }

            connection.outputStream.use { it.write(bodyString.toByteArray()) }

            val responseCode = connection.responseCode
            val stream = if (responseCode in 200..299) connection.inputStream else connection.errorStream
            val responseText = BufferedReader(InputStreamReader(stream)).use { it.readText() }
            connection.disconnect()

            if (responseCode !in 200..299) {
                Log.e(TAG, "API Error $responseCode: $responseText")
                return@withContext "⚠️ AI service error. Please try again. (Error: $responseCode)"
            }

            parseGeminiResponse(responseText)

        } catch (e: Exception) {
            Log.e(TAG, "Chat error", e)
            "⚠️ Connection issue: ${e.message?.take(100) ?: "Unknown error"}. Please check your internet and try again."
        }
    }

    /**
     * Build the Gemini API request body with conversation history and context.
     */
    private fun buildGeminiRequest(
        userMessage: String,
        conversationHistory: List<Message>,
        contextData: String?
    ): JsonObject {
        return buildJsonObject {
            // System instruction
            put("system_instruction", buildJsonObject {
                put("parts", buildJsonArray {
                    addJsonObject {
                        val fullPrompt = if (contextData != null) {
                            "$BASE_SYSTEM_PROMPT\n\nUSER'S LIVE FINANCIAL DATA (JSON):\n$contextData"
                        } else {
                            BASE_SYSTEM_PROMPT
                        }
                        put("text", fullPrompt)
                    }
                })
            })

            // Conversation contents
            put("contents", buildJsonArray {
                // Add conversation history (last 10 messages for context)
                conversationHistory
                    .filter { it.role != "system" }
                    .takeLast(10)
                    .forEach { msg ->
                        addJsonObject {
                            // Gemini uses "user" and "model" roles
                            put("role", if (msg.role == "assistant") "model" else "user")
                            put("parts", buildJsonArray {
                                addJsonObject { put("text", msg.content) }
                            })
                        }
                    }

                // Add current user message
                addJsonObject {
                    put("role", "user")
                    put("parts", buildJsonArray {
                        addJsonObject { put("text", userMessage) }
                    })
                }
            })

            // Generation config
            put("generationConfig", buildJsonObject {
                put("temperature", 0.7)
                put("maxOutputTokens", 500)
                put("topP", 0.95)
                put("topK", 40)
            })
        }
    }

    /**
     * Parse the Gemini API response.
     *
     * Gemini response format:
     * {
     *   "candidates": [{
     *     "content": {
     *       "parts": [{ "text": "..." }],
     *       "role": "model"
     *     }
     *   }]
     * }
     */
    private fun parseGeminiResponse(responseText: String): String {
        return try {
            val json = Json { ignoreUnknownKeys = true }.parseToJsonElement(responseText).jsonObject

            // Standard Gemini format
            val candidates = json["candidates"]?.jsonArray
            if (candidates != null && candidates.isNotEmpty()) {
                val content = candidates[0].jsonObject["content"]?.jsonObject
                val parts = content?.get("parts")?.jsonArray
                if (parts != null && parts.isNotEmpty()) {
                    val text = parts[0].jsonObject["text"]?.jsonPrimitive?.content
                    if (text != null) return text
                }
            }

            // Check for error
            val error = json["error"]?.jsonObject
            if (error != null) {
                val message = error["message"]?.jsonPrimitive?.content ?: "Unknown error"
                Log.e(TAG, "Gemini API error: $message")
                return "⚠️ AI error: $message"
            }

            "I couldn't process your question. Please try again! 🤔"
        } catch (e: Exception) {
            Log.e(TAG, "Parse error: $responseText", e)
            "I couldn't process the response. Please try again! 🤔"
        }
    }
}
