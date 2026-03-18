package com.finfree.app.data.local

import com.finfree.app.data.local.dao.WidgetConfigDao
import com.finfree.app.data.local.entity.WidgetConfigEntity
import com.finfree.app.domain.model.DashboardWidgetType
import javax.inject.Inject

/**
 * Seeds the `widget_configs` table with default entries on first launch.
 * Call [seedIfEmpty] once during app initialization (e.g. from Application class or ViewModel).
 */
class WidgetConfigSeeder @Inject constructor(
    private val widgetConfigDao: WidgetConfigDao
) {
    /**
     * Inserts all 12 default widgets if the table is empty.
     * Safe to call multiple times — only seeds on first launch.
     */
    suspend fun seedIfEmpty() {
        if (widgetConfigDao.getCount() == 0) {
            val defaults = DashboardWidgetType.entries.map { type ->
                WidgetConfigEntity(
                    id = type.name,
                    widgetType = type.name,
                    displayName = type.displayName,
                    emoji = type.emoji,
                    isEnabled = type.defaultEnabled,
                    orderIndex = type.defaultOrder
                )
            }
            widgetConfigDao.insertAll(defaults)
        }
    }
}
