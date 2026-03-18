package com.finfree.app.presentation.screens.family

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel

/**
 * Step 3 — Income Range
 * Selectable range cards with CurrencyRupee icon, no emojis.
 */
@Composable
fun AddMemberStep3Screen(
    onBack: () -> Unit,
    onNext: () -> Unit,
    viewModel: AddMemberViewModel = hiltViewModel()
) {
    val incomeRange by viewModel.incomeRange.collectAsState()
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = { AddMemberTopBar("Income Range", onBack) },
        containerColor = FamilyDarkBg
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            StepProgressBar(current = 3, total = 4)

            Spacer(modifier = Modifier.height(24.dp))

            // Header
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(44.dp), shape = CircleShape,
                    color = FamilyEmerald.copy(alpha = 0.12f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.CurrencyRupee, "Income", tint = FamilyEmerald, modifier = Modifier.size(22.dp))
                    }
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text("Monthly Income", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                    Text("Select approximate range", color = FamilySecondary, fontSize = 14.sp)
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            viewModel.incomeRanges.forEach { (key, label) ->
                val selected = key == incomeRange
                val borderBrush = if (selected)
                    Brush.horizontalGradient(listOf(FamilyEmerald, FamilyBlue))
                else
                    Brush.horizontalGradient(listOf(Color.White.copy(0.1f), Color.White.copy(0.1f)))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (selected) FamilyEmerald.copy(alpha = 0.08f) else FamilySurface,
                            RoundedCornerShape(14.dp)
                        )
                        .border(
                            width = if (selected) 2.dp else 1.dp,
                            brush = borderBrush,
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable { viewModel.setIncomeRange(key) }
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.size(36.dp), shape = CircleShape,
                        color = if (selected) FamilyEmerald.copy(0.2f) else Color.White.copy(0.07f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.CurrencyRupee,
                                label,
                                tint = if (selected) FamilyEmerald else FamilySecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Text(
                        label,
                        color = if (selected) Color.White else Color.White.copy(0.8f),
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        fontSize = 15.sp,
                        modifier = Modifier.weight(1f)
                    )
                    if (selected) {
                        Icon(Icons.Default.CheckCircle, "Selected",
                            tint = FamilyEmerald, modifier = Modifier.size(20.dp))
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.height(24.dp))

            PrimaryButton(
                text = "Continue",
                icon = Icons.Default.ArrowForward,
                onClick = onNext,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
