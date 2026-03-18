package com.finfree.app.data.local.dao

import androidx.room.*
import com.finfree.app.data.local.entity.FamilyInviteEntity
import com.finfree.app.data.local.entity.FamilyMemberEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FamilyMemberDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMember(member: FamilyMemberEntity)

    @Query("SELECT * FROM family_members WHERE familyId = :familyId ORDER BY createdAt ASC")
    fun getMembersByFamily(familyId: String): Flow<List<FamilyMemberEntity>>

    @Query("SELECT * FROM family_members WHERE familyId = :familyId ORDER BY createdAt ASC")
    suspend fun getMembersByFamilySync(familyId: String): List<FamilyMemberEntity>

    @Query("UPDATE family_members SET status = :status WHERE id = :id")
    suspend fun updateMemberStatus(id: String, status: String)

    @Query("DELETE FROM family_members WHERE id = :id")
    suspend fun deleteMember(id: String)

    @Query("SELECT * FROM family_members WHERE id = :id")
    suspend fun getMemberById(id: String): FamilyMemberEntity?

    @Query("SELECT COUNT(*) FROM family_members WHERE familyId = :familyId")
    suspend fun getMemberCount(familyId: String): Int
}

@Dao
interface FamilyInviteDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvite(invite: FamilyInviteEntity)

    @Query("SELECT * FROM family_invites WHERE familyId = :familyId ORDER BY createdAt DESC")
    fun getInvitesByFamily(familyId: String): Flow<List<FamilyInviteEntity>>

    @Query("SELECT * FROM family_invites WHERE toPhone = :phone AND status = 'pending' AND direction = 'incoming'")
    fun getPendingIncomingInvitesForPhone(phone: String): Flow<List<FamilyInviteEntity>>

    @Query("SELECT * FROM family_invites WHERE toPhone = :phone AND status = 'pending' AND direction = 'incoming'")
    suspend fun getPendingIncomingInvitesForPhoneSync(phone: String): List<FamilyInviteEntity>

    @Query("SELECT * FROM family_invites WHERE fromCode = :code AND status = 'pending'  LIMIT 1")
    suspend fun getInviteByFromCode(code: String): FamilyInviteEntity?

    @Query("UPDATE family_invites SET status = :status WHERE id = :id")
    suspend fun updateInviteStatus(id: String, status: String)

    @Query("UPDATE family_invites SET status = :status WHERE memberId = :memberId")
    suspend fun updateInviteStatusByMember(memberId: String, status: String)

    @Query("SELECT * FROM family_invites WHERE id = :id")
    suspend fun getInviteById(id: String): FamilyInviteEntity?

    // First single pending incoming invite (used to auto-show accept dialog)
    @Query("SELECT * FROM family_invites WHERE status = 'pending' AND direction = 'incoming' LIMIT 1")
    suspend fun getPendingIncomingInvite(): FamilyInviteEntity?

    // Check if invite for this memberId already stored (dedup)
    @Query("SELECT * FROM family_invites WHERE memberId = :memberId LIMIT 1")
    suspend fun getInviteByMemberId(memberId: String): FamilyInviteEntity?

    // Update by memberId — used when inviter receives accept/reject push
    @Query("UPDATE family_invites SET status = :status WHERE memberId = :memberId")
    suspend fun updateInviteStatusByMemberId(memberId: String, status: String)
}
