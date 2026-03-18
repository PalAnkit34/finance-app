package com.finfree.app.presentation.screens.family

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel

/**
 * Step 1 — Identity
 * Avatar picker, Name, Relation chips, Phone number
 */
@Composable
fun AddMemberStep1Screen(
    onBack: () -> Unit,
    onNext: () -> Unit,
    viewModel: AddMemberViewModel = hiltViewModel()
) {
    val name by viewModel.name.collectAsState()
    val phone by viewModel.phone.collectAsState()
    val relation by viewModel.relation.collectAsState()
    val avatarKey by viewModel.selectedAvatarKey.collectAsState()
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = { AddMemberTopBar("Add Member", onBack) },
        containerColor = FamilyDarkBg
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            StepProgressBar(current = 1, total = 4)

            Spacer(modifier = Modifier.height(24.dp))
            Text("Who are you adding?", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp)
            Text("Fill in their basic details", color = FamilySecondary, fontSize = 14.sp)

            Spacer(modifier = Modifier.height(28.dp))

            // ── Avatar Picker ──
            Text("Choose Avatar", color = FamilySecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(viewModel.avatarOptions) { key ->
                    val selected = key == avatarKey
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable { viewModel.setAvatarKey(key) }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .background(
                                    if (selected)
                                        Brush.radialGradient(listOf(FamilyEmerald.copy(alpha = 0.3f), Color.Transparent))
                                    else
                                        Brush.radialGradient(listOf(Color.White.copy(alpha = 0.07f), Color.Transparent))
                                )
                                .border(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) FamilyEmerald else Color.White.copy(alpha = 0.12f),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = avatarIcon(key),
                                contentDescription = avatarLabel(key),
                                tint = if (selected) FamilyEmerald else FamilySecondary,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(avatarLabel(key), color = if (selected) FamilyEmerald else FamilySecondary, fontSize = 10.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ── Name Field ──
            OutlinedTextField(
                value = name,
                onValueChange = { viewModel.setName(it) },
                label = { Text("Full Name") },
                leadingIcon = { Icon(Icons.Default.Person, "Name", tint = FamilyEmerald) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = FamilyEmerald,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
                    focusedLabelColor = FamilyEmerald,
                    unfocusedLabelColor = FamilySecondary,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = FamilyEmerald
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // ── Relation Chips ──
            Text("Relation", color = FamilySecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(8.dp))

            val relations = viewModel.relations
            Column {
                relations.chunked(3).forEach { rowItems ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowItems.forEach { rel ->
                            val selected = rel == relation
                            FilterChip(
                                selected = selected,
                                onClick = { viewModel.setRelation(rel) },
                                label = { Text(rel, fontSize = 13.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = FamilyEmerald.copy(alpha = 0.18f),
                                    selectedLabelColor = FamilyEmerald,
                                    containerColor = Color.White.copy(alpha = 0.05f),
                                    labelColor = FamilySecondary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    selectedBorderColor = FamilyEmerald,
                                    borderColor = Color.White.copy(alpha = 0.1f)
                                )
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── Phone Field ──
            OutlinedTextField(
                value = phone,
                onValueChange = { viewModel.setPhone(it) },
                label = { Text("Phone Number (optional)") },
                leadingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 12.dp)) {
                        Icon(Icons.Default.Phone, "Phone", tint = FamilyEmerald, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("+91", color = FamilySecondary, fontSize = 14.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Divider(
                            modifier = Modifier.height(20.dp).width(1.dp),
                            color = Color.White.copy(alpha = 0.15f)
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = FamilyEmerald,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
                    focusedLabelColor = FamilyEmerald,
                    unfocusedLabelColor = FamilySecondary,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = FamilyEmerald
                )
            )
            Text(
                "Phone needed for invite. Skip if adding locally.",
                color = FamilySecondary, fontSize = 11.sp,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp)
            )

            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.height(24.dp))

            PrimaryButton(
                text = "Continue",
                icon = Icons.Default.ArrowForward,
                onClick = onNext,
                enabled = name.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
