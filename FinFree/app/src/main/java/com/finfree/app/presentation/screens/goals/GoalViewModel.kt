package com.finfree.app.presentation.screens.goals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finfree.app.data.local.dao.GoalContributionDao
import com.finfree.app.data.local.dao.GoalDao
import com.finfree.app.data.local.entity.GoalEntity
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class GoalViewModel @Inject constructor(
    private val goalDao: GoalDao,
    private val contributionDao: GoalContributionDao
) : ViewModel() {

    private val userId: String
        get() = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    // ── All goals from Room DB for current user ────────────────────
    val uiState: StateFlow<GoalUiState> =
        goalDao.getGoals(userId)
            .map { goals ->
                val active    = goals.filter { it.status != "completed" }
                val totalCur  = active.sumOf { it.currentAmount }
                val totalTgt  = active.sumOf { it.targetAmount }
                val progress  = if (totalTgt > 0) (totalCur / totalTgt).toFloat() else 0f
                GoalUiState(
                    activeGoals         = active,
                    overallGoalProgress = progress
                )
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GoalUiState())

    // ── Selected goal + contributions ──────────────────────────────
    private val _selectedGoalId = MutableStateFlow<String?>(null)

    val selectedGoalContributions = _selectedGoalId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList())
            else contributionDao.getContributionsForGoal(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectGoal(goal: GoalEntity) {
        val remaining      = goal.targetAmount - goal.currentAmount
        val daysRemaining  = ((goal.deadlineMillis - System.currentTimeMillis()) / 86_400_000L).coerceAtLeast(1)
        val monthsLeft     = (daysRemaining / 30).coerceAtLeast(1)
        val requiredMonthly = remaining / monthsLeft
        val insight        = "Save ₹${String.format("%.0f", requiredMonthly)} more monthly to hit target on time."

        _selectedGoalId.value = goal.id

        _extraState.value = _extraState.value.copy(
            selectedGoal      = goal,
            projectionInsight = insight
        )
    }

    private val _extraState = MutableStateFlow(GoalExtraState())
    val extraState: StateFlow<GoalExtraState> = _extraState.asStateFlow()

    fun clearSelection() {
        _selectedGoalId.value = null
        _extraState.value = GoalExtraState()
    }

    // ── Add a new goal ─────────────────────────────────────────────
    fun addGoal(
        name: String,
        targetAmount: Double,
        iconKey: String = "savings",
        deadlineMillis: Long = System.currentTimeMillis() + 31_536_000_000L
    ) {
        val uid = userId
        if (uid.isBlank()) return

        viewModelScope.launch {
            goalDao.insertGoal(
                GoalEntity(
                    id            = UUID.randomUUID().toString(),
                    userId        = uid,
                    name          = name,
                    targetAmount  = targetAmount,
                    currentAmount = 0.0,
                    deadlineMillis = deadlineMillis,
                    categoryId    = iconKey,
                    icon          = iconKey,
                    targetDate    = null
                )
            )
        }
    }

    // ── Delete a goal ──────────────────────────────────────────────
    fun deleteGoal(goal: GoalEntity) {
        viewModelScope.launch { goalDao.deleteGoal(goal) }
    }
}

/** Separate state for selected goal (projection, contributions) */
data class GoalExtraState(
    val selectedGoal: GoalEntity? = null,
    val projectionInsight: String? = null
)
