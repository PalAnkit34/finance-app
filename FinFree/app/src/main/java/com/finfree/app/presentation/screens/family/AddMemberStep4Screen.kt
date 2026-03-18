package com.finfree.app.presentation.screens.family

import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.firebase.auth.FirebaseAuth

/**
 * Step 4 — Preview + Action
 * Glass-card showing all member info + Invite / Create buttons.
 * Dialogs for invite success and not-registered flows.
 */
@Composable
fun AddMemberStep4Screen(
    onBack: () -> Unit,
    onDone: () -> Unit,
    viewModel: AddMemberViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    val name by viewModel.name.collectAsState()
    val phone by viewModel.phone.collectAsState()
    val relation by viewModel.relation.collectAsState()
    val avatarKey by viewModel.selectedAvatarKey.collectAsState()
    val workType by viewModel.workType.collectAsState()
    val incomeRange by viewModel.incomeRange.collectAsState()

    val scrollState = rememberScrollState()

    // Dialogs state
    var showInviteSentDialog by remember { mutableStateOf(false) }
    var showNotRegisteredDialog by remember { mutableStateOf(false) }
    var invitedWithCode by remember { mutableStateOf("") }

    val incomeLabel = viewModel.incomeRanges.firstOrNull { it.first == incomeRange }?.second ?: incomeRange

    // Invite Sent Dialog
    if (showInviteSentDialog) {
        Dialog(onDismissRequest = { /* do nothing, force button */ }) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = FamilySurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        modifier = Modifier.size(64.dp), shape = CircleShape,
                        color = FamilyEmerald.copy(0.15f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.MarkEmailRead, "Sent",
                                tint = FamilyEmerald, modifier = Modifier.size(32.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Invite Sent!", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "$name will receive a notification to accept or reject your invite.",
                        color = FamilySecondary, fontSize = 14.sp, textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    // Show the inviter's code as reference
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = FamilyEmerald.copy(0.08f)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Key, "Code", tint = FamilyEmerald, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Your FinFree Code", color = FamilySecondary, fontSize = 11.sp)
                                Text(invitedWithCode, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp, letterSpacing = 3.sp)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                    PrimaryButton(
                        text = "Done",
                        icon = Icons.Default.Check,
                        onClick = { showInviteSentDialog = false; onDone() },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }

    // Not Registered Dialog
    if (showNotRegisteredDialog) {
        Dialog(onDismissRequest = { showNotRegisteredDialog = false }) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = FamilySurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        modifier = Modifier.size(64.dp), shape = CircleShape,
                        color = Color(0xFFFFA726).copy(0.15f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.PersonOff, "Not Registered",
                                tint = Color(0xFFFFA726), modifier = Modifier.size(32.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Not on FinFree", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "This phone number isn't registered on FinFree yet. $name has been added locally to your family.",
                        color = FamilySecondary, fontSize = 14.sp, textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    PrimaryButton(
                        text = "Got it",
                        onClick = { showNotRegisteredDialog = false; onDone() },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }

    Scaffold(
        topBar = { AddMemberTopBar("Preview", onBack) },
        containerColor = FamilyDarkBg
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            StepProgressBar(current = 4, total = 4)

            Spacer(modifier = Modifier.height(24.dp))
            Text("Review & Confirm", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp)
            Text("Everything look correct?", color = FamilySecondary, fontSize = 14.sp)

            Spacer(modifier = Modifier.height(24.dp))

            // ── Glass Preview Card ──
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(0xFF1E2235),
                                Color(0xFF1A1D27)
                            )
                        ),
                        RoundedCornerShape(24.dp)
                    )
                    .padding(24.dp)
            ) {
                Column {
                    // Avatar + Name + Relation row
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            modifier = Modifier.size(64.dp), shape = CircleShape,
                            color = FamilyEmerald.copy(0.15f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    avatarIcon(avatarKey), name,
                                    tint = FamilyEmerald, modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(name.ifBlank { "—" }, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = FamilyBlue.copy(0.2f)
                            ) {
                                Text(relation, color = FamilyBlue, fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                    Divider(color = Color.White.copy(alpha = 0.07f))
                    Spacer(modifier = Modifier.height(16.dp))

                    // Info rows
                    PreviewInfoRow(Icons.Default.Phone, "Phone", if (phone.isBlank()) "Not provided" else "+91 $phone")
                    PreviewInfoRow(Icons.Default.Work, "Work Type", workType)
                    PreviewInfoRow(Icons.Default.CurrencyRupee, "Monthly Income", incomeLabel)
                    PreviewInfoRow(Icons.Default.FamilyRestroom, "Relation", relation)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // ── Action Buttons ──
            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = FamilyEmerald)
                }
            } else {
                if (phone.isNotBlank()) {
                    OutlineButton(
                        text = "Invite via WhatsApp",
                        icon = Icons.Default.Share,
                        onClick = {
                            val currentUser = FirebaseAuth.getInstance().currentUser
                            val inviterName = currentUser?.displayName ?: "FinFree User"
                            val inviterPhone = currentUser?.phoneNumber?.removePrefix("+91") ?: ""
                            viewModel.inviteMember(
                                inviterName = inviterName,
                                inviterPhone = inviterPhone,
                                onSuccess = { code ->
                                    invitedWithCode = code
                                    // Also share via WhatsApp
                                    val shareText = "Hey ${name.ifBlank { "there" }}! $inviterName is inviting you to join FinFree – the smart family finance app. 📊\n\nDownload: https://play.google.com/store/apps/details?id=com.finfree.app\n\nUse code: $code to link with $inviterName's family. 🔗"
                                    val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(android.content.Intent.EXTRA_TEXT, shareText)
                                        setPackage("com.whatsapp")
                                    }
                                    try {
                                        context.startActivity(intent)
                                    } catch (e: android.content.ActivityNotFoundException) {
                                        // WhatsApp not installed — use generic share
                                        val genericIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(android.content.Intent.EXTRA_TEXT, shareText)
                                        }
                                        context.startActivity(android.content.Intent.createChooser(genericIntent, "Share invite via"))
                                    }
                                    showInviteSentDialog = true
                                },
                                onNotRegistered = {
                                    // Still show WhatsApp share so they can install the app
                                    val shareText = "Hey ${name.ifBlank { "there" }}! I'm using FinFree to manage family finances. Join me! 📊\n\nDownload: https://play.google.com/store/apps/details?id=com.finfree.app"
                                    val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(android.content.Intent.EXTRA_TEXT, shareText)
                                        setPackage("com.whatsapp")
                                    }
                                    try {
                                        context.startActivity(intent)
                                    } catch (e: android.content.ActivityNotFoundException) {
                                        val genericIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(android.content.Intent.EXTRA_TEXT, shareText)
                                        }
                                        context.startActivity(android.content.Intent.createChooser(genericIntent, "Share invite via"))
                                    }
                                    showNotRegisteredDialog = true
                                }
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Create locally button
                PrimaryButton(
                    text = "Create Member",
                    icon = Icons.Default.PersonAdd,
                    onClick = {
                        viewModel.createMember(onSuccess = onDone)
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Error snackbar area
            uiState.error?.let { err ->
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFEF5350).copy(0.15f)
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Error, "Error", tint = Color(0xFFEF5350), modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(err, color = Color(0xFFEF5350), fontSize = 13.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
