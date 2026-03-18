package com.finfree.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * FamilyMemberEntity — Stores each member added to the user's family group.
 *
 * @property status "local" (created locally, not on app) | "invited" (invite sent, pending) |
 *                  "accepted" (invite accepted, linked) | "rejected" (invite rejected)
 * @property inviteCode The inviter's fixed unique code used for this invite link.
 */
@Entity(tableName = "family_members")
data class FamilyMemberEntity(
    @PrimaryKey val id: String,
    val familyId: String,
    val name: String,
    val relation: String,        // "Spouse" | "Parent" | "Child" | "Sibling" | "Friend" | "Other"
    val phone: String,
    val avatarIconKey: String,   // Material icon key e.g. "person", "face", "boy", "girl", "elderly"
    val workType: String,        // "Job" | "Freelancer" | "Gig Worker" | "Student"
    val incomeRange: String,     // "0-15000" | "15000-30000" | "30000-50000" | "50000-80000" | "80000-100000" | "prefer_not"
    val status: String = "local",
    val inviteCode: String = "", // The inviter's userUniqueCode used to authenticate this invite
    val isOwner: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
