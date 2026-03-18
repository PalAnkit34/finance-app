package com.finfree.app.presentation.screens.notifications

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.finfree.app.data.local.entity.FamilyInviteEntity
import com.finfree.app.presentation.screens.family.InviteViewModel
import com.finfree.app.presentation.theme.*

// Local colors used only in this file
private val LocalPurple = Color(0xFF7C4DFF)
private val LocalCard   = Color(0xFF1A1A2E)
private val LocalBorder = Color(0xFF2A2A3E)

data class AppNotification(
    val id: String,
    val title: String,
    val body: String,
    val timeLabel: String,
    val icon: ImageVector,
    val iconTint: Color,
    val isRead: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
    onBack: () -> Unit,
    inviteViewModel: InviteViewModel = hiltViewModel()
) {
    val uiState by inviteViewModel.uiState.collectAsState()

    // Build notification list from real pending invite (single or none)
    val inviteNotifications: List<AppNotification> = buildList {
        uiState.pendingInvite?.let { invite ->
            add(AppNotification(
                id = invite.id.toString(),
                title = "Family Invite",
                body = "${invite.fromName} wants to add you to their family on FinFree",
                timeLabel = "Now",
                icon = Icons.Outlined.FamilyRestroom,
                iconTint = LocalPurple,
                isRead = false
            ))
        }
    }

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Notifications",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DarkBackground
                )
            )
        }
    ) { padding ->
        if (inviteNotifications.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Outlined.NotificationsNone,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "No notifications yet",
                        color = TextSecondary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Family invites and alerts will appear here",
                        color = TextSecondary.copy(alpha = 0.6f),
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(top = 8.dp, bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(inviteNotifications) { notif ->
                    NotificationCard(notif)
                }
            }
        }
    }
}

@Composable
private fun NotificationCard(notif: AppNotification) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = LocalCard,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (notif.isRead) LocalBorder else notif.iconTint.copy(alpha = 0.3f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(notif.iconTint.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(notif.icon, null, tint = notif.iconTint, modifier = Modifier.size(22.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = notif.title,
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = notif.body,
                    color = TextSecondary,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            }
            Text(
                text = notif.timeLabel,
                color = TextSecondary,
                fontSize = 11.sp
            )
        }
    }
}
