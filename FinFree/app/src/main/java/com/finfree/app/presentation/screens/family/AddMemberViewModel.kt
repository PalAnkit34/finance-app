package com.finfree.app.presentation.screens.family

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finfree.app.data.repository.FamilyRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AddMemberUiState(
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val error: String? = null,
    val isPhoneRegistered: Boolean? = null,   // null = not checked yet
    val inviteSentSuccess: Boolean = false
)

@HiltViewModel
class AddMemberViewModel @Inject constructor(
    private val familyRepository: FamilyRepository
) : ViewModel() {

    // ─────────────────────────────────────────
    // Step 1 — Identity
    // ─────────────────────────────────────────
    private val _selectedAvatarKey = MutableStateFlow("person")
    val selectedAvatarKey = _selectedAvatarKey.asStateFlow()

    private val _name = MutableStateFlow("")
    val name = _name.asStateFlow()

    private val _relation = MutableStateFlow("Friend")
    val relation = _relation.asStateFlow()

    private val _phone = MutableStateFlow("")
    val phone = _phone.asStateFlow()

    // ─────────────────────────────────────────
    // Step 2 — Work Type
    // ─────────────────────────────────────────
    private val _workType = MutableStateFlow("Job")
    val workType = _workType.asStateFlow()

    // ─────────────────────────────────────────
    // Step 3 — Income Range
    // ─────────────────────────────────────────
    private val _incomeRange = MutableStateFlow("prefer_not")
    val incomeRange = _incomeRange.asStateFlow()

    // ─────────────────────────────────────────
    // UI State
    // ─────────────────────────────────────────
    private val _uiState = MutableStateFlow(AddMemberUiState())
    val uiState = _uiState.asStateFlow()

    // ─────────────────────────────────────────
    // Setters
    // ─────────────────────────────────────────
    fun setAvatarKey(key: String) { _selectedAvatarKey.value = key }
    fun setName(v: String) { _name.value = v }
    fun setRelation(v: String) { _relation.value = v }
    fun setPhone(v: String) {
        if (v.all { it.isDigit() } && v.length <= 10) _phone.value = v
    }
    fun setWorkType(v: String) { _workType.value = v }
    fun setIncomeRange(v: String) { _incomeRange.value = v }

    fun clearError() { _uiState.value = _uiState.value.copy(error = null) }

    // ─────────────────────────────────────────
    // Actions
    // ─────────────────────────────────────────

    /**
     * Creates the member locally (no invite). Status = "local".
     */
    fun createMember(onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val familyId = familyRepository.ensureFamilyId()
                familyRepository.setUserType("family")
                familyRepository.createLocalMember(
                    name = _name.value.trim(),
                    relation = _relation.value,
                    phone = _phone.value.trim(),
                    avatarIconKey = _selectedAvatarKey.value,
                    workType = _workType.value,
                    incomeRange = _incomeRange.value,
                    familyId = familyId
                )
                _uiState.value = _uiState.value.copy(isLoading = false, isSaved = true)
                onSuccess()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = e.message)
            }
        }
    }

    /**
     * Sends an invite to the member's phone.
     * In production this would call Firebase to lookup the phone and send a push notification.
     * For now it saves locally with status="invited".
     */
    fun inviteMember(
        inviterName: String,
        inviterPhone: String,
        onSuccess: (code: String) -> Unit,
        onNotRegistered: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val familyId = familyRepository.ensureFamilyId()
                familyRepository.setUserType("family")
                val myCode = familyRepository.getUserUniqueCode()

                // TODO: Replace with Firebase phone lookup
                // For now we simulate "registered" state based on phone length
                val isRegistered = _phone.value.length == 10

                if (!isRegistered) {
                    // Create local member, notify caller
                    familyRepository.createLocalMember(
                        name = _name.value.trim(),
                        relation = _relation.value,
                        phone = _phone.value.trim(),
                        avatarIconKey = _selectedAvatarKey.value,
                        workType = _workType.value,
                        incomeRange = _incomeRange.value,
                        familyId = familyId
                    )
                    _uiState.value = _uiState.value.copy(isLoading = false)
                    onNotRegistered()
                    return@launch
                }

                familyRepository.createInvitedMember(
                    name = _name.value.trim(),
                    relation = _relation.value,
                    phone = _phone.value.trim(),
                    avatarIconKey = _selectedAvatarKey.value,
                    workType = _workType.value,
                    incomeRange = _incomeRange.value,
                    familyId = familyId,
                    inviterCode = myCode,
                    inviterName = inviterName,
                    inviterPhone = inviterPhone
                )

                _uiState.value = _uiState.value.copy(isLoading = false, inviteSentSuccess = true)
                onSuccess(myCode)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = e.message)
            }
        }
    }

    val relations = listOf("Spouse", "Parent", "Child", "Sibling", "Friend", "Other")
    val workTypes  = listOf("Job", "Freelancer", "Gig Worker", "Student")
    val incomeRanges = listOf(
        "0-15000"       to "₹0 – ₹15,000",
        "15000-30000"   to "₹15,000 – ₹30,000",
        "30000-50000"   to "₹30,000 – ₹50,000",
        "50000-80000"   to "₹50,000 – ₹80,000",
        "80000-100000"  to "₹80,000 – ₹1,00,000",
        "prefer_not"    to "Prefer not to say"
    )

    val avatarOptions = listOf("person", "face", "boy", "girl", "elderly", "elder_woman")
}
