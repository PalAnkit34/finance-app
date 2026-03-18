package com.finfree.app.data.local.dao

import androidx.room.*
import com.finfree.app.data.local.entity.GoalContributionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GoalContributionDao {
    @Query("SELECT * FROM goal_contributions WHERE goalId = :goalId ORDER BY dateMillis DESC")
    fun getContributionsForGoal(goalId: String): Flow<List<GoalContributionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContribution(contribution: GoalContributionEntity): Long

    @Delete
    suspend fun deleteContribution(contribution: GoalContributionEntity)
}
