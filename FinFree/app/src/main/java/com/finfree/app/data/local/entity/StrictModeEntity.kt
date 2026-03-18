package com.finfree.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Stores gamification state for Strict Mode.
 *
 * @property isEnabled Whether strict mode (app blocker) is active.
 * @property livesRemaining Number of remaining "lives" (max 3, auto-reset monthly).
 * @property thresholdPercent Budget usage % that triggers blocking (default 80).
 * @property unblockUntil Epoch millis until which payment apps are temporarily unblocked (0 = blocked).
 * @property lastResetMonth "yyyy-MM" — used to auto-reset lives at the start of each month.
 */
@Entity(tableName = "strict_mode_settings")
data class StrictModeSettingsEntity(
    @PrimaryKey val userId: String = "current_user",
    val isEnabled: Boolean = false,
    val livesRemaining: Int = 3,
    val thresholdPercent: Int = 80,
    val unblockUntil: Long = 0L,
    val lastResetMonth: String = ""
)

/**
 * Stores progress of an AI-guided budget creation chat session.
 *
 * @property sessionType "normal" or "specific"
 * @property currentStep The current decision-tree step identifier.
 * @property answersJson JSON map of step→answer collected so far.
 * @property isCompleted Whether the user finished and saved the budget.
 */
@Entity(tableName = "budget_chat_sessions")
data class BudgetChatSessionEntity(
    @PrimaryKey val id: String,
    val userId: String = "current_user",
    val sessionType: String,
    val currentStep: String,
    val answersJson: String = "{}",
    val isCompleted: Boolean = false,
    val createdAt: String
)
