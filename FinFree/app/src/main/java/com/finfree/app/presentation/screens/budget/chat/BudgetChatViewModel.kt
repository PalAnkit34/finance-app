package com.finfree.app.presentation.screens.budget.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finfree.app.data.local.dao.BudgetDao
import com.finfree.app.data.local.entity.BudgetEntity
import com.finfree.app.data.notifications.NotificationScheduler
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.UUID
import javax.inject.Inject

// ======================== DATA MODELS ========================

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis(),
    val widget: MessageWidget? = null
)

sealed class MessageWidget {
    data class BudgetTable(val items: List<BudgetLineItem>, val isEditable: Boolean = true) : MessageWidget()
    data class TransportPassTable(val modes: List<TransportMode>) : MessageWidget()
}

data class BudgetLineItem(
    val id: String = UUID.randomUUID().toString(),
    val category: String,
    val emoji: String,
    val amount: Int,
    val color: String = "#10B981"
)

data class TransportMode(
    val name: String,
    val passPrice: Int = 0,
    val expiryDate: String = ""
)

data class ChipOption(
    val label: String,
    val emoji: String = "",
    val value: String = label
)

enum class InputType {
    CHIPS, TEXT, NUMBER, DATE, MULTI_SELECT, NONE, TRANSPORT_PASS
}

// ======================== DECISION TREE STEPS ========================

enum class BudgetStep {
    BUDGET_TYPE,           // Normal or Specific
    LIVING_SITUATION,      // Married / Single
    HOUSING_TYPE,          // With Family / Alone
    HOUSING_OWNERSHIP,     // Own / Rented
    RENT_AMOUNT,           // Enter rent
    ELECTRICITY_BILL,      // Average / past 3 months
    PHONE_PROVIDER,        // Jio / Airtel / Vi / BSNL
    PHONE_PLAN_PRICE,      // Enter plan price
    PHONE_EXPIRY_DATE,     // Expiry date for reminder
    WIFI_USAGE,            // Yes / No
    WIFI_PROVIDER,         // Enter provider
    WIFI_PRICE,            // Enter price
    TRANSPORT_TYPE,        // Own Vehicle / Public
    VEHICLE_TYPE,          // 2-wheeler / 4-wheeler
    FUEL_EXPENSE,          // Enter fuel cost
    PUBLIC_TRANSPORT_MODES,// Multi-select: Bus, Train, Metro
    TRANSPORT_PASS_DETAILS,// Pass price + expiry per mode
    BUDGET_PREVIEW,        // Show editable table
    SPECIFIC_PROMPT,       // User types prompt
    AI_THINKING,           // AI generating budget
    SPECIFIC_PREVIEW,      // AI-generated budget table
    COMPLETED              // Done
}

// ======================== UI STATE ========================

data class ChatUiState(
    val messages: List<ChatMessage> = emptyList(),
    val currentStep: BudgetStep = BudgetStep.BUDGET_TYPE,
    val progress: Float = 0f,
    val chipOptions: List<ChipOption> = emptyList(),
    val inputType: InputType = InputType.CHIPS,
    val showSkip: Boolean = true,
    val isAiThinking: Boolean = false,
    val budgetPreview: List<BudgetLineItem>? = null,
    val selectedTransportModes: List<String> = emptyList(),
    val transportPassData: List<TransportMode> = emptyList(),
    val answers: Map<String, Any> = emptyMap(),
    val isSessionMode: String = "normal" // "normal" or "specific"
)

// ======================== VIEWMODEL ========================

@HiltViewModel
class BudgetChatViewModel @Inject constructor(
    private val budgetDao: BudgetDao
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    private val totalNormalSteps = 12 // approximate for progress bar

    private val generativeModel by lazy {
        Firebase.ai(backend = GenerativeBackend.googleAI())
            .generativeModel("gemini-2.0-flash")
    }

    init {
        startConversation()
    }

    private fun startConversation() {
        addAiMessage("👋 Hey! Let's create your budget. What type of budget would you like?")
        _uiState.update {
            it.copy(
                currentStep = BudgetStep.BUDGET_TYPE,
                chipOptions = listOf(
                    ChipOption("Normal Monthly Budget", "📅"),
                    ChipOption("Specific Budget", "🎯")
                ),
                inputType = InputType.CHIPS,
                progress = 0f
            )
        }
    }

    fun onUserResponse(value: String) {
        addUserMessage(value)
        val state = _uiState.value

        when (state.currentStep) {
            BudgetStep.BUDGET_TYPE -> handleBudgetType(value)
            BudgetStep.LIVING_SITUATION -> handleLivingSituation(value)
            BudgetStep.HOUSING_TYPE -> handleHousingType(value)
            BudgetStep.HOUSING_OWNERSHIP -> handleHousingOwnership(value)
            BudgetStep.RENT_AMOUNT -> handleRentAmount(value)
            BudgetStep.ELECTRICITY_BILL -> handleElectricityBill(value)
            BudgetStep.PHONE_PROVIDER -> handlePhoneProvider(value)
            BudgetStep.PHONE_PLAN_PRICE -> handlePhonePlanPrice(value)
            BudgetStep.PHONE_EXPIRY_DATE -> handlePhoneExpiryDate(value)
            BudgetStep.WIFI_USAGE -> handleWifiUsage(value)
            BudgetStep.WIFI_PROVIDER -> handleWifiProvider(value)
            BudgetStep.WIFI_PRICE -> handleWifiPrice(value)
            BudgetStep.TRANSPORT_TYPE -> handleTransportType(value)
            BudgetStep.VEHICLE_TYPE -> handleVehicleType(value)
            BudgetStep.FUEL_EXPENSE -> handleFuelExpense(value)
            BudgetStep.PUBLIC_TRANSPORT_MODES -> { /* handled by onMultiSelectDone */ }
            BudgetStep.SPECIFIC_PROMPT -> handleSpecificPrompt(value)
            else -> {}
        }
    }

    fun onSkipStep() {
        val state = _uiState.value
        addUserMessage("Skipped")
        // Move to next logical step based on current
        when (state.currentStep) {
            BudgetStep.RENT_AMOUNT -> moveToElectricity()
            BudgetStep.ELECTRICITY_BILL -> moveToPhone()
            BudgetStep.PHONE_PROVIDER -> moveToWifi()
            BudgetStep.PHONE_PLAN_PRICE -> moveToWifi()
            BudgetStep.PHONE_EXPIRY_DATE -> moveToWifi()
            BudgetStep.WIFI_USAGE -> moveToTransport()
            BudgetStep.WIFI_PROVIDER -> moveToTransport()
            BudgetStep.WIFI_PRICE -> moveToTransport()
            BudgetStep.TRANSPORT_TYPE -> moveToBudgetPreview()
            BudgetStep.VEHICLE_TYPE -> moveToBudgetPreview()
            BudgetStep.FUEL_EXPENSE -> moveToBudgetPreview()
            BudgetStep.PUBLIC_TRANSPORT_MODES -> moveToBudgetPreview()
            BudgetStep.TRANSPORT_PASS_DETAILS -> moveToBudgetPreview()
            else -> {} // can't skip certain steps
        }
    }

    fun onMultiSelectDone(selectedModes: List<String>) {
        addUserMessage(selectedModes.joinToString(", "))
        saveAnswer("transport_modes", selectedModes)
        _uiState.update { it.copy(selectedTransportModes = selectedModes) }

        if (selectedModes.isEmpty()) {
            moveToBudgetPreview()
        } else {
            // Ask for pass price and expiry for each mode
            val modes = selectedModes.map { TransportMode(name = it) }
            _uiState.update { it.copy(transportPassData = modes) }
            addAiMessage("Great! Please enter the pass price and expiry date for each transport mode.")
            _uiState.update {
                it.copy(
                    currentStep = BudgetStep.TRANSPORT_PASS_DETAILS,
                    inputType = InputType.TRANSPORT_PASS,
                    progress = progressFor(BudgetStep.TRANSPORT_PASS_DETAILS)
                )
            }
        }
    }

    fun onTransportPassSubmit(passes: List<TransportMode>) {
        saveAnswer("transport_passes", passes)
        _uiState.update { it.copy(transportPassData = passes) }

        // Schedule reminders for each pass
        for (pass in passes) {
            if (pass.expiryDate.isNotBlank()) {
                saveAnswer("reminder_${pass.name}", pass.expiryDate)
            }
        }

        addUserMessage(passes.joinToString("\n") { "${it.name}: ₹${it.passPrice}, Expiry: ${it.expiryDate}" })
        moveToBudgetPreview()
    }

    fun onBudgetItemEdit(itemId: String, newAmount: Int) {
        val current = _uiState.value.budgetPreview ?: return
        val updated = current.map { if (it.id == itemId) it.copy(amount = newAmount) else it }
        _uiState.update { it.copy(budgetPreview = updated) }
    }

    fun onConfirmBudget() {
        val items = _uiState.value.budgetPreview ?: return
        viewModelScope.launch {
            val currentMonth = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"))
            for (item in items) {
                if (item.amount > 0) {
                    budgetDao.insertBudget(
                        BudgetEntity(
                            id = UUID.randomUUID().toString(),
                            userId = "current_user",
                            category = item.category,
                            emoji = item.emoji,
                            color = item.color,
                            amount = item.amount,
                            month = currentMonth
                        )
                    )
                }
            }
            addAiMessage("✅ Your budget has been saved! You can view it in the Budget Overview.")
            _uiState.update { it.copy(currentStep = BudgetStep.COMPLETED, inputType = InputType.NONE, progress = 1f) }
        }
    }

    // ======================== STEP HANDLERS ========================

    private fun handleBudgetType(value: String) {
        if (value.contains("Normal", ignoreCase = true)) {
            _uiState.update { it.copy(isSessionMode = "normal") }
            saveAnswer("budget_type", "normal")
            addAiMessage("Great! Let's set up your monthly budget. First, tell me about your living situation:")
            _uiState.update {
                it.copy(
                    currentStep = BudgetStep.LIVING_SITUATION,
                    chipOptions = listOf(
                        ChipOption("Married", "💑"),
                        ChipOption("Single", "🧑")
                    ),
                    inputType = InputType.CHIPS,
                    progress = progressFor(BudgetStep.LIVING_SITUATION)
                )
            }
        } else {
            _uiState.update { it.copy(isSessionMode = "specific") }
            saveAnswer("budget_type", "specific")
            addAiMessage("Awesome! Tell me what you're budgeting for. For example: \"Goa trip for 3 days\" or \"Wedding in December\"")
            _uiState.update {
                it.copy(
                    currentStep = BudgetStep.SPECIFIC_PROMPT,
                    chipOptions = emptyList(),
                    inputType = InputType.TEXT,
                    progress = 0.3f,
                    showSkip = false
                )
            }
        }
    }

    private fun handleLivingSituation(value: String) {
        saveAnswer("living_situation", value)
        addAiMessage("Do you live with family or on your own?")
        _uiState.update {
            it.copy(
                currentStep = BudgetStep.HOUSING_TYPE,
                chipOptions = listOf(
                    ChipOption("With Family", "👨‍👩‍👧"),
                    ChipOption("Alone", "🏠")
                ),
                inputType = InputType.CHIPS,
                progress = progressFor(BudgetStep.HOUSING_TYPE)
            )
        }
    }

    private fun handleHousingType(value: String) {
        saveAnswer("housing_type", value)
        if (value.contains("Alone", ignoreCase = true)) {
            addAiMessage("Is your place owned or rented?")
            _uiState.update {
                it.copy(
                    currentStep = BudgetStep.HOUSING_OWNERSHIP,
                    chipOptions = listOf(
                        ChipOption("Own House", "🏡"),
                        ChipOption("Rented", "🔑")
                    ),
                    inputType = InputType.CHIPS,
                    progress = progressFor(BudgetStep.HOUSING_OWNERSHIP)
                )
            }
        } else {
            // Lives with family, skip housing cost
            moveToElectricity()
        }
    }

    private fun handleHousingOwnership(value: String) {
        saveAnswer("housing_ownership", value)
        if (value.contains("Rented", ignoreCase = true)) {
            addAiMessage("How much is your monthly rent? (₹)")
            _uiState.update {
                it.copy(
                    currentStep = BudgetStep.RENT_AMOUNT,
                    chipOptions = emptyList(),
                    inputType = InputType.NUMBER,
                    progress = progressFor(BudgetStep.RENT_AMOUNT)
                )
            }
        } else {
            // Own house, skip rent
            moveToElectricity()
        }
    }

    private fun handleRentAmount(value: String) {
        val amount = value.replace(",", "").replace("₹", "").trim().toIntOrNull() ?: 0
        saveAnswer("rent_amount", amount)
        moveToElectricity()
    }

    private fun moveToElectricity() {
        addAiMessage("💡 What's your average monthly electricity bill? (You can enter average or past 3 months)")
        _uiState.update {
            it.copy(
                currentStep = BudgetStep.ELECTRICITY_BILL,
                chipOptions = emptyList(),
                inputType = InputType.NUMBER,
                progress = progressFor(BudgetStep.ELECTRICITY_BILL)
            )
        }
    }

    private fun handleElectricityBill(value: String) {
        val amount = value.replace(",", "").replace("₹", "").trim().toIntOrNull() ?: 0
        saveAnswer("electricity_bill", amount)
        moveToPhone()
    }

    private fun moveToPhone() {
        addAiMessage("📱 Which mobile provider do you use?")
        _uiState.update {
            it.copy(
                currentStep = BudgetStep.PHONE_PROVIDER,
                chipOptions = listOf(
                    ChipOption("Jio", "📶"),
                    ChipOption("Airtel", "📶"),
                    ChipOption("Vi", "📶"),
                    ChipOption("BSNL", "📶")
                ),
                inputType = InputType.CHIPS,
                progress = progressFor(BudgetStep.PHONE_PROVIDER)
            )
        }
    }

    private fun handlePhoneProvider(value: String) {
        saveAnswer("phone_provider", value)
        addAiMessage("How much is your monthly/recharge plan? (₹)")
        _uiState.update {
            it.copy(
                currentStep = BudgetStep.PHONE_PLAN_PRICE,
                chipOptions = emptyList(),
                inputType = InputType.NUMBER,
                progress = progressFor(BudgetStep.PHONE_PLAN_PRICE)
            )
        }
    }

    private fun handlePhonePlanPrice(value: String) {
        val amount = value.replace(",", "").replace("₹", "").trim().toIntOrNull() ?: 0
        saveAnswer("phone_plan_price", amount)
        addAiMessage("📅 When does your current plan expire? (Select date for auto-reminder)")
        _uiState.update {
            it.copy(
                currentStep = BudgetStep.PHONE_EXPIRY_DATE,
                chipOptions = emptyList(),
                inputType = InputType.DATE,
                progress = progressFor(BudgetStep.PHONE_EXPIRY_DATE)
            )
        }
    }

    private fun handlePhoneExpiryDate(value: String) {
        saveAnswer("phone_expiry_date", value)
        // TODO: Schedule push notification 1 day before expiry via NotificationScheduler
        moveToWifi()
    }

    private fun moveToWifi() {
        addAiMessage("📡 Do you have a WiFi connection at home?")
        _uiState.update {
            it.copy(
                currentStep = BudgetStep.WIFI_USAGE,
                chipOptions = listOf(
                    ChipOption("Yes", "✅"),
                    ChipOption("No", "❌")
                ),
                inputType = InputType.CHIPS,
                progress = progressFor(BudgetStep.WIFI_USAGE)
            )
        }
    }

    private fun handleWifiUsage(value: String) {
        saveAnswer("has_wifi", value)
        if (value.contains("Yes", ignoreCase = true)) {
            addAiMessage("Which WiFi provider do you use?")
            _uiState.update {
                it.copy(
                    currentStep = BudgetStep.WIFI_PROVIDER,
                    chipOptions = listOf(
                        ChipOption("Jio Fiber", "🌐"),
                        ChipOption("Airtel Xstream", "🌐"),
                        ChipOption("ACT Fibernet", "🌐"),
                        ChipOption("BSNL Fiber", "🌐"),
                        ChipOption("Other", "🌐")
                    ),
                    inputType = InputType.CHIPS,
                    progress = progressFor(BudgetStep.WIFI_PROVIDER)
                )
            }
        } else {
            moveToTransport()
        }
    }

    private fun handleWifiProvider(value: String) {
        saveAnswer("wifi_provider", value)
        addAiMessage("How much is your monthly WiFi bill? (₹)")
        _uiState.update {
            it.copy(
                currentStep = BudgetStep.WIFI_PRICE,
                chipOptions = emptyList(),
                inputType = InputType.NUMBER,
                progress = progressFor(BudgetStep.WIFI_PRICE)
            )
        }
    }

    private fun handleWifiPrice(value: String) {
        val amount = value.replace(",", "").replace("₹", "").trim().toIntOrNull() ?: 0
        saveAnswer("wifi_price", amount)
        moveToTransport()
    }

    private fun moveToTransport() {
        addAiMessage("🚗 How do you usually commute?")
        _uiState.update {
            it.copy(
                currentStep = BudgetStep.TRANSPORT_TYPE,
                chipOptions = listOf(
                    ChipOption("Own Vehicle", "🏍️"),
                    ChipOption("Public Transport", "🚌")
                ),
                inputType = InputType.CHIPS,
                progress = progressFor(BudgetStep.TRANSPORT_TYPE)
            )
        }
    }

    private fun handleTransportType(value: String) {
        saveAnswer("transport_type", value)
        if (value.contains("Own", ignoreCase = true)) {
            addAiMessage("What type of vehicle?")
            _uiState.update {
                it.copy(
                    currentStep = BudgetStep.VEHICLE_TYPE,
                    chipOptions = listOf(
                        ChipOption("2-Wheeler", "🏍️"),
                        ChipOption("4-Wheeler", "🚗")
                    ),
                    inputType = InputType.CHIPS,
                    progress = progressFor(BudgetStep.VEHICLE_TYPE)
                )
            }
        } else {
            addAiMessage("Select all the transport modes you use:")
            _uiState.update {
                it.copy(
                    currentStep = BudgetStep.PUBLIC_TRANSPORT_MODES,
                    chipOptions = listOf(
                        ChipOption("Bus", "🚌"),
                        ChipOption("Train", "🚆"),
                        ChipOption("Metro", "🚇")
                    ),
                    inputType = InputType.MULTI_SELECT,
                    progress = progressFor(BudgetStep.PUBLIC_TRANSPORT_MODES)
                )
            }
        }
    }

    private fun handleVehicleType(value: String) {
        saveAnswer("vehicle_type", value)
        addAiMessage("How much do you spend on fuel per month? (₹)")
        _uiState.update {
            it.copy(
                currentStep = BudgetStep.FUEL_EXPENSE,
                chipOptions = emptyList(),
                inputType = InputType.NUMBER,
                progress = progressFor(BudgetStep.FUEL_EXPENSE)
            )
        }
    }

    private fun handleFuelExpense(value: String) {
        val amount = value.replace(",", "").replace("₹", "").trim().toIntOrNull() ?: 0
        saveAnswer("fuel_expense", amount)
        moveToBudgetPreview()
    }

    private fun moveToBudgetPreview() {
        val answers = _uiState.value.answers
        val items = mutableListOf<BudgetLineItem>()

        // Build budget from answers
        val rent = (answers["rent_amount"] as? Int) ?: 0
        if (rent > 0) items.add(BudgetLineItem(category = "Rent", emoji = "🏠", amount = rent, color = "#EF4444"))

        val electricity = (answers["electricity_bill"] as? Int) ?: 0
        if (electricity > 0) items.add(BudgetLineItem(category = "Electricity", emoji = "💡", amount = electricity, color = "#F59E0B"))

        val phonePlan = (answers["phone_plan_price"] as? Int) ?: 0
        if (phonePlan > 0) items.add(BudgetLineItem(category = "Phone", emoji = "📱", amount = phonePlan, color = "#8B5CF6"))

        val wifi = (answers["wifi_price"] as? Int) ?: 0
        if (wifi > 0) items.add(BudgetLineItem(category = "WiFi", emoji = "📡", amount = wifi, color = "#06B6D4"))

        val fuel = (answers["fuel_expense"] as? Int) ?: 0
        if (fuel > 0) items.add(BudgetLineItem(category = "Fuel", emoji = "⛽", amount = fuel, color = "#10B981"))

        // Add transport passes
        val passes = _uiState.value.transportPassData
        for (pass in passes) {
            if (pass.passPrice > 0) {
                items.add(BudgetLineItem(category = "${pass.name} Pass", emoji = "🎫", amount = pass.passPrice, color = "#6366F1"))
            }
        }

        // Add common categories with suggested amounts
        if (items.none { it.category == "Food" }) items.add(BudgetLineItem(category = "Food", emoji = "🍽️", amount = 5000, color = "#F97316"))
        if (items.none { it.category == "Groceries" }) items.add(BudgetLineItem(category = "Groceries", emoji = "🛒", amount = 3000, color = "#22C55E"))
        if (items.none { it.category == "Shopping" }) items.add(BudgetLineItem(category = "Shopping", emoji = "🛍️", amount = 2000, color = "#EC4899"))
        if (items.none { it.category == "Entertainment" }) items.add(BudgetLineItem(category = "Entertainment", emoji = "🎬", amount = 1000, color = "#A855F7"))
        if (items.none { it.category == "Health" }) items.add(BudgetLineItem(category = "Health", emoji = "🏥", amount = 1000, color = "#14B8A6"))

        addAiMessage("Here's your budget breakdown! You can edit any amount before confirming:")
        _uiState.update {
            it.copy(
                currentStep = BudgetStep.BUDGET_PREVIEW,
                budgetPreview = items,
                inputType = InputType.NONE,
                progress = 0.95f,
                showSkip = false,
                messages = it.messages + ChatMessage(
                    text = "",
                    isUser = false,
                    widget = MessageWidget.BudgetTable(items)
                )
            )
        }
    }

    // ======================== SPECIFIC BUDGET (AI) ========================

    private fun handleSpecificPrompt(value: String) {
        saveAnswer("specific_prompt", value)
        _uiState.update { it.copy(isAiThinking = true, progress = 0.5f) }

        viewModelScope.launch {
            try {
                val prompt = """
                    You are a personal finance assistant. The user wants to create a specific budget for: "$value"
                    
                    First, ask 2-3 short counter-questions to understand the budget better.
                    Format your response as:
                    QUESTIONS:
                    1. [question]
                    2. [question]
                    3. [question] (optional)
                    
                    Keep questions short and specific. Use Indian Rupee context.
                """.trimIndent()

                val response = generativeModel.generateContent(prompt)
                val responseText = response.text ?: "Could you tell me more about your plans?"

                _uiState.update { it.copy(isAiThinking = false) }
                addAiMessage(responseText)
                addAiMessage("Once you answer these, I'll create a detailed budget for you! Type your answers below:")
                _uiState.update {
                    it.copy(
                        currentStep = BudgetStep.AI_THINKING,
                        inputType = InputType.TEXT,
                        progress = 0.6f
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isAiThinking = false) }
                addAiMessage("I'll generate a budget based on what you've told me. Let me work on it...")
                generateAiBudget(value, "")
            }
        }
    }

    fun onAiFollowUpResponse(value: String) {
        addUserMessage(value)
        val prompt = _uiState.value.answers["specific_prompt"] as? String ?: ""
        _uiState.update { it.copy(isAiThinking = true, progress = 0.75f) }
        generateAiBudget(prompt, value)
    }

    private fun generateAiBudget(originalPrompt: String, followUpAnswers: String) {
        viewModelScope.launch {
            try {
                val prompt = """
                    Create a detailed budget breakdown for: "$originalPrompt"
                    Additional context from user: "$followUpAnswers"
                    
                    Return ONLY a JSON array of budget items in this exact format, nothing else:
                    [
                        {"category": "category_name", "emoji": "emoji", "amount": amount_in_inr, "color": "#hex_color"},
                        ...
                    ]
                    
                    Use realistic Indian Rupee amounts. Include 5-12 categories.
                    Colors should be distinct hex colors for each category.
                """.trimIndent()

                val response = generativeModel.generateContent(prompt)
                val responseText = response.text ?: "[]"

                // Parse JSON response
                val items = parseAiBudgetResponse(responseText)

                _uiState.update { it.copy(isAiThinking = false) }

                if (items.isNotEmpty()) {
                    addAiMessage("Here's your personalized budget! Edit any amounts before confirming:")
                    _uiState.update {
                        it.copy(
                            currentStep = BudgetStep.SPECIFIC_PREVIEW,
                            budgetPreview = items,
                            inputType = InputType.NONE,
                            progress = 0.9f,
                            showSkip = false,
                            messages = it.messages + ChatMessage(
                                text = "",
                                isUser = false,
                                widget = MessageWidget.BudgetTable(items)
                            )
                        )
                    }
                } else {
                    addAiMessage("I had trouble generating the budget. Let me try with a simpler breakdown.")
                    val fallback = generateFallbackBudget(originalPrompt)
                    _uiState.update {
                        it.copy(
                            currentStep = BudgetStep.SPECIFIC_PREVIEW,
                            budgetPreview = fallback,
                            inputType = InputType.NONE,
                            progress = 0.9f,
                            messages = it.messages + ChatMessage(
                                text = "",
                                isUser = false,
                                widget = MessageWidget.BudgetTable(fallback)
                            )
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isAiThinking = false) }
                val fallback = generateFallbackBudget(originalPrompt)
                addAiMessage("Here's a suggested budget based on your description:")
                _uiState.update {
                    it.copy(
                        currentStep = BudgetStep.SPECIFIC_PREVIEW,
                        budgetPreview = fallback,
                        inputType = InputType.NONE,
                        progress = 0.9f,
                        messages = it.messages + ChatMessage(
                            text = "",
                            isUser = false,
                            widget = MessageWidget.BudgetTable(fallback)
                        )
                    )
                }
            }
        }
    }

    private fun parseAiBudgetResponse(json: String): List<BudgetLineItem> {
        return try {
            // Extract JSON array from response (AI might include extra text)
            val arrayStart = json.indexOf('[')
            val arrayEnd = json.lastIndexOf(']')
            if (arrayStart < 0 || arrayEnd < 0) return emptyList()

            val cleanJson = json.substring(arrayStart, arrayEnd + 1)
            val items = mutableListOf<BudgetLineItem>()

            // Simple JSON parsing without additional library
            val regex = Regex("""\{[^}]+\}""")
            regex.findAll(cleanJson).forEach { match ->
                val obj = match.value
                val category = Regex(""""category"\s*:\s*"([^"]+)"""").find(obj)?.groupValues?.get(1) ?: return@forEach
                val emoji = Regex(""""emoji"\s*:\s*"([^"]+)"""").find(obj)?.groupValues?.get(1) ?: "📦"
                val amount = Regex(""""amount"\s*:\s*(\d+)""").find(obj)?.groupValues?.get(1)?.toIntOrNull() ?: 0
                val color = Regex(""""color"\s*:\s*"([^"]+)"""").find(obj)?.groupValues?.get(1) ?: "#10B981"
                items.add(BudgetLineItem(category = category, emoji = emoji, amount = amount, color = color))
            }
            items
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun generateFallbackBudget(prompt: String): List<BudgetLineItem> {
        // Generic travel budget fallback
        val lower = prompt.lowercase()
        return when {
            lower.contains("trip") || lower.contains("travel") || lower.contains("vacation") -> listOf(
                BudgetLineItem(category = "Travel", emoji = "✈️", amount = 8000, color = "#3B82F6"),
                BudgetLineItem(category = "Accommodation", emoji = "🏨", amount = 6000, color = "#8B5CF6"),
                BudgetLineItem(category = "Food", emoji = "🍽️", amount = 4000, color = "#F97316"),
                BudgetLineItem(category = "Activities", emoji = "🎯", amount = 3000, color = "#10B981"),
                BudgetLineItem(category = "Shopping", emoji = "🛍️", amount = 2000, color = "#EC4899"),
                BudgetLineItem(category = "Miscellaneous", emoji = "📦", amount = 2000, color = "#6B7280")
            )
            lower.contains("wedding") || lower.contains("marriage") -> listOf(
                BudgetLineItem(category = "Venue", emoji = "🏛️", amount = 100000, color = "#EF4444"),
                BudgetLineItem(category = "Catering", emoji = "🍽️", amount = 80000, color = "#F97316"),
                BudgetLineItem(category = "Outfits", emoji = "👗", amount = 50000, color = "#EC4899"),
                BudgetLineItem(category = "Decoration", emoji = "🎊", amount = 30000, color = "#A855F7"),
                BudgetLineItem(category = "Photography", emoji = "📸", amount = 25000, color = "#8B5CF6"),
                BudgetLineItem(category = "Gifts", emoji = "🎁", amount = 15000, color = "#10B981"),
                BudgetLineItem(category = "Miscellaneous", emoji = "📦", amount = 20000, color = "#6B7280")
            )
            else -> listOf(
                BudgetLineItem(category = "Primary", emoji = "📋", amount = 10000, color = "#3B82F6"),
                BudgetLineItem(category = "Secondary", emoji = "📦", amount = 5000, color = "#10B981"),
                BudgetLineItem(category = "Miscellaneous", emoji = "🔖", amount = 3000, color = "#6B7280")
            )
        }
    }

    // ======================== HELPERS ========================

    private fun addAiMessage(text: String) {
        _uiState.update {
            it.copy(messages = it.messages + ChatMessage(text = text, isUser = false))
        }
    }

    private fun addUserMessage(text: String) {
        _uiState.update {
            it.copy(messages = it.messages + ChatMessage(text = text, isUser = true))
        }
    }

    private fun saveAnswer(key: String, value: Any) {
        _uiState.update { it.copy(answers = it.answers + (key to value)) }
    }

    private fun progressFor(step: BudgetStep): Float {
        val stepIndex = BudgetStep.entries.indexOf(step).toFloat()
        return (stepIndex / totalNormalSteps).coerceIn(0f, 1f)
    }
}
