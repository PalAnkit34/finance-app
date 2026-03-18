package com.finfree.app.domain.model

/**
 * Domain model representing a single dashboard widget's configuration.
 *
 * @property id Unique identifier matching [DashboardWidgetType.name].
 * @property widgetType The type of widget.
 * @property isEnabled Whether the user has this widget turned on.
 * @property orderIndex Position in the dashboard (lower = higher on screen).
 */
data class WidgetConfig(
    val id: String,
    val widgetType: DashboardWidgetType,
    val isEnabled: Boolean,
    val orderIndex: Int
)
