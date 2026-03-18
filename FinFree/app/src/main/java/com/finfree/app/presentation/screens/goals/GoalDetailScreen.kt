package com.finfree.app.presentation.screens.goals

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.finfree.app.data.local.entity.GoalContributionEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalDetailScreen(
    goalId: String,
    onBackClick: () -> Unit,
    onAddContributionClick: (String) -> Unit,
    viewModel: GoalViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val extraState by viewModel.extraState.collectAsState()
    val contributions by viewModel.selectedGoalContributions.collectAsState()
    val goal = extraState.selectedGoal ?: uiState.activeGoals.find { it.id == goalId }

    LaunchedEffect(goalId, uiState.activeGoals) {
        val selected = uiState.activeGoals.find { it.id == goalId }
        if (selected != null) viewModel.selectGoal(selected)
    }

    Scaffold(
        containerColor = Color(0xFF0A0A0A),
        topBar = {
            TopAppBar(
                title = { Text(goal?.name ?: "Goal Details", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        floatingActionButton = {
            if (goal != null) {
                FloatingActionButton(
                    onClick = { onAddContributionClick(goal.id) },
                    containerColor = Color(0xFF00FF87),
                    contentColor = Color.Black
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Contribution")
                }
            }
        }
    ) { padding ->
        if (goal == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFF00FF87))
            }
            return@Scaffold
        }

        val progress = if (goal.targetAmount > 0) (goal.currentAmount / goal.targetAmount).toFloat() else 0f
        val glassColor = Color.White.copy(alpha = 0.05f)
        val glassBorderColor = Color.White.copy(alpha = 0.1f)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {
            item {
                // Main Progress Status
                Text(
                    text = "₹${goal.currentAmount.toInt()}",
                    color = Color.White,
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "of ₹${goal.targetAmount.toInt()} goal",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 16.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Milestones Progress Bar
                MilestoneProgressBar(progress = progress)
                
                Spacer(modifier = Modifier.height(24.dp))

                // Projection Insight Card
                if (extraState.projectionInsight != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(glassColor)
                            .border(1.dp, glassBorderColor, RoundedCornerShape(16.dp))
                            .padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Insight",
                                tint = Color(0xFF00E1FF),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = extraState.projectionInsight!!,
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 14.sp,
                                lineHeight = 20.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                Text(
                    text = "Contribution History",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }

            items(contributions) { contribution ->
                ContributionItem(contribution)
            }
        }
    }
}

@Composable
fun MilestoneProgressBar(progress: Float) {
    Box(modifier = Modifier.fillMaxWidth().height(24.dp)) {
        // Base track
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .align(Alignment.CenterStart)
                .clip(RoundedCornerShape(4.dp))
                .background(Color.White.copy(alpha = 0.1f))
        )
        
        // Active track
        Box(
            modifier = Modifier
                .fillMaxWidth(progress.coerceAtMost(1f))
                .height(8.dp)
                .align(Alignment.CenterStart)
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xFF00FF87))
        )

        // Milestones
        val milestones = listOf(0.25f, 0.5f, 0.75f)
        milestones.forEach { milestoneFraction ->
            Box(
                modifier = Modifier
                    .fillMaxWidth(milestoneFraction)
                    .align(Alignment.CenterStart)
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(16.dp)
                        .offset(x = 8.dp) // center the dot
                        .clip(CircleShape)
                        .background(if (progress >= milestoneFraction) Color(0xFF00FF87) else Color(0xFF333333))
                        .border(2.dp, Color(0xFF0A0A0A), CircleShape)
                )
            }
        }
    }
    
    // Labels
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text("0%", color = Color.White.copy(alpha = 0.5f), fontSize = 10.sp)
        Text("25%", color = Color.White.copy(alpha = 0.5f), fontSize = 10.sp, modifier = Modifier.padding(start=20.dp))
        Text("50%", color = Color.White.copy(alpha = 0.5f), fontSize = 10.sp, modifier = Modifier.padding(start=20.dp))
        Text("75%", color = Color.White.copy(alpha = 0.5f), fontSize = 10.sp, modifier = Modifier.padding(start=20.dp))
        Text("100%", color = Color.White.copy(alpha = 0.5f), fontSize = 10.sp)
    }
}

@Composable
fun ContributionItem(contribution: GoalContributionEntity) {
    val formatter = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    val dateString = formatter.format(Date(contribution.dateMillis))

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = contribution.note ?: "Contribution",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = dateString,
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 12.sp
            )
        }
        Text(
            text = "+₹${contribution.amount.toInt()}",
            color = Color(0xFF00FF87),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
