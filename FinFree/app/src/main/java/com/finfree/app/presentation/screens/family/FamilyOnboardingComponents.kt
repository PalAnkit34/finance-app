package com.finfree.app.presentation.screens.family

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ============================================================
// Shared colors
// ============================================================
internal val FamilyEmerald   = Color(0xFF00C96B)
internal val FamilyBlue      = Color(0xFF2979FF)
internal val FamilyDarkBg    = Color(0xFF0F1117)
internal val FamilySurface   = Color(0xFF1A1D27)
internal val FamilySecondary = Color(0xFF8A8FA8)

// ============================================================
// Avatar icon mapping helper
// ============================================================
internal fun avatarIcon(key: String): ImageVector = when (key) {
    "face"        -> Icons.Default.Face
    "boy"         -> Icons.Default.Boy
    "girl"        -> Icons.Default.Girl
    "elderly"     -> Icons.Default.Elderly
    "elder_woman" -> Icons.Default.ElderlyWoman
    "family"      -> Icons.Default.FamilyRestroom
    else          -> Icons.Default.Person
}

internal fun avatarLabel(key: String): String = when (key) {
    "face"        -> "Adult"
    "boy"         -> "Boy"
    "girl"        -> "Girl"
    "elderly"     -> "Elder M"
    "elder_woman" -> "Elder F"
    "family"      -> "Family"
    else          -> "Person"
}

// ============================================================
// Step Progress Bar
// ============================================================
@Composable
internal fun StepProgressBar(current: Int, total: Int, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Step $current of $total", color = FamilySecondary, fontSize = 12.sp)
            Text("${(current * 100f / total).toInt()}%", color = FamilyEmerald, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(50))
                .background(Color.White.copy(alpha = 0.08f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(current.toFloat() / total.toFloat())
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(50))
                    .background(Brush.horizontalGradient(listOf(FamilyEmerald, FamilyBlue)))
            )
        }
    }
}

// ============================================================
// Add Member Top Bar
// ============================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AddMemberTopBar(title: String, onBack: () -> Unit) {
    TopAppBar(
        title = { Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp) },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, "Back", tint = Color.White)
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = FamilyDarkBg)
    )
}

// ============================================================
// Primary Button (Emerald gradient)
// ============================================================
@Composable
internal fun PrimaryButton(
    text: String,
    icon: ImageVector? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(54.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
        contentPadding = PaddingValues(0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (enabled)
                        Brush.horizontalGradient(listOf(FamilyEmerald, Color(0xFF00C853)))
                    else
                        Brush.horizontalGradient(listOf(Color.Gray, Color.Gray)),
                    RoundedCornerShape(16.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (icon != null) {
                    Icon(icon, text, tint = Color.White, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(text, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

// ============================================================
// Outlined Button (Blue)
// ============================================================
@Composable
internal fun OutlineButton(
    text: String,
    icon: ImageVector? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(54.dp),
        shape = RoundedCornerShape(16.dp),
        border = ButtonDefaults.outlinedButtonBorder.copy(
            brush = Brush.horizontalGradient(listOf(FamilyBlue, Color(0xFF82B1FF)))
        )
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(icon, text, tint = FamilyBlue, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(text, color = FamilyBlue, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}

// ============================================================
// Info Row (for Step 4 preview)
// ============================================================
@Composable
internal fun PreviewInfoRow(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(36.dp), shape = CircleShape,
            color = FamilyEmerald.copy(alpha = 0.12f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, label, tint = FamilyEmerald, modifier = Modifier.size(18.dp))
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(label, color = FamilySecondary, fontSize = 11.sp)
            Text(value, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        }
    }
}
