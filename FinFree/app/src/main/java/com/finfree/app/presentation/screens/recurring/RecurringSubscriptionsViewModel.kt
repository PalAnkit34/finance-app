package com.finfree.app.presentation.screens.recurring

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finfree.app.data.auth.FirebaseAuthHelper
import com.finfree.app.data.local.entity.RecurringSubscriptionEntity
import com.finfree.app.data.repository.RecurringSubscriptionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject
import java.time.LocalDate
import java.time.ZoneOffset

data class RecurringSubscriptionsUiState(
    val digitalSubscriptions: List<RecurringSubscriptionEntity> = emptyList(),
    val essentialBills: List<RecurringSubscriptionEntity> = emptyList(),
    val totalRecurring: Int = 0,
    val totalSpent: Int = 0,
    val isLoading: Boolean = true
)

@HiltViewModel
class RecurringSubscriptionsViewModel @Inject constructor(
    private val repository: RecurringSubscriptionRepository,
    private val authHelper: FirebaseAuthHelper
) : ViewModel() {

    private val userId get() = authHelper.currentUser?.uid ?: ""

    private val _uiState = MutableStateFlow(RecurringSubscriptionsUiState())
    val uiState: StateFlow<RecurringSubscriptionsUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            repository.getDigitalSubscriptions(userId).collect { digital ->
                _uiState.update { it.copy(digitalSubscriptions = digital, isLoading = false) }
                recalculateTotals()
            }
        }
        viewModelScope.launch {
            repository.getEssentialBills(userId).collect { essential ->
                _uiState.update { it.copy(essentialBills = essential) }
                recalculateTotals()
            }
        }
    }

    private fun recalculateTotals() {
        val all = _uiState.value.digitalSubscriptions + _uiState.value.essentialBills
        val totalAmount = all.sumOf { it.amount }
        val totalSpent = all.filter { it.status == "paid" }.sumOf { it.amount }
        _uiState.update { it.copy(totalRecurring = totalAmount, totalSpent = totalSpent) }
    }

    fun addSubscription(
        name: String, amount: Int, type: String, dueDateMillis: Long, payeeVpa: String = "", note: String = ""
    ) {
        if (userId.isEmpty()) return
        viewModelScope.launch {
            val entity = RecurringSubscriptionEntity(
                id = UUID.randomUUID().toString(),
                userId = userId,
                name = name,
                amount = amount,
                type = type,
                dueDateMillis = dueDateMillis,
                isAutoPayEnabled = false,
                status = "pending",
                payeeVpa = payeeVpa,
                transactionNote = note,
                lastPaidDateMillis = null,
                createdAtMillis = System.currentTimeMillis()
            )
            repository.insertOrUpdateSubscription(entity)
        }
    }

    fun toggleAutoPay(subscription: RecurringSubscriptionEntity, enabled: Boolean) {
        viewModelScope.launch {
            repository.insertOrUpdateSubscription(subscription.copy(isAutoPayEnabled = enabled))
        }
    }

    fun markAsPaid(subscription: RecurringSubscriptionEntity) {
        viewModelScope.launch {
            repository.insertOrUpdateSubscription(
                subscription.copy(status = "paid", lastPaidDateMillis = System.currentTimeMillis())
            )
        }
    }

    fun deleteSubscription(id: String) {
        viewModelScope.launch {
            repository.deleteSubscription(id)
        }
    }
}
