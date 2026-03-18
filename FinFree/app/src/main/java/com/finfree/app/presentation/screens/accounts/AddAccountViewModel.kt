package com.finfree.app.presentation.screens.accounts

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finfree.app.data.local.dao.AccountDao
import com.finfree.app.data.local.entity.AccountEntity
import com.finfree.app.data.sms.BankSenderIds
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class AddAccountViewModel @Inject constructor(
    private val accountDao: AccountDao,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    // --- Form State ---
    private val _accountName = MutableStateFlow("")
    val accountName = _accountName.asStateFlow()

    private val _accountType = MutableStateFlow("Bank")
    val accountType = _accountType.asStateFlow()

    private val _customType = MutableStateFlow("")
    val customType = _customType.asStateFlow()

    private val _balance = MutableStateFlow("")
    val balance = _balance.asStateFlow()

    private val _selectedIcon = MutableStateFlow("🏦")
    val selectedIcon = _selectedIcon.asStateFlow()

    private val _selectedColor = MutableStateFlow("#FF4CAF50") // Default to Emerald
    val selectedColor = _selectedColor.asStateFlow()

    private val _autoTracking = MutableStateFlow(false)
    val autoTracking = _autoTracking.asStateFlow()

    private val _senderIds = MutableStateFlow<List<String>>(emptyList())
    val senderIds = _senderIds.asStateFlow()

    private val _currentSenderInput = MutableStateFlow("")
    val currentSenderInput = _currentSenderInput.asStateFlow()

    // --- Dynamic Form States ---
    private val _bankSubType = MutableStateFlow("Savings")
    val bankSubType = _bankSubType.asStateFlow()
    
    private val _linkedBankName = MutableStateFlow("")
    val linkedBankName = _linkedBankName.asStateFlow()
    
    private val _upiId = MutableStateFlow("")
    val upiId = _upiId.asStateFlow()
    
    private val _walletProvider = MutableStateFlow("PhonePe")
    val walletProvider = _walletProvider.asStateFlow()
    
    private val _linkedPhoneNumber = MutableStateFlow("")
    val linkedPhoneNumber = _linkedPhoneNumber.asStateFlow()
    
    private val _totalCreditLimit = MutableStateFlow("")
    val totalCreditLimit = _totalCreditLimit.asStateFlow()
    
    private val _expiryDate = MutableStateFlow("")
    val expiryDate = _expiryDate.asStateFlow()
    
    private val _billingCycleDate = MutableStateFlow("")
    val billingCycleDate = _billingCycleDate.asStateFlow()
    
    private val _last4Digits = MutableStateFlow("")
    val last4Digits = _last4Digits.asStateFlow()
    
    private val _assetCategory = MutableStateFlow("Investment")
    val assetCategory = _assetCategory.asStateFlow()
    
    private val _lastReconciled = MutableStateFlow("")
    val lastReconciled = _lastReconciled.asStateFlow()

    private val _bankAccountLast4 = MutableStateFlow("")
    val bankAccountLast4 = _bankAccountLast4.asStateFlow()

    // --- Auto-prefill from SMS scan navigation (one-click onboarding) ---
    init {
        val prefillName = savedStateHandle.get<String>("prefillBankName")
        val prefillSenderIds = savedStateHandle.get<String>("prefillSenderIds")
        val prefillType = savedStateHandle.get<String>("prefillType")

        if (!prefillName.isNullOrBlank()) {
            _accountName.value = prefillName
            _accountType.value = prefillType ?: "Bank"
            _autoTracking.value = true

            if (!prefillSenderIds.isNullOrBlank()) {
                _senderIds.value = prefillSenderIds.split(",").map { it.trim() }.filter { it.isNotEmpty() }
            }
        }
    }

    // --- Intent/Events ---
    fun setAccountName(name: String) { _accountName.value = name }
    fun setAccountType(type: String) {
        _accountType.value = type
        if (type != "Other") _customType.value = ""
    }
    fun setCustomType(type: String) { _customType.value = type }
    fun setBalance(amount: String) {
        // Allow only digits and optional single decimal point
        if (amount.isEmpty() || amount.matches(Regex("^\\d*\\.?\\d*$"))) {
            _balance.value = amount
        }
    }
    fun setSelectedIcon(icon: String) { _selectedIcon.value = icon }
    fun setSelectedColor(color: String) { _selectedColor.value = color }
    fun setAutoTracking(enabled: Boolean) { 
        _autoTracking.value = enabled 
        if (!enabled) {
            _senderIds.value = emptyList()
            _currentSenderInput.value = ""
        }
    }

    fun setCurrentSenderInput(input: String) {
        _currentSenderInput.value = input.uppercase().replace(" ", "")
    }

    // Dynamic fields Setters
    fun setBankSubType(subType: String) { _bankSubType.value = subType }
    fun setLinkedBankName(name: String) { _linkedBankName.value = name }
    fun setUpiId(id: String) { _upiId.value = id }
    fun setWalletProvider(provider: String) { _walletProvider.value = provider }
    fun setLinkedPhoneNumber(phone: String) { _linkedPhoneNumber.value = phone }
    fun setTotalCreditLimit(limit: String) {
        if (limit.isEmpty() || limit.matches(Regex("^\\d*\\.?\\d*$"))) {
            _totalCreditLimit.value = limit
        }
    }
    fun setExpiryDate(date: String) { _expiryDate.value = date }
    fun setBillingCycleDate(date: String) { _billingCycleDate.value = date }
    fun setLast4Digits(digits: String) {
        if (digits.length <= 4 && digits.all { it.isDigit() }) {
            _last4Digits.value = digits
        }
    }
    fun setAssetCategory(category: String) { _assetCategory.value = category }
    fun setLastReconciled(date: String) { _lastReconciled.value = date }
    fun setBankAccountLast4(digits: String) {
        // Only allow up to 4 numeric digits
        if (digits.length <= 4 && digits.all { it.isDigit() }) {
            _bankAccountLast4.value = digits
        }
    }

    fun addSenderId() {
        val input = _currentSenderInput.value.trim()
        if (input.isNotEmpty() && !_senderIds.value.contains(input)) {
            _senderIds.value = _senderIds.value + input
            _currentSenderInput.value = ""
        }
    }

    fun removeSenderId(id: String) {
        _senderIds.value = _senderIds.value.filter { it != id }
    }

    /**
     * Attempts to save the current account to the database.
     * Returns true if successful (navigates back), false if validation failed.
     */
    fun saveAccount(onSuccess: () -> Unit) {
        val name = _accountName.value.trim()
        val type = if (_accountType.value == "Other") _customType.value.trim() else _accountType.value
        val bal = _balance.value.toDoubleOrNull()

        // Validation
        if (name.isEmpty() || type.isEmpty() || bal == null) {
            return
        }

        viewModelScope.launch {
            // Build the JSON extra details based on the selected type
            val jsonObj = JSONObject()
            when (type) {
                "Bank" -> {
                    jsonObj.put("bankSubType", _bankSubType.value)
                    jsonObj.put("linkedBankName", _linkedBankName.value)
                }
                "Cash" -> {
                    jsonObj.put("lastReconciled", _lastReconciled.value)
                }
                "UPI" -> {
                    jsonObj.put("linkedBankName", _linkedBankName.value)
                    jsonObj.put("upiId", _upiId.value)
                }
                "Wallet" -> {
                    jsonObj.put("walletProvider", _walletProvider.value)
                    jsonObj.put("linkedPhoneNumber", _linkedPhoneNumber.value)
                }
                "Credit Card" -> {
                    jsonObj.put("totalCreditLimit", _totalCreditLimit.value)
                    jsonObj.put("expiryDate", _expiryDate.value)
                    jsonObj.put("billingCycleDate", _billingCycleDate.value)
                    jsonObj.put("last4Digits", _last4Digits.value)
                }
                else -> { // Other / Asset
                    jsonObj.put("assetCategory", _assetCategory.value)
                }
            }

            // Auto-populate sender IDs from BankSenderIds if user hasn't manually entered any
            val finalSenderIds = if (_senderIds.value.isEmpty()) {
                BankSenderIds.getSenderIdsString(name)
            } else {
                _senderIds.value.joinToString(",")
            }

            // Auto-enable tracking if sender IDs are available
            val finalAutoTracking = _autoTracking.value || finalSenderIds.isNotBlank()

            val entity = AccountEntity(
                id = UUID.randomUUID().toString(),
                userId = "current_user",
                name = name,
                type = type,
                balance = bal,
                icon = _selectedIcon.value,
                color = _selectedColor.value,
                autoTracking = finalAutoTracking,
                senderIds = finalSenderIds,
                extraDetails = jsonObj.toString(),
                createdAt = LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME),
                accountLastFour = _bankAccountLast4.value.trim()
            )
            
            accountDao.insertAccount(entity)
            onSuccess()
        }
    }
}
