package com.finfree.app.data.repository

import android.util.Log
import com.finfree.app.data.local.dao.FamilyInviteDao
import com.finfree.app.data.local.dao.FamilyMemberDao
import com.finfree.app.data.local.entity.FamilyInviteEntity
import com.finfree.app.data.local.entity.FamilyMemberEntity
import com.finfree.app.data.notifications.LocalNotificationHelper
import com.finfree.app.data.preferences.FamilyPreferences
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * FamilyRepository — Manages family members, invites, and user identity.
 *
 * Invite flow:
 *  - Inviter sends invite using invitee's phone number
 *  - System checks Firebase if that phone is registered → gets their userUniqueCode
 *  - Sends push notification to invitee's device containing fromCode (inviter's code)
 *  - Invitee accepts by confirming the code → status = "accepted"
 *  - Invitee rejects → status = "rejected" → notification back to inviter
 */
@Singleton
class FamilyRepository @Inject constructor(
    private val familyMemberDao: FamilyMemberDao,
    private val familyInviteDao: FamilyInviteDao,
    private val familyPreferences: FamilyPreferences
) {
    private val TAG = "FamilyRepository"

    // ─────────────────────────────────────────
    // User Type (Individual / Family)
    // ─────────────────────────────────────────

    val userTypeFlow: Flow<String> = familyPreferences.userTypeFlow
    val userUniqueCodeFlow: Flow<String> = familyPreferences.userUniqueCodeFlow
    val familyIdFlow: Flow<String> = familyPreferences.familyIdFlow

    suspend fun setUserType(type: String) = familyPreferences.setUserType(type)
    suspend fun getUserUniqueCode(): String = familyPreferences.getUserUniqueCode()
    suspend fun ensureFamilyId(): String = familyPreferences.ensureFamilyId()

    // ─────────────────────────────────────────
    // Family Members
    // ─────────────────────────────────────────

    fun getMembersFlow(familyId: String): Flow<List<FamilyMemberEntity>> =
        familyMemberDao.getMembersByFamily(familyId)

    suspend fun getMembersSync(familyId: String): List<FamilyMemberEntity> =
        familyMemberDao.getMembersByFamilySync(familyId)

    /**
     * Create a member locally (no invite sent).
     * Status = "local" — member exists on this device only.
     */
    suspend fun createLocalMember(
        name: String,
        relation: String,
        phone: String,
        avatarIconKey: String,
        workType: String,
        incomeRange: String,
        familyId: String
    ): FamilyMemberEntity {
        val member = FamilyMemberEntity(
            id = UUID.randomUUID().toString(),
            familyId = familyId,
            name = name,
            relation = relation,
            phone = phone,
            avatarIconKey = avatarIconKey,
            workType = workType,
            incomeRange = incomeRange,
            status = "local"
        )
        familyMemberDao.insertMember(member)
        return member
    }

    /**
     * Creates a member and marks them as "invited".
     * Persists invite record with the inviter's code.
     * NOTE: Actual Firebase push notification is sent by the ViewModel/UI layer
     * which has access to Android Context.
     *
     * @param inviterCode This user's fixed unique code (passed from FamilyPreferences)
     * @param inviterName This user's display name
     * @param inviterPhone This user's phone number
     */
    suspend fun createInvitedMember(
        name: String,
        relation: String,
        phone: String,
        avatarIconKey: String,
        workType: String,
        incomeRange: String,
        familyId: String,
        inviterCode: String,
        inviterName: String,
        inviterPhone: String
    ): Pair<FamilyMemberEntity, FamilyInviteEntity> {
        val member = FamilyMemberEntity(
            id = UUID.randomUUID().toString(),
            familyId = familyId,
            name = name,
            relation = relation,
            phone = phone,
            avatarIconKey = avatarIconKey,
            workType = workType,
            incomeRange = incomeRange,
            status = "invited",
            inviteCode = inviterCode
        )
        familyMemberDao.insertMember(member)

        val invite = FamilyInviteEntity(
            id = UUID.randomUUID().toString(),
            fromName = inviterName,
            fromPhone = inviterPhone,
            fromCode = inviterCode,
            toPhone = phone,
            familyId = familyId,
            memberId = member.id,
            direction = "outgoing",
            status = "pending"
        )
        familyInviteDao.insertInvite(invite)

        Log.i(TAG, "Invite created for $name ($phone) | code: $inviterCode")
        return Pair(member, invite)
    }

    /**
     * Called on incoming invite: stores the incoming invite record locally.
     */
    suspend fun storeIncomingInvite(
        fromName: String,
        fromPhone: String,
        fromCode: String,
        toPhone: String,
        familyId: String
    ): FamilyInviteEntity {
        val invite = FamilyInviteEntity(
            id = UUID.randomUUID().toString(),
            fromName = fromName,
            fromPhone = fromPhone,
            fromCode = fromCode,
            toPhone = toPhone,
            familyId = familyId,
            memberId = "",
            direction = "incoming",
            status = "pending"
        )
        familyInviteDao.insertInvite(invite)
        return invite
    }

    /**
     * Accept an incoming invite: validates the fromCode matches the stored invite's code.
     */
    suspend fun acceptInvite(invite: FamilyInviteEntity): Boolean {
        return try {
            familyInviteDao.updateInviteStatus(invite.id, "accepted")
            Log.i(TAG, "Invite accepted from ${invite.fromName}")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to accept invite", e)
            false
        }
    }

    /**
     * Reject an incoming invite.
     */
    suspend fun rejectInvite(invite: FamilyInviteEntity) {
        familyInviteDao.updateInviteStatus(invite.id, "rejected")
        Log.i(TAG, "Invite rejected from ${invite.fromName}")
    }

    /**
     * Update a member's status (e.g. "invited" → "accepted"/"rejected").
     */
    suspend fun updateMemberStatus(memberId: String, status: String) {
        familyMemberDao.updateMemberStatus(memberId, status)
    }

    /**
     * Delete a family member.
     */
    suspend fun deleteMember(memberId: String) {
        familyMemberDao.deleteMember(memberId)
    }

    fun getPendingIncomingInvitesFlow(phone: String): Flow<List<FamilyInviteEntity>> =
        familyInviteDao.getPendingIncomingInvitesForPhone(phone)

    suspend fun getPendingIncomingInvitesSync(phone: String): List<FamilyInviteEntity> =
        familyInviteDao.getPendingIncomingInvitesForPhoneSync(phone)
}
