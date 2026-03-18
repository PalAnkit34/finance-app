package com.finfree.app.presentation.screens.family

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.finfree.app.data.local.entity.FamilyInviteEntity

private val Bg     = Color(0xFF111111)
private val Em     = Color(0xFF00C96B)
private val BlueA  = Color(0xFF2979FF)
private val RedA   = Color(0xFFFF5252)
private val TxtP   = Color.White
private val TxtS   = Color(0xFF9E9E9E)

@Composable
fun InviteAcceptDialog(
    invite: FamilyInviteEntity,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onAccept: (enteredCode: String) -> Unit,
    onReject: () -> Unit,
    onDismiss: () -> Unit
) {
    // Pre-fill with fromCode from notification payload
    var codeInput by remember { mutableStateOf(invite.fromCode) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Bg)
                .border(1.dp, Em.copy(alpha = 0.25f), RoundedCornerShape(28.dp))
                .padding(28.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {

                // Avatar icon
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(Em.copy(0.2f), BlueA.copy(0.15f)))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.GroupAdd, "Invite", tint = Em, modifier = Modifier.size(36.dp))
                }
                Spacer(Modifier.height(16.dp))

                // Heading
                Text(
                    buildAnnotatedString {
                        withStyle(SpanStyle(color = Em, fontWeight = FontWeight.Bold)) {
                            append(invite.fromName)
                        }
                        withStyle(SpanStyle(color = TxtP)) {
                            append(" wants to add you\nto their family")
                        }
                    },
                    fontSize = 18.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 26.sp
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Confirm their invite code below to join.",
                    color = TxtS, fontSize = 12.sp, textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(24.dp))

                // Code Input
                OutlinedTextField(
                    value = codeInput,
                    onValueChange = { codeInput = it.uppercase().take(8) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Invite Code", color = TxtS, fontSize = 13.sp) },
                    placeholder = { Text("e.g. FINFK7X2", color = TxtS.copy(0.5f)) },
                    singleLine = true,
                    leadingIcon = {
                        Icon(Icons.Default.VpnKey, "Code", tint = Em, modifier = Modifier.size(20.dp))
                    },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor    = Em,
                        unfocusedBorderColor  = Color.White.copy(0.15f),
                        focusedTextColor      = TxtP,
                        unfocusedTextColor    = TxtP,
                        cursorColor           = Em
                    ),
                    shape = RoundedCornerShape(14.dp),
                    isError = errorMessage != null
                )

                // Error
                AnimatedVisibility(visible = errorMessage != null, enter = fadeIn(), exit = fadeOut()) {
                    Row(
                        modifier = Modifier.padding(top = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.ErrorOutline, "Error", tint = RedA, modifier = Modifier.size(14.dp))
                        Text(errorMessage ?: "", color = RedA, fontSize = 12.sp)
                    }
                }

                Spacer(Modifier.height(24.dp))

                // Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Reject
                    OutlinedButton(
                        onClick = onReject,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = RedA),
                        enabled = !isLoading
                    ) {
                        Icon(Icons.Default.Close, "Reject", tint = RedA, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Reject", color = RedA, fontWeight = FontWeight.SemiBold)
                    }

                    // Accept
                    Button(
                        onClick = { onAccept(codeInput.trim()) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Em),
                        enabled = !isLoading && codeInput.length == 8
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Default.Check, "Accept", tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Accept", color = Color.White, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))
                Text(
                    "The code must match what ${invite.fromName} shared with you.",
                    color = TxtS.copy(0.6f), fontSize = 11.sp, textAlign = TextAlign.Center
                )
            }
        }
    }
}
