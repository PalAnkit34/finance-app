package com.finfree.app.presentation.screens.expenses

import android.Manifest
import android.content.ContentResolver
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.ContactsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.finfree.app.presentation.theme.*
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// =====================================================
// Contact info for split participants
// =====================================================

data class SplitContact(
    val name: String,
    val phone: String,
    val isFinFreeUser: Boolean = false, // matched in our database
    val userId: String = ""             // Firebase UID if registered
)

// =====================================================
// Split Expense Bottom Sheet
// =====================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SplitExpenseSheet(
    totalAmount: Int,
    category: String,
    onDismiss: () -> Unit,
    onConfirmSplit: (participants: List<SplitContact>) -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // State
    var contacts by remember { mutableStateOf<List<SplitContact>>(emptyList()) }
    var selectedContacts by remember { mutableStateOf<Set<String>>(emptySet()) } // phone numbers
    var isLoadingContacts by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var contactsPermissionGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS)
                    == PackageManager.PERMISSION_GRANTED
        )
    }

    // Per-person amount (equal split)
    val splitCount = selectedContacts.size + 1 // +1 for the user
    val perPersonAmount = if (splitCount > 1) totalAmount / splitCount else totalAmount
    val remainder = if (splitCount > 1) totalAmount % splitCount else 0

    // Permission launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        contactsPermissionGranted = granted
        if (granted) {
            isLoadingContacts = true
            coroutineScope.launch {
                contacts = loadDeviceContacts(context.contentResolver)
                isLoadingContacts = false
            }
        }
    }

    // Auto-load contacts when permission is already granted
    LaunchedEffect(contactsPermissionGranted) {
        if (contactsPermissionGranted && contacts.isEmpty()) {
            isLoadingContacts = true
            contacts = loadDeviceContacts(context.contentResolver)
            isLoadingContacts = false
        }
    }

    // Filtered contacts
    val filteredContacts = if (searchQuery.isBlank()) {
        contacts
    } else {
        contacts.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
            it.phone.contains(searchQuery)
        }
    }

    // Separate FinFree users and non-users
    val finFreeUsers = filteredContacts.filter { it.isFinFreeUser }
    val nonUsers = filteredContacts.filter { !it.isFinFreeUser }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = DarkSurface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = {
            Surface(
                modifier = Modifier
                    .padding(top = 12.dp)
                    .width(40.dp)
                    .height(4.dp),
                shape = RoundedCornerShape(2.dp),
                color = DarkSurfaceVariant
            ) {}
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f)
                .padding(horizontal = 20.dp)
        ) {
            // ===== HEADER =====
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Split Expense",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, "Close", tint = TextSecondary)
                }
            }

            // ===== AMOUNT SUMMARY =====
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ExpenseRed.copy(alpha = 0.1f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Total Amount", color = TextSecondary, fontSize = 13.sp)
                        Text(
                            "₹$totalAmount",
                            color = ExpenseRed,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (selectedContacts.isNotEmpty()) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Per Person", color = TextSecondary, fontSize = 13.sp)
                            Text(
                                "₹$perPersonAmount",
                                color = Color.White,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (remainder > 0) {
                                Text(
                                    "+₹$remainder for you",
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // ===== SELECTED COUNT =====
            if (selectedContacts.isNotEmpty()) {
                Text(
                    "${selectedContacts.size} friend${if (selectedContacts.size > 1) "s" else ""} selected · Split ${splitCount} ways",
                    color = EmeraldPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            // ===== SEARCH BAR =====
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search contacts...") },
                leadingIcon = { Icon(Icons.Default.Search, "Search", tint = TextSecondary) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = EmeraldPrimary,
                    unfocusedBorderColor = DarkSurfaceVariant,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = EmeraldPrimary,
                    focusedPlaceholderColor = TextSecondary,
                    unfocusedPlaceholderColor = TextSecondary
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            // ===== PERMISSION REQUIRED =====
            if (!contactsPermissionGranted) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = DarkBackground,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.Contacts, "Contacts", tint = TextSecondary, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Contact Permission Required", color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text("Allow access to your contacts to find friends on FinFree", color = TextSecondary, fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { permissionLauncher.launch(Manifest.permission.READ_CONTACTS) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                        ) {
                            Text("Grant Permission")
                        }
                    }
                }
            } else if (isLoadingContacts) {
                // Loading
                Box(
                    modifier = Modifier.fillMaxWidth().height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = EmeraldPrimary)
                }
            } else {
                // ===== CONTACT LIST =====
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    // FinFree Users Section
                    if (finFreeUsers.isNotEmpty()) {
                        item {
                            Text(
                                "On FinFree",
                                color = EmeraldPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                        items(finFreeUsers) { contact ->
                            ContactRow(
                                contact = contact,
                                isSelected = selectedContacts.contains(contact.phone),
                                onToggle = {
                                    selectedContacts = if (selectedContacts.contains(contact.phone)) {
                                        selectedContacts - contact.phone
                                    } else {
                                        selectedContacts + contact.phone
                                    }
                                }
                            )
                        }
                    }

                    // Non-users section (invite)
                    if (nonUsers.isNotEmpty()) {
                        item {
                            Text(
                                "Invite to FinFree",
                                color = TextSecondary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                            )
                        }
                        items(nonUsers) { contact ->
                            InviteContactRow(
                                contact = contact,
                                onInvite = {
                                    val intent = getInviteShareIntent(contact.name)
                                    context.startActivity(Intent.createChooser(intent, "Invite ${contact.name}"))
                                }
                            )
                        }
                    }

                    // Empty state
                    if (filteredContacts.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier.fillMaxWidth().height(150.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    if (searchQuery.isNotBlank()) "No contacts found"
                                    else "No contacts available",
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // ===== CONFIRM BUTTON =====
            Button(
                onClick = {
                    val selected = contacts.filter { selectedContacts.contains(it.phone) }
                    onConfirmSplit(selected)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ExpenseRed,
                    disabledContainerColor = ExpenseRed.copy(alpha = 0.3f)
                ),
                enabled = selectedContacts.isNotEmpty()
            ) {
                Text(
                    if (selectedContacts.isNotEmpty())
                        "Split ₹$totalAmount with ${selectedContacts.size} friend${if (selectedContacts.size > 1) "s" else ""}"
                    else
                        "Select friends to split",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )
            }
        }
    }
}

// =====================================================
// Contact Row (FinFree user — selectable)
// =====================================================

@Composable
fun ContactRow(
    contact: SplitContact,
    isSelected: Boolean,
    onToggle: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onToggle),
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) EmeraldPrimary.copy(alpha = 0.1f) else Color.Transparent
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar
            Surface(
                modifier = Modifier.size(42.dp),
                shape = CircleShape,
                color = EmeraldPrimary.copy(alpha = 0.2f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        contact.name.first().uppercase(),
                        color = EmeraldPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    contact.name,
                    color = Color.White,
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = EmeraldPrimary.copy(alpha = 0.15f)
                    ) {
                        Text(
                            "FinFree",
                            color = EmeraldPrimary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(contact.phone, color = TextSecondary, fontSize = 12.sp)
                }
            }

            // Checkbox
            Checkbox(
                checked = isSelected,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(
                    checkedColor = EmeraldPrimary,
                    uncheckedColor = TextSecondary,
                    checkmarkColor = Color.White
                )
            )
        }
    }
}

// =====================================================
// Invite Contact Row (not on FinFree)
// =====================================================

@Composable
fun InviteContactRow(
    contact: SplitContact,
    onInvite: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Avatar
        Surface(
            modifier = Modifier.size(42.dp),
            shape = CircleShape,
            color = DarkSurfaceVariant
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    contact.name.first().uppercase(),
                    color = TextSecondary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                contact.name,
                color = Color.White.copy(alpha = 0.7f),
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(contact.phone, color = TextSecondary, fontSize = 12.sp)
        }

        // Invite button
        OutlinedButton(
            onClick = onInvite,
            shape = RoundedCornerShape(8.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldPrimary),
            border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.5f))
        ) {
            Icon(Icons.Default.Share, "Invite", modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Invite", fontSize = 12.sp)
        }
    }
}

// =====================================================
// Helper functions
// =====================================================

/**
 * Load device contacts, mark FinFree users.
 * TODO: In production, query Supabase/Firestore to check registered users.
 * For now, marks all contacts as non-FinFree (invite-only).
 */
suspend fun loadDeviceContacts(resolver: ContentResolver): List<SplitContact> = withContext(Dispatchers.IO) {
    val contactList = mutableListOf<SplitContact>()
    val cursor = resolver.query(
        ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
        arrayOf(
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
            ContactsContract.CommonDataKinds.Phone.NUMBER
        ),
        null, null,
        ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC"
    )

    cursor?.use {
        val nameIdx = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
        val phoneIdx = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)

        while (it.moveToNext()) {
            val name = it.getString(nameIdx) ?: continue
            val phone = it.getString(phoneIdx)?.replace("\\s".toRegex(), "") ?: continue
            contactList.add(SplitContact(name = name, phone = phone, isFinFreeUser = false))
        }
    }

    // Deduplicate by phone number
    val deduplicated = contactList.distinctBy { it.phone }

    // TODO: Check registered users against Supabase/Firestore
    // For now, all contacts are non-FinFree users.
    // In production:
    // val registeredPhones = supabaseClient.from("users").select()...
    // deduplicated.map { c -> c.copy(isFinFreeUser = registeredPhones.contains(c.phone)) }

    deduplicated
}

/**
 * Create share intent for inviting a friend to download FinFree
 */
fun getInviteShareIntent(friendName: String): Intent {
    val message = "Hey $friendName! 👋\n\n" +
            "I'm using FinFree to track my expenses and want to split some with you.\n\n" +
            "Download FinFree: https://play.google.com/store/apps/details?id=com.finfree.app"

    return Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, message)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
}
