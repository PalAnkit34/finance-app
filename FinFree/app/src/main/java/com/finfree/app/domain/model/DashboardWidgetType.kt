package com.finfree.app.domain.model

/**
 * All available dashboard widget types.
 * Each entry carries display metadata and default configuration.
 *
 * @property displayName Human-readable name shown in the customization sheet.
 * @property emoji Icon emoji for the widget.
 * @property defaultEnabled Whether the widget is enabled on first launch.
 * @property defaultOrder Default position index (0 = top).
 */
enum class DashboardWidgetType(
    val displayName: String,
    val emoji: String,
    val defaultEnabled: Boolean,
    val defaultOrder: Int
) {
    BILL_SPLITTER("Bill Splitter", "🧾", true, 0),
    LOANS("Loans", "💳", true, 1),
    GOALS("Goals", "🎯", true, 2),
    LABELS("Labels", "🏷️", true, 3),
    ANALYTICS("Analytics", "📊", true, 4),
    RECURRING("Recurring", "🔁", true, 5),
    CATEGORIES("Categories", "📂", true, 6),
    WEEKLY("Weekly", "📅", true, 7),
    PLACES("Places", "📍", false, 8),
    PEOPLE("People", "👥", false, 9),
    CALENDAR_HEATMAP("Calendar Heatmap", "🟩", false, 10),
    TREND_GRAPH("Trend Graph", "📈", false, 11),
    BUDGETS("Budgets", "💰", true, 12),
    ASSETS("Assets", "🏦", false, 13);
}
