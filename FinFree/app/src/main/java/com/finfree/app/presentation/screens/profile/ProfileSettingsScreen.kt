package com.finfree.app.presentation.screens.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import coil.compose.AsyncImage
import android.net.Uri
import com.finfree.app.presentation.theme.*
import com.finfree.app.data.sync.SyncPreferences
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first
import com.finfree.app.data.security.SecurityPreferences
import com.finfree.app.data.auth.FirebaseAuthHelper
import com.finfree.app.data.preferences.FamilyPreferences
import com.google.firebase.auth.FirebaseAuth

@Composable
fun ProfileSettingsScreen(
    onBack: () -> Unit = {},
    onLogout: () -> Unit = {},
    onNavigateToRoute: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val securityPreferences = remember { SecurityPreferences(context) }
    val familyPreferences = remember { FamilyPreferences(context) }
    val scrollState = rememberScrollState()
    // Persist and restore selected avatar image URI
    val savedAvatarUri by familyPreferences.userAvatarUriFlow.collectAsState(initial = "")
    var localAvatarUri by remember { mutableStateOf<Uri?>(null) }

    // Sync from DataStore on first launch
    LaunchedEffect(savedAvatarUri) {
        if (savedAvatarUri.isNotBlank() && localAvatarUri == null) {
            localAvatarUri = Uri.parse(savedAvatarUri)
        }
    }

    // Gallery image picker
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            // Persist permission so URI survives app restart
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (e: Exception) { /* some URIs don't support this, ignore */ }
            localAvatarUri = uri
            coroutineScope.launch { familyPreferences.setUserAvatarUri(uri.toString()) }
        }
    }

    var darkMode by remember { mutableStateOf(true) }
    var pushNotifications by remember { mutableStateOf(true) }
    var billReminders by remember { mutableStateOf(true) }
    var dailyTip by remember { mutableStateOf(true) }
    
    val notificationPrefs = remember { com.finfree.app.data.preferences.NotificationPreferences(context) }
    var biometric by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    // Get real user data from Firebase Auth
    val firebaseUser = remember { FirebaseAuth.getInstance().currentUser }
    val userName = firebaseUser?.displayName ?: firebaseUser?.email?.substringBefore('@') ?: "User"
    val userPhone = firebaseUser?.phoneNumber ?: "Not set"
    val userEmail = firebaseUser?.email ?: "Not set"
    val avatarLetter = userName.firstOrNull()?.uppercase() ?: "U"

    // Cloud sync toggle
    val syncPreferences = remember { SyncPreferences(context) }
    var cloudSyncEnabled by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        cloudSyncEnabled = syncPreferences.isCloudSyncEnabled.first()
        pushNotifications = notificationPrefs.pushNotificationsEnabled.first()
        billReminders = notificationPrefs.billRemindersEnabled.first()
        dailyTip = notificationPrefs.dailyTipEnabled.first()
    }

    // Logout confirmation dialog
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Log Out", color = Color.White, fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to log out?", color = TextSecondary) },
            confirmButton = {
                TextButton(onClick = { showLogoutDialog = false; onLogout() }) {
                    Text("Log Out", color = StatusError, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel", color = EmeraldPrimary)
                }
            },
            containerColor = DarkSurface,
            shape = RoundedCornerShape(20.dp)
        )
    }

    Column(modifier = Modifier.fillMaxSize().background(DarkBackground)) {
        // ===== GRADIENT HEADER WITH PROFILE =====
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            EmeraldPrimary.copy(alpha = 0.15f),
                            DarkBackground
                        )
                    )
                )
        ) {
            Column {
                // Top bar
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
                    }
                    Text("Profile", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                }

                // Avatar + Info
                Column(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Avatar ring
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.clickable { imagePickerLauncher.launch("image/*") }
                    ) {
                        // Outer ring
                        Surface(
                            modifier = Modifier.size(88.dp),
                            shape = CircleShape,
                            color = Color.Transparent,
                            border = BorderStroke(2.dp, Brush.linearGradient(listOf(EmeraldPrimary, EmeraldPrimary.copy(alpha = 0.4f))))
                        ) {}
                        // Inner avatar: real photo OR letter fallback
                        if (localAvatarUri != null) {
                            AsyncImage(
                                model = localAvatarUri,
                                contentDescription = "Profile photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(CircleShape)
                            )
                        } else {
                            Surface(
                                modifier = Modifier.size(76.dp),
                                shape = CircleShape,
                                color = EmeraldPrimary.copy(alpha = 0.2f)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(avatarLetter, color = EmeraldPrimary, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        // Edit badge
                        Surface(
                            modifier = Modifier
                                .size(28.dp)
                                .align(Alignment.BottomEnd)
                                .clickable { imagePickerLauncher.launch("image/*") },
                            shape = CircleShape,
                            color = EmeraldPrimary,
                            shadowElevation = 4.dp
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.PhotoCamera, "Change Photo", tint = Color.White, modifier = Modifier.size(14.dp))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(userName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                    Text(userPhone, color = TextSecondary, fontSize = 14.sp)
                    if (userEmail != "Not set") {
                        Text(userEmail, color = TextSecondary.copy(alpha = 0.7f), fontSize = 12.sp)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Member since badge
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = EmeraldPrimary.copy(alpha = 0.12f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("⭐", fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("FinFree Member", color = EmeraldPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // ===== SCROLLABLE CONTENT =====
        Column(modifier = Modifier.fillMaxSize().verticalScroll(scrollState)) {
            Spacer(modifier = Modifier.height(8.dp))

            // ===== AUTO EXPENSE TRACKING =====
            SectionTitle("Auto Expense Tracking")
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                onClick = { onNavigateToRoute("auto_expense") }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.size(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = EmeraldPrimary.copy(alpha = 0.15f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.PhoneAndroid, "Auto Track", tint = EmeraldPrimary, modifier = Modifier.size(22.dp))
                        }
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Read SMS for Expenses", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                        Text("Auto-detect bank transactions from SMS", color = TextSecondary, fontSize = 12.sp)
                    }
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Go", tint = TextSecondary, modifier = Modifier.size(20.dp))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ===== PREFERENCES =====
            SectionTitle("Preferences")
            SettingsToggleItem(Icons.Default.Settings, "Dark Mode", darkMode) { darkMode = it }
            SettingsNavItem(Icons.Default.Star, "🎨 Theme", description = "Emerald") {
                onNavigateToRoute("settings/theme")
            }
            SettingsNavItem(Icons.Default.Place, "Language", description = "English")

            Spacer(modifier = Modifier.height(12.dp))

            // ===== NOTIFICATIONS =====
            SectionTitle("Notifications")
            SettingsToggleItem(Icons.Default.Notifications, "Push Notifications", pushNotifications) { enabled -> 
                pushNotifications = enabled
                coroutineScope.launch { notificationPrefs.setPushNotificationsEnabled(enabled) }
                if (enabled) com.onesignal.OneSignal.User.pushSubscription.optIn() 
                else com.onesignal.OneSignal.User.pushSubscription.optOut()
            }
            SettingsToggleItem(Icons.Default.DateRange, "Bill Reminders", billReminders) { enabled -> 
                billReminders = enabled
                coroutineScope.launch { notificationPrefs.setBillRemindersEnabled(enabled) }
            }
            SettingsToggleItem(Icons.Default.Star, "Daily Money Tip", dailyTip) { enabled -> 
                dailyTip = enabled
                coroutineScope.launch { notificationPrefs.setDailyTipEnabled(enabled) }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // ===== SECURITY =====
            SectionTitle("Security")

            val securityEnabled by securityPreferences.isSecurityEnabled.collectAsState(initial = false)
            val biometricEnabled by securityPreferences.isBiometricEnabled.collectAsState(initial = false)
            val hasPinSet by securityPreferences.hasPinSet.collectAsState(initial = false)

            SettingsToggleItem(Icons.Default.Fingerprint, "Biometric Lock", biometricEnabled) { enabled ->
                coroutineScope.launch {
                    if (enabled && !hasPinSet) {
                        // Must set PIN first
                        onNavigateToRoute("security/pin-setup")
                    } else {
                        securityPreferences.setBiometricEnabled(enabled)
                    }
                }
            }
            SettingsNavItem(Icons.Default.Lock, if (hasPinSet) "Change PIN" else "Set PIN", description = if (hasPinSet) "Active" else "Not set") {
                onNavigateToRoute("security/pin-setup")
            }

            Spacer(modifier = Modifier.height(12.dp))

            // ===== DATA & ACCOUNT =====
            SectionTitle("Data & Account")
            SettingsToggleItem(
                Icons.Default.Refresh, "Save Data in Account", cloudSyncEnabled
            ) {
                cloudSyncEnabled = it
                coroutineScope.launch { syncPreferences.setCloudSyncEnabled(it) }
            }
            SettingsNavItem(Icons.Default.Share, "Export Data (CSV/PDF)", description = "Download & share") {
                onNavigateToRoute("export")
            }
            SettingsNavItem(Icons.Default.Refresh, "Sync Status", description = if (cloudSyncEnabled) "Enabled" else "Local only")
            SettingsNavItem(Icons.Default.Info, "About FinFree", description = "v1.0.0")
            SettingsNavItem(Icons.Default.Email, "Privacy Policy")
            SettingsNavItem(Icons.Default.Star, "Rate Us ⭐", description = "Play Store")

            Spacer(modifier = Modifier.height(16.dp))

            // ===== LOGOUT =====
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = StatusError.copy(alpha = 0.08f)),
                onClick = { showLogoutDialog = true }
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.AutoMirrored.Filled.ExitToApp, "Logout", tint = StatusError)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Log Out", color = StatusError, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Footer
            Column(
                modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("FinFree v1.0.0", color = TextSecondary.copy(alpha = 0.5f), fontSize = 11.sp)
                Text("Made with ❤️ for India's financial freedom", color = TextSecondary.copy(alpha = 0.5f), fontSize = 11.sp)
            }
        }
    }
}

// ==================== SUB-COMPONENTS ====================

@Composable
fun SectionTitle(title: String) {
    Text(
        title,
        color = TextSecondary,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
    )
}

@Composable
fun SettingsToggleItem(
    icon: ImageVector,
    title: String,
    isChecked: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 2.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, title, tint = TextSecondary, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text(title, color = Color.White, fontSize = 15.sp, modifier = Modifier.weight(1f))
            Switch(
                checked = isChecked,
                onCheckedChange = onToggle,
                colors = SwitchDefaults.colors(
                    checkedTrackColor = EmeraldPrimary,
                    checkedThumbColor = Color.White,
                    uncheckedTrackColor = DarkSurfaceVariant,
                    uncheckedThumbColor = TextSecondary
                )
            )
        }
    }
}

@Composable
fun SettingsToggleItem(
    icon: ImageVector,
    title: String,
    description: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 2.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, title, tint = TextSecondary, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text(title, color = Color.White, fontSize = 15.sp, modifier = Modifier.weight(1f))
            Text(description, color = EmeraldPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.width(4.dp))
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Go", tint = TextSecondary, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
fun SettingsNavItem(
    icon: ImageVector,
    title: String,
    description: String? = null,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 2.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, title, tint = TextSecondary, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = Color.White, fontSize = 15.sp)
                if (description != null) {
                    Text(description, color = TextSecondary, fontSize = 12.sp)
                }
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Go", tint = TextSecondary, modifier = Modifier.size(18.dp))
        }
    }
}
