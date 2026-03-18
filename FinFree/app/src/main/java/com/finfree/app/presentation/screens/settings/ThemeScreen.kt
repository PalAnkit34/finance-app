package com.finfree.app.presentation.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finfree.app.data.preferences.ThemePreferences
import com.finfree.app.presentation.theme.*
import kotlinx.coroutines.launch

data class ThemeOption(
    val id: String,
    val name: String,
    val primary: Color,
    val dark: Color,
    val light: Color,
    val description: String
)

/**
 * ThemeScreen — Lets user pick from 4 pre-designed themes.
 * Theme preference is persisted via ThemePreferences DataStore.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeScreen(
    onBack: () -> Unit = {}
) {
    val context = LocalContext.current
    val themePreferences = remember { ThemePreferences(context) }
    val selectedTheme by themePreferences.selectedTheme.collectAsState(initial = "emerald")
    val coroutineScope = rememberCoroutineScope()

    val themes = listOf(
        ThemeOption(
            id = "emerald",
            name = "Emerald",
            primary = Color(0xFF10B981),
            dark = Color(0xFF059669),
            light = Color(0xFF34D399),
            description = "Default • Fresh green tones"
        ),
        ThemeOption(
            id = "rose",
            name = "Rose",
            primary = Color(0xFFF43F5E),
            dark = Color(0xFFE11D48),
            light = Color(0xFFFB7185),
            description = "Bold • Warm pink accent"
        ),
        ThemeOption(
            id = "ocean",
            name = "Ocean",
            primary = Color(0xFF3B82F6),
            dark = Color(0xFF2563EB),
            light = Color(0xFF60A5FA),
            description = "Cool • Blue sea vibes"
        ),
        ThemeOption(
            id = "monochrome",
            name = "Monochrome",
            primary = Color(0xFF94A3B8),
            dark = Color(0xFF64748B),
            light = Color(0xFFCBD5E1),
            description = "Minimal • Clean grayscale"
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        // Top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, "Back", tint = Color.White)
            }
            Text(
                text = "🎨 Theme",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Choose your vibe",
            color = TextSecondary,
            fontSize = 14.sp,
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Theme cards
        themes.forEach { theme ->
            val isSelected = selectedTheme == theme.id

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp)
                    .then(
                        if (isSelected) Modifier.border(
                            2.dp,
                            theme.primary,
                            RoundedCornerShape(16.dp)
                        ) else Modifier
                    )
                    .clickable {
                        coroutineScope.launch { themePreferences.setTheme(theme.id) }
                    },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected)
                        theme.primary.copy(alpha = 0.08f)
                    else
                        DarkSurface
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Color preview circles
                    Row(horizontalArrangement = Arrangement.spacedBy((-6).dp)) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(theme.dark)
                        )
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(theme.primary)
                        )
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(theme.light)
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = theme.name,
                            color = if (isSelected) theme.primary else Color.White,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = theme.description,
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }

                    if (isSelected) {
                        Surface(
                            modifier = Modifier.size(28.dp),
                            shape = CircleShape,
                            color = theme.primary
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.Check,
                                    "Selected",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Preview section
        val currentTheme = themes.find { it.id == selectedTheme } ?: themes[0]
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Preview", color = TextSecondary, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(12.dp))

                // Mini preview bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Total Balance", color = TextSecondary, fontSize = 12.sp)
                        Text("₹45,230", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = currentTheme.primary
                    ) {
                        Text(
                            text = "Active",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Mini progress bar
                LinearProgressIndicator(
                    progress = { 0.65f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                    color = currentTheme.primary,
                    trackColor = DarkSurfaceVariant,
                    strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text("65% budget used", color = currentTheme.primary, fontSize = 11.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Info note
        Text(
            text = "✨ Theme changes apply instantly across the app",
            color = TextSecondary.copy(alpha = 0.6f),
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 20.dp)
        )
    }
}
