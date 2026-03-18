package com.finfree.app.presentation.screens.goals

import com.finfree.app.data.local.entity.GoalEntity

data class GoalUiState(
    val isLoading: Boolean = false,
    val activeGoals: List<GoalEntity> = emptyList(),
    val overallGoalProgress: Float = 0f  // 0.0 to 1.0
)
