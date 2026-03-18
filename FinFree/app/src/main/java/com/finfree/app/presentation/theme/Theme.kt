package com.finfree.app.presentation.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.finfree.app.data.preferences.ThemePreferences

private fun accentForTheme(theme: String): Triple<Color, Color, Color> = when (theme) {
    "rose"        -> Triple(Color(0xFFF43F5E), Color(0xFFE11D48), Color(0xFFFB7185))
    "ocean"       -> Triple(Color(0xFF3B82F6), Color(0xFF2563EB), Color(0xFF60A5FA))
    "monochrome"  -> Triple(Color(0xFF94A3B8), Color(0xFF64748B), Color(0xFFCBD5E1))
    else          -> Triple(EmeraldPrimary, EmeraldDark, EmeraldLight)   // emerald (default)
}

@Composable
fun FinFreeTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val themePrefs = remember { ThemePreferences(context) }
    val selectedTheme by themePrefs.selectedTheme.collectAsState(initial = "emerald")

    val (primary, secondary, tertiary) = accentForTheme(selectedTheme)

    val colorScheme = darkColorScheme(
        primary = primary,
        secondary = secondary,
        tertiary = tertiary,
        background = DarkBackground,
        surface = DarkSurface,
        surfaceVariant = DarkSurfaceVariant,
        onPrimary = Color.White,
        onSecondary = Color.White,
        onTertiary = DarkBackground,
        onBackground = TextPrimary,
        onSurface = TextPrimary,
        onSurfaceVariant = TextSecondary,
        error = StatusError
    )

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
