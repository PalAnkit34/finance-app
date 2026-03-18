package com.finfree.app.presentation.screens.family

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel

/**
 * Step 2 — Work Type
 * Job / Freelancer / Gig Worker / Student — large selectable cards, Material icons only.
 */
@Composable
fun AddMemberStep2Screen(
    onBack: () -> Unit,
    onNext: () -> Unit,
    viewModel: AddMemberViewModel = hiltViewModel()
) {
    val workType by viewModel.workType.collectAsState()
    val scrollState = rememberScrollState()

    data class WorkOption(val key: String, val label: String, val sub: String, val icon: ImageVector)

    val options = listOf(
        WorkOption("Job",        "Salaried / Job",  "Full-time employed",       Icons.Default.Work),
        WorkOption("Freelancer", "Freelancer",      "Self-employed, clients",   Icons.Default.Laptop),
        WorkOption("Gig Worker", "Gig Worker",      "Delivery, rides & more",   Icons.Default.DeliveryDining),
        WorkOption("Student",    "Student",         "Currently studying",       Icons.Default.School)
    )

    Scaffold(
        topBar = { AddMemberTopBar("Work Type", onBack) },
        containerColor = FamilyDarkBg
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            StepProgressBar(current = 2, total = 4)

            Spacer(modifier = Modifier.height(24.dp))
            Text("What do they do?", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp)
            Text("Select their work category", color = FamilySecondary, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(28.dp))

            options.forEach { opt ->
                val selected = opt.key == workType
                val borderBrush = if (selected)
                    Brush.horizontalGradient(listOf(FamilyEmerald, FamilyBlue))
                else
                    Brush.horizontalGradient(listOf(Color.White.copy(alpha = 0.1f), Color.White.copy(alpha = 0.1f)))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            if (selected) FamilyEmerald.copy(alpha = 0.08f) else FamilySurface,
                            RoundedCornerShape(18.dp)
                        )
                        .border(
                            width = if (selected) 2.dp else 1.dp,
                            brush = borderBrush,
                            shape = RoundedCornerShape(18.dp)
                        )
                        .clickable { viewModel.setWorkType(opt.key) }
                        .padding(18.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            modifier = Modifier.size(52.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) FamilyEmerald.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.07f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    opt.icon, opt.label,
                                    tint = if (selected) FamilyEmerald else FamilySecondary,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(opt.label, color = if (selected) Color.White else Color.White.copy(0.85f),
                                fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                            Text(opt.sub, color = FamilySecondary, fontSize = 13.sp)
                        }
                        if (selected) {
                            Icon(Icons.Default.CheckCircle, "Selected",
                                tint = FamilyEmerald, modifier = Modifier.size(22.dp))
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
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
