package com.finfree.app.presentation.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finfree.app.data.local.WidgetConfigSeeder
import com.finfree.app.data.local.dao.WidgetConfigDao
import com.finfree.app.data.local.entity.WidgetConfigEntity
import com.finfree.app.domain.model.DashboardWidgetType
import com.finfree.app.domain.model.WidgetConfig
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * UI state for the Dashboard customization bottom sheet.
 *
 * @property allWidgets All 12 widgets in their current order (for the customize sheet).
 * @property enabledWidgets Only enabled widgets sorted by order (for the home screen).
 * @property isLoading True while initial data is loading.
 */
data class DashboardConfigUiState(
    val allWidgets: List<WidgetConfig> = emptyList(),
    val enabledWidgets: List<WidgetConfig> = emptyList(),
    val isLoading: Boolean = true
)

/**
 * ViewModel for managing the customizable dashboard widget configuration.
 *
 * Responsibilities:
 * - Seeds default widget configs on first launch via [WidgetConfigSeeder].
 * - Exposes [allWidgets] (for the customization sheet) and [enabledWidgets] (for the home screen).
 * - Handles toggle (enable/disable) and drag-and-drop reorder operations.
 *
 * This is separate from [HomeViewModel] to keep concerns isolated:
 * - [HomeViewModel] = dashboard data (expenses, budgets, health score)
 * - [DashboardConfigViewModel] = widget layout/configuration
 */
@HiltViewModel
class DashboardConfigViewModel @Inject constructor(
    private val widgetConfigDao: WidgetConfigDao,
    private val widgetConfigSeeder: WidgetConfigSeeder
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardConfigUiState())
    val uiState: StateFlow<DashboardConfigUiState> = _uiState.asStateFlow()

    init {
        // Seed defaults on first launch, then start observing
        viewModelScope.launch {
            widgetConfigSeeder.seedIfEmpty()
            observeWidgets()
        }
    }

    // ======================== OBSERVE ========================

    /**
     * Observes both all and enabled widgets from Room as Flows.
     * Any change in the DB (toggle, reorder) will auto-refresh the UI.
     */
    private fun observeWidgets() {
        // All widgets (for customization sheet)
        viewModelScope.launch {
            widgetConfigDao.getAllWidgets().collect { entities ->
                _uiState.update {
                    it.copy(
                        allWidgets = entities.mapToWidgetConfigs(),
                        isLoading = false
                    )
                }
            }
        }

        // Enabled widgets only (for home screen rendering)
        viewModelScope.launch {
            widgetConfigDao.getEnabledWidgets().collect { entities ->
                _uiState.update {
                    it.copy(enabledWidgets = entities.mapToWidgetConfigs())
                }
            }
        }
    }

    // ======================== TOGGLE ========================

    /**
     * Toggles a widget's enabled/disabled state.
     * Called when user flips the switch in the customization sheet.
     *
     * @param widgetId The [DashboardWidgetType.name] of the widget.
     * @param enabled New enabled state.
     */
    fun toggleWidget(widgetId: String, enabled: Boolean) {
        viewModelScope.launch {
            widgetConfigDao.toggleWidget(widgetId, enabled)
        }
    }

    // ======================== REORDER (DRAG & DROP) ========================

    /**
     * Reorders widgets after a drag-and-drop operation.
     * Takes the full reordered list and persists the new orderIndex for each widget.
     *
     * @param reorderedList The complete list of widgets in their new order.
     */
    fun reorderWidgets(reorderedList: List<WidgetConfig>) {
        viewModelScope.launch {
            reorderedList.forEachIndexed { index, widget ->
                widgetConfigDao.updateOrder(widget.id, index)
            }
        }
    }

    /**
     * Moves a widget from one position to another.
     * Used directly by drag-and-drop gesture handlers.
     *
     * @param fromIndex The original position of the dragged item.
     * @param toIndex The target position where the item is dropped.
     */
    fun moveWidget(fromIndex: Int, toIndex: Int) {
        val currentList = _uiState.value.allWidgets.toMutableList()
        if (fromIndex < 0 || fromIndex >= currentList.size ||
            toIndex < 0 || toIndex >= currentList.size) return

        // Swap in the local list
        val item = currentList.removeAt(fromIndex)
        currentList.add(toIndex, item)

        // Update UI immediately for smooth drag experience
        val updatedList = currentList.mapIndexed { index, widget ->
            widget.copy(orderIndex = index)
        }
        _uiState.update { it.copy(allWidgets = updatedList) }

        // Persist to DB
        viewModelScope.launch {
            updatedList.forEach { widget ->
                widgetConfigDao.updateOrder(widget.id, widget.orderIndex)
            }
        }
    }

    // ======================== MAPPER ========================

    /**
     * Maps Room entities to domain models.
     * Safely handles unknown widget types by filtering them out.
     */
    private fun List<WidgetConfigEntity>.mapToWidgetConfigs(): List<WidgetConfig> {
        return this.mapNotNull { entity ->
            val type = try {
                DashboardWidgetType.valueOf(entity.widgetType)
            } catch (e: IllegalArgumentException) {
                null // Skip unknown widget types (forward-compatibility)
            }
            type?.let {
                WidgetConfig(
                    id = entity.id,
                    widgetType = it,
                    isEnabled = entity.isEnabled,
                    orderIndex = entity.orderIndex
                )
            }
        }
    }
}
