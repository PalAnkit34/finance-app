package com.finfree.app.presentation.screens.family

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finfree.app.data.local.dao.FamilyInviteDao
import com.finfree.app.data.local.entity.FamilyInviteEntity
import com.finfree.app.data.notifications.FamilyInviteStoreService
import com.finfree.app.data.preferences.FamilyPreferences
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class InviteUiState(
    val pendingInvite: FamilyInviteEntity? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

@HiltViewModel
class InviteViewModel @Inject constructor(
    private val familyInviteDao: FamilyInviteDao,
    private val familyPreferences: FamilyPreferences,
    private val inviteStoreService: FamilyInviteStoreService
) : ViewModel() {

    private val _uiState = MutableStateFlow(InviteUiState())
    val uiState: StateFlow<InviteUiState> = _uiState.asStateFlow()

    init { checkForPendingInvite() }

    private fun checkForPendingInvite() {
        viewModelScope.launch {
            val pending = familyInviteDao.getPendingIncomingInvite()
            _uiState.update { it.copy(pendingInvite = pending) }
        }
    }

    fun acceptInvite(invite: FamilyInviteEntity, enteredCode: String) {
        // Validate: entered code must match the inviter's fromCode
        if (enteredCode.trim().uppercase() != invite.fromCode.trim().uppercase()) {
            _uiState.update { it.copy(errorMessage = "Code doesn't match. Try again.") }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            try {
                val myName = FirebaseAuth.getInstance().currentUser?.displayName ?: "User"
                val myCode = familyPreferences.userUniqueCodeFlow.firstOrNull()
                    ?: familyPreferences.getUserUniqueCode()
                inviteStoreService.acceptInvite(invite, myName, myCode)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        pendingInvite = null,
                        successMessage = "You've joined ${invite.fromName}'s family!"
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Failed: ${e.message}") }
            }
        }
    }

    fun rejectInvite(invite: FamilyInviteEntity) {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            try {
                val myName = FirebaseAuth.getInstance().currentUser?.displayName ?: "User"
                inviteStoreService.rejectInvite(invite, myName)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        pendingInvite = null,
                        successMessage = "Invite declined."
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Failed: ${e.message}") }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
