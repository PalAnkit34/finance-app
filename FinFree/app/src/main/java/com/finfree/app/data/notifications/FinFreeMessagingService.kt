package com.finfree.app.data.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.finfree.app.MainActivity
import com.finfree.app.R
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Handles incoming Firebase push notifications.
 *
 * For "family_invite" payloads:
 *  - Shows an in-app popable notification
 *  - Stores pending invite in local Room DB via [FamilyInviteStoreService]
 *
 * Payload format expected:
 * {
 *   "type": "family_invite",
 *   "fromName": "Rahul",
 *   "fromCode": "FINFK7X2",
 *   "fromPhone": "9876543210",
 *   "familyId": "fam_xxx",
 *   "memberId": "mem_xxx"
 * }
 */
@AndroidEntryPoint
class FinFreeMessagingService : FirebaseMessagingService() {

    @Inject lateinit var inviteStoreService: FamilyInviteStoreService

    private val scope = CoroutineScope(Dispatchers.IO)

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val data = message.data

        when (data["type"]) {
            "family_invite" -> handleFamilyInvite(data)
            "invite_accepted" -> handleInviteAccepted(data)
            "invite_rejected" -> handleInviteRejected(data)
        }
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        // Save FCM token to Firestore for this user
        scope.launch { inviteStoreService.saveFcmToken(token) }
    }

    // ── Family Invite received ─────────────────────────────────────
    private fun handleFamilyInvite(data: Map<String, String>) {
        val fromName  = data["fromName"]  ?: "Someone"
        val fromCode  = data["fromCode"]  ?: ""
        val fromPhone = data["fromPhone"] ?: ""
        val familyId  = data["familyId"]  ?: ""
        val memberId  = data["memberId"]  ?: ""

        // 1. Store in Room DB so InviteScreen can read it
        scope.launch {
            inviteStoreService.storePendingInvite(
                fromName  = fromName,
                fromPhone = fromPhone,
                fromCode  = fromCode,
                familyId  = familyId,
                memberId  = memberId
            )
        }

        // 2. Show system notification with deep-link into accept dialog
        showNotification(
            title   = "Family Invite",
            body    = "$fromName invited you to join their family on FinFree",
            deepLink = "finfree://invite/accept?fromCode=$fromCode&fromName=$fromName&memberId=$memberId&familyId=$familyId"
        )
    }

    // ── Invite Accepted ────────────────────────────────────────────
    private fun handleInviteAccepted(data: Map<String, String>) {
        val byName   = data["byName"]   ?: "Your invitee"
        val memberId = data["memberId"] ?: ""

        scope.launch { inviteStoreService.markInviteAccepted(memberId) }

        showNotification(
            title    = "Invite Accepted",
            body     = "$byName accepted your family invite!",
            deepLink = "finfree://accounts"
        )
    }

    // ── Invite Rejected ────────────────────────────────────────────
    private fun handleInviteRejected(data: Map<String, String>) {
        val byName   = data["byName"]   ?: "Your invitee"
        val memberId = data["memberId"] ?: ""

        scope.launch { inviteStoreService.markInviteRejected(memberId) }

        showNotification(
            title    = "Invite Declined",
            body     = "$byName declined your family invite.",
            deepLink = "finfree://accounts"
        )
    }

    // ── Show system notification ───────────────────────────────────
    private fun showNotification(title: String, body: String, deepLink: String) {
        val channelId = "family_invites"
        val manager   = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId, "Family Invites", NotificationManager.IMPORTANCE_HIGH
            ).apply { description = "Family invite notifications" }
            manager.createNotificationChannel(channel)
        }

        val intent = Intent(this, MainActivity::class.java).apply {
            putExtra("deep_link", deepLink)
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .build()

        manager.notify(System.currentTimeMillis().toInt(), notification)
    }
}
