package com.finfree.app.data.local.dao

import androidx.room.*
import com.finfree.app.data.local.entity.BudgetChatSessionEntity
import com.finfree.app.data.local.entity.StrictModeSettingsEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StrictModeDao {

    @Query("SELECT * FROM strict_mode_settings WHERE userId = :userId")
    fun getSettings(userId: String = "current_user"): Flow<StrictModeSettingsEntity?>

    @Query("SELECT * FROM strict_mode_settings WHERE userId = :userId")
    suspend fun getSettingsSync(userId: String = "current_user"): StrictModeSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(settings: StrictModeSettingsEntity)

    @Query("UPDATE strict_mode_settings SET livesRemaining = livesRemaining - 1 WHERE userId = :userId AND livesRemaining > 0")
    suspend fun useOneLife(userId: String = "current_user")

    @Query("UPDATE strict_mode_settings SET unblockUntil = :until WHERE userId = :userId")
    suspend fun setUnblockUntil(userId: String = "current_user", until: Long)

    @Query("UPDATE strict_mode_settings SET isEnabled = :enabled WHERE userId = :userId")
    suspend fun setEnabled(userId: String = "current_user", enabled: Boolean)

    @Query("UPDATE strict_mode_settings SET livesRemaining = 3, lastResetMonth = :month WHERE userId = :userId")
    suspend fun resetLives(userId: String = "current_user", month: String)
}

@Dao
interface BudgetChatSessionDao {

    @Query("SELECT * FROM budget_chat_sessions WHERE userId = :userId AND isCompleted = 0 ORDER BY createdAt DESC LIMIT 1")
    suspend fun getActiveSession(userId: String = "current_user"): BudgetChatSessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSession(session: BudgetChatSessionEntity)

    @Query("UPDATE budget_chat_sessions SET isCompleted = 1 WHERE id = :id")
    suspend fun markCompleted(id: String)

    @Query("DELETE FROM budget_chat_sessions WHERE id = :id")
    suspend fun deleteSession(id: String)
}
