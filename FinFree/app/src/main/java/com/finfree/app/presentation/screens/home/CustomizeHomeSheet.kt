package com.finfree.app.presentation.screens.home

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.finfree.app.domain.model.WidgetConfig
import com.finfree.app.presentation.theme.*

/**
 * "Customize Home Screen" Bottom Sheet.
 *
 * Displays all 12 widgets with:
 * - Drag handle (long-press to reorder)
 * - Emoji + Widget name
 * - Toggle switch (enable/disable)
 *
 * @param allWidgets Full list of widgets in current order.
 * @param onToggleWidget Called when user flips a toggle switch.
 * @param onMoveWidget Called during drag-and-drop: (fromIndex, toIndex).
 * @param onDismiss Called when the sheet is closed.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomizeHomeSheet(
    allWidgets: List<WidgetConfig>,
    onToggleWidget: (widgetId: String, enabled: Boolean) -> Unit,
    onMoveWidget: (fromIndex: Int, toIndex: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DarkBackground,
        dragHandle = null,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp)
        ) {
            // ===== Header =====
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Customize Home",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Toggle and reorder your dashboard widgets",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Close",
                        tint = TextSecondary
                    )
                }
            }

            HorizontalDivider(
                color = DarkSurfaceVariant.copy(alpha = 0.5f),
                thickness = 1.dp
            )

            Spacer(modifier = Modifier.height(8.dp))

            // ===== Widget List with Drag & Drop =====
            DraggableWidgetList(
                widgets = allWidgets,
                onToggle = onToggleWidget,
                onMove = onMoveWidget
            )
        }
    }
}

/**
 * A LazyColumn with long-press drag-and-drop reordering.
 */
@Composable
private fun DraggableWidgetList(
    widgets: List<WidgetConfig>,
    onToggle: (String, Boolean) -> Unit,
    onMove: (Int, Int) -> Unit
) {
    // Track which item is being dragged
    var draggedItemIndex by remember { mutableIntStateOf(-1) }
    var dragOffset by remember { mutableFloatStateOf(0f) }
    val listState = rememberLazyListState()

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        itemsIndexed(
            items = widgets,
            key = { _, widget -> widget.id }
        ) { index, widget ->
            val isDragging = draggedItemIndex == index
            val elevation by animateDpAsState(
                targetValue = if (isDragging) 8.dp else 0.dp,
                animationSpec = spring(),
                label = "drag_elevation"
            )

            WidgetConfigRow(
                widget = widget,
                isDragging = isDragging,
                elevation = elevation,
                dragOffset = if (isDragging) dragOffset else 0f,
                onToggle = { enabled -> onToggle(widget.id, enabled) },
                onDragStart = {
                    draggedItemIndex = index
                },
                onDrag = { change ->
                    dragOffset += change

                    // Calculate the item height (approx 64dp ≈ 168px at density ~2.625)
                    // We use a threshold to determine when to swap
                    val itemHeight = 180f // approximate in pixels
                    if (dragOffset > itemHeight / 2 && index < widgets.size - 1) {
                        onMove(index, index + 1)
                        draggedItemIndex = index + 1
                        dragOffset -= itemHeight
                    } else if (dragOffset < -itemHeight / 2 && index > 0) {
                        onMove(index, index - 1)
                        draggedItemIndex = index - 1
                        dragOffset += itemHeight
                    }
                },
                onDragEnd = {
                    draggedItemIndex = -1
                    dragOffset = 0f
                }
            )
        }
    }
}

/**
 * A single row in the widget configuration list.
 *
 * Layout: [Drag Handle] [Emoji] [Widget Name] ............. [Toggle Switch]
 */
@Composable
private fun WidgetConfigRow(
    widget: WidgetConfig,
    isDragging: Boolean,
    elevation: androidx.compose.ui.unit.Dp,
    dragOffset: Float,
    onToggle: (Boolean) -> Unit,
    onDragStart: () -> Unit,
    onDrag: (Float) -> Unit,
    onDragEnd: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isDragging) {
                    Modifier
                        .zIndex(10f)
                        .graphicsLayer { translationY = dragOffset }
                        .shadow(elevation, RoundedCornerShape(14.dp))
                } else {
                    Modifier
                }
            ),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDragging)
                DarkSurfaceVariant
            else
                DarkSurface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Drag Handle (long press to drag)
            Icon(
                imageVector = Icons.Default.DragHandle,
                contentDescription = "Drag to reorder",
                tint = TextSecondary.copy(alpha = 0.6f),
                modifier = Modifier
                    .size(24.dp)
                    .pointerInput(Unit) {
                        detectDragGesturesAfterLongPress(
                            onDragStart = { onDragStart() },
                            onDrag = { change, offset ->
                                change.consume()
                                onDrag(offset.y)
                            },
                            onDragEnd = { onDragEnd() },
                            onDragCancel = { onDragEnd() }
                        )
                    }
            )

            // Widget Emoji
            Text(
                text = widget.widgetType.emoji,
                fontSize = 24.sp
            )

            // Widget Name
            Text(
                text = widget.widgetType.displayName,
                color = if (widget.isEnabled) Color.White else TextSecondary,
                fontSize = 15.sp,
                fontWeight = if (widget.isEnabled) FontWeight.Medium else FontWeight.Normal,
                modifier = Modifier.weight(1f)
            )

            // Toggle Switch
            Switch(
                checked = widget.isEnabled,
                onCheckedChange = onToggle,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = EmeraldPrimary,
                    uncheckedThumbColor = TextSecondary,
                    uncheckedTrackColor = DarkSurfaceVariant,
                    uncheckedBorderColor = DarkSurfaceVariant
                )
            )
        }
    }
}
