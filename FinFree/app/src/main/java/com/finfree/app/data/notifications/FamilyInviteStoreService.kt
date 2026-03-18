package com.finfree.app.data.notifications

import com.finfree.app.data.local.dao.FamilyInviteDao
import com.finfree.app.data.local.dao.FamilyMemberDao
import com.finfree.app.data.local.entity.FamilyInviteEntity
import com.finfree.app.data.preferences.FamilyPreferences
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FamilyInviteStoreService @Inject constructor(
    private val familyInviteDao: FamilyInviteDao,
    private val familyMemberDao: FamilyMemberDao,
    private val familyPreferences: FamilyPreferences,
    private val firestore: FirebaseFirestore,
    private val fcmSender: FcmNotificationSender
) {

    // ── Store incoming invite (receiver side) ──────────────────────
    suspend fun storePendingInvite(
        fromName: String,
        fromPhone: String,
        fromCode: String,
        familyId: String,
        memberId: String
    ) {
        val myPhone = familyPreferences.userPhoneFlow.firstOrNull() ?: return

        // Dedup — don't store if already exists
        if (familyInviteDao.getInviteByMemberId(memberId) != null) return

        val invite = FamilyInviteEntity(
            id        = UUID.randomUUID().toString(),
            direction = "incoming",
            fromName  = fromName,
            fromPhone = fromPhone,
            fromCode  = fromCode,
            toPhone   = myPhone,
            familyId  = familyId,
            memberId  = memberId,
            status    = "pending"
        )
        familyInviteDao.insertInvite(invite)
    }

    // ── Accept invite (receiver accepts → updates local + notifies sender) ──
    suspend fun acceptInvite(invite: FamilyInviteEntity, myName: String, myCode: String) {
        familyInviteDao.updateInviteStatus(invite.id, "accepted")

        firestore.collection("family_invites")
            .document(invite.id)
            .update("status", "accepted", "inviteeCode", myCode)
            .await()

        val inviterToken = getTokenForPhone(invite.fromPhone) ?: return
        fcmSender.sendPush(
            token = inviterToken,
            title = "Invite Accepted",
            body  = "$myName accepted your family invite!",
            data  = mapOf(
                "type"     to "invite_accepted",
                "byName"   to myName,
                "byCode"   to myCode,
                "memberId" to invite.memberId
            )
        )
    }

    // ── Reject invite (receiver rejects → notifies sender) ─────────
    suspend fun rejectInvite(invite: FamilyInviteEntity, myName: String) {
        familyInviteDao.updateInviteStatus(invite.id, "rejected")

        firestore.collection("family_invites")
            .document(invite.id)
            .update("status", "rejected")
            .await()

        val inviterToken = getTokenForPhone(invite.fromPhone) ?: return
        fcmSender.sendPush(
            token = inviterToken,
            title = "Invite Declined",
            body  = "$myName declined your family invite.",
            data  = mapOf(
                "type"     to "invite_rejected",
                "byName"   to myName,
                "memberId" to invite.memberId
            )
        )
    }

    // ── Update local member when inviter receives "accepted" push ──
    suspend fun markInviteAccepted(memberId: String) {
        familyMemberDao.updateMemberStatus(memberId, "accepted")
        familyInviteDao.updateInviteStatusByMemberId(memberId, "accepted")
    }

    // ── Update local member when inviter receives "rejected" push ──
    suspend fun markInviteRejected(memberId: String) {
        familyMemberDao.updateMemberStatus(memberId, "rejected")
        familyInviteDao.updateInviteStatusByMemberId(memberId, "rejected")
    }

    // ── Save this device's FCM token to Firestore ──────────────────
    suspend fun saveFcmToken(token: String) {
        val myPhone = familyPreferences.userPhoneFlow.firstOrNull() ?: return
        firestore.collection("users").document(myPhone)
            .update("fcmToken", token)
            .await()
    }

    private suspend fun getTokenForPhone(phone: String): String? = try {
        firestore.collection("users").document(phone).get().await().getString("fcmToken")
    } catch (e: Exception) { null }
}
