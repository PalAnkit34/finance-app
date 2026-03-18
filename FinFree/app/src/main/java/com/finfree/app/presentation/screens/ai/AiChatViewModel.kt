package com.finfree.app.presentation.screens.ai

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finfree.app.data.ai.FinFreeDataSnapshot
import com.finfree.app.data.auth.FirebaseAuthHelper
import com.finfree.app.data.remote.GeminiAIService
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import javax.inject.Inject

data class AiChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val text: String,
    val isFromUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

data class AiChatUiState(
    val messages: List<AiChatMessage> = emptyList(),
    val isTyping: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class AiChatViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val authHelper: FirebaseAuthHelper
) : ViewModel() {

    private val _uiState = MutableStateFlow(AiChatUiState())
    val uiState: StateFlow<AiChatUiState> = _uiState.asStateFlow()

    private val historyFile: File
        get() = File(context.filesDir, "ai_chat_history.json")

    init {
        viewModelScope.launch {
            val loaded = withContext(Dispatchers.IO) { loadHistory() }
            if (loaded.isEmpty()) {
                // First launch — add greeting
                val userName = authHelper.currentUser?.displayName?.split(" ")?.firstOrNull() ?: "there"
                val greeting = AiChatMessage(
                    text = "Namaste $userName! 🙏 I am your FinFree AI Coach. I can analyze your expenses, goals, and accounts to give you personalized financial advice. How can I help you today?",
                    isFromUser = false
                )
                _uiState.update { it.copy(messages = listOf(greeting)) }
                withContext(Dispatchers.IO) { saveHistory(listOf(greeting)) }
            } else {
                _uiState.update { it.copy(messages = loaded) }
            }
        }
    }

    fun sendMessage(text: String) {
        if (text.isBlank()) return

        // 1. Add user message
        val userMsg = AiChatMessage(text = text, isFromUser = true)
        val updatedMessages = _uiState.value.messages + userMsg
        _uiState.update { it.copy(messages = updatedMessages, isTyping = true, error = null) }

        viewModelScope.launch {
            try {
                // 2. Generate JSON Context Snapshot on-the-fly
                val userId = authHelper.currentUser?.uid ?: run {
                    _uiState.update { it.copy(isTyping = false) }
                    return@launch
                }
                FinFreeDataSnapshot.save(context, userId)
                val contextData = FinFreeDataSnapshot.readAsSummary(context)

                // 3. Prepare conversation history for Gemini (last 10 messages)
                val history = _uiState.value.messages
                    .takeLast(10)
                    .map {
                        GeminiAIService.Message(
                            role = if (it.isFromUser) "user" else "assistant",
                            content = it.text
                        )
                    }

                // 4. Call Gemini AI API with context
                val responseText = GeminiAIService.chat(
                    userMessage = text,
                    conversationHistory = history,
                    contextData = contextData
                )

                // 5. Add AI response to UI and persist
                val aiMsg = AiChatMessage(text = responseText, isFromUser = false)
                val allMessages = _uiState.value.messages + aiMsg
                _uiState.update { it.copy(messages = allMessages) }
                withContext(Dispatchers.IO) { saveHistory(allMessages) }

            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message ?: "Failed to get response") }
                val errMsg = AiChatMessage(
                    text = "Oops! Something went wrong connecting to my brain. 🧠 Please try again.",
                    isFromUser = false
                )
                val allMessages = _uiState.value.messages + errMsg
                _uiState.update { it.copy(messages = allMessages) }
                withContext(Dispatchers.IO) { saveHistory(allMessages) }
            } finally {
                _uiState.update { it.copy(isTyping = false) }
            }
        }
    }

    /** Clears all chat history (for a "New Chat" action) */
    fun clearHistory() {
        viewModelScope.launch {
            _uiState.update { it.copy(messages = emptyList()) }
            withContext(Dispatchers.IO) { historyFile.delete() }
            // Re-add greeting
            val userName = authHelper.currentUser?.displayName?.split(" ")?.firstOrNull() ?: "there"
            val greeting = AiChatMessage(
                text = "Namaste $userName! 🙏 I am your FinFree AI Coach. How can I help?",
                isFromUser = false
            )
            _uiState.update { it.copy(messages = listOf(greeting)) }
            withContext(Dispatchers.IO) { saveHistory(listOf(greeting)) }
        }
    }

    // ─── Persistence helpers ─────────────────────────────────────────────

    private fun saveHistory(messages: List<AiChatMessage>) {
        try {
            val arr = JSONArray()
            messages.forEach { msg ->
                arr.put(JSONObject().apply {
                    put("id", msg.id)
                    put("text", msg.text)
                    put("isFromUser", msg.isFromUser)
                    put("timestamp", msg.timestamp)
                })
            }
            historyFile.writeText(arr.toString())
        } catch (e: Exception) {
            // No-op — history just won't persist this session
        }
    }

    private fun loadHistory(): List<AiChatMessage> {
        return try {
            if (!historyFile.exists()) return emptyList()
            val arr = JSONArray(historyFile.readText())
            (0 until arr.length()).map { i ->
                val obj = arr.getJSONObject(i)
                AiChatMessage(
                    id = obj.getString("id"),
                    text = obj.getString("text"),
                    isFromUser = obj.getBoolean("isFromUser"),
                    timestamp = obj.getLong("timestamp")
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
}

