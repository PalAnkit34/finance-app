package com.finfree.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity for storing the user's dashboard widget configuration.
 *
 * Each row represents one widget. The [id] is the enum name of
 * [com.finfree.app.domain.model.DashboardWidgetType].
 *
 * @property id Primary key — matches DashboardWidgetType.name (e.g. "BILL_SPLITTER").
 * @property widgetType Enum name stored as String for Room compatibility.
 * @property displayName Human-readable label (e.g. "Bill Splitter").
 * @property emoji Widget icon emoji (e.g. "🧾").
 * @property isEnabled Whether the user has enabled this widget on the dashboard.
 * @property orderIndex Position in the dashboard list (0 = first/top).
 */
@Entity(tableName = "widget_configs")
data class WidgetConfigEntity(
    @PrimaryKey val id: String,
    val widgetType: String,
    val displayName: String,
    val emoji: String,
    val isEnabled: Boolean = true,
    val orderIndex: Int = 0
)
