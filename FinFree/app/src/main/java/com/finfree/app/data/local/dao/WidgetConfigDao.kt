package com.finfree.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.finfree.app.data.local.entity.WidgetConfigEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO for managing the dashboard widget configuration.
 */
@Dao
interface WidgetConfigDao {

    /** Observe all widgets sorted by their display order. */
    @Query("SELECT * FROM widget_configs ORDER BY orderIndex ASC")
    fun getAllWidgets(): Flow<List<WidgetConfigEntity>>

    /** Observe only enabled widgets sorted by their display order. */
    @Query("SELECT * FROM widget_configs WHERE isEnabled = 1 ORDER BY orderIndex ASC")
    fun getEnabledWidgets(): Flow<List<WidgetConfigEntity>>

    /** Toggle a widget's enabled/disabled state. */
    @Query("UPDATE widget_configs SET isEnabled = :enabled WHERE id = :id")
    suspend fun toggleWidget(id: String, enabled: Boolean)

    /** Update a widget's position in the dashboard. */
    @Query("UPDATE widget_configs SET orderIndex = :newIndex WHERE id = :id")
    suspend fun updateOrder(id: String, newIndex: Int)

    /** Bulk insert/replace widgets (used for seeding defaults). */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(widgets: List<WidgetConfigEntity>)

    /** Get total count of widget config rows (used to check if seeding is needed). */
    @Query("SELECT COUNT(*) FROM widget_configs")
    suspend fun getCount(): Int
}
