package com.finfree.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * FamilyInviteEntity — Stores outgoing and incoming invite records.
 *
 * Each user has a fixed [userUniqueCode] generated at registration.
 * The invite flow uses this code to authenticate connections.
 *
 * @property direction "outgoing" (I invited someone) | "incoming" (someone invited me)
 * @property fromCode The inviter's fixed userUniqueCode — used to verify the invite
 * @property status   "pending" | "accepted" | "rejected"
 */
@Entity(tableName = "family_invites")
data class FamilyInviteEntity(
    @PrimaryKey val id: String,
    val fromName: String,
    val fromPhone: String,
    val fromCode: String,         // Inviter's fixed unique code (used to accept)
    val toPhone: String,
    val familyId: String,
    val memberId: String,         // Links to FamilyMemberEntity.id
    val direction: String = "outgoing",
    val status: String = "pending",
    val createdAt: Long = System.currentTimeMillis()
)
