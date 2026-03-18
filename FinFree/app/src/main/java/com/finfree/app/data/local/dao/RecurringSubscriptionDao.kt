package com.finfree.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.finfree.app.data.local.entity.RecurringSubscriptionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecurringSubscriptionDao {
    @Query("SELECT * FROM recurring_subscriptions WHERE userId = :userId ORDER BY dueDateMillis ASC")
    fun getAllSubscriptions(userId: String): Flow<List<RecurringSubscriptionEntity>>

    @Query("SELECT * FROM recurring_subscriptions WHERE userId = :userId AND type = 'digital' ORDER BY dueDateMillis ASC")
    fun getDigitalSubscriptions(userId: String): Flow<List<RecurringSubscriptionEntity>>

    @Query("SELECT * FROM recurring_subscriptions WHERE userId = :userId AND type = 'essential' ORDER BY dueDateMillis ASC")
    fun getEssentialBills(userId: String): Flow<List<RecurringSubscriptionEntity>>

    @Query("SELECT * FROM recurring_subscriptions WHERE status = 'pending' AND dueDateMillis BETWEEN :startMillis AND :endMillis")
    suspend fun getUpcomingPendingBills(startMillis: Long, endMillis: Long): List<RecurringSubscriptionEntity>

    @Query("SELECT * FROM recurring_subscriptions WHERE id = :id")
    suspend fun getSubscriptionById(id: String): RecurringSubscriptionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubscription(subscription: RecurringSubscriptionEntity)

    @Update
    suspend fun updateSubscription(subscription: RecurringSubscriptionEntity)

    @Query("DELETE FROM recurring_subscriptions WHERE id = :id")
    suspend fun deleteSubscription(id: String)
}
