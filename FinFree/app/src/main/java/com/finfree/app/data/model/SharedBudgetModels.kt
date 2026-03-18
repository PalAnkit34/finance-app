package com.finfree.app.data.model

/**
 * ═══════════════════════════════════════════════════════
 *  Firestore Data Models for Real-Time Shared Budget
 * ═══════════════════════════════════════════════════════
 *
 * Firestore Structure:
 *   /sharedBudgets/{budgetId}                     → FirestoreSharedBudget
 *   /sharedBudgets/{budgetId}/members/{memberId}  → FirestoreBudgetMember
 *   /sharedBudgets/{budgetId}/expenses/{expId}    → FirestoreBudgetExpense
 *   /sharedBudgets/{budgetId}/categories/{catId}  → FirestoreBudgetCategory
 *   /budgetInvites/{inviteCode}                   → BudgetInvite
 *
 * These DTOs map to/from Firestore documents and are also used
 * to sync with local Room entities.
 */

// ──────────────── SHARED BUDGET ────────────────

/**
 * Firestore representation of a shared budget.
 * Maps to/from the existing [com.finfree.app.data.local.entity.SharedBudgetEntity].
 */
data class FirestoreSharedBudget(
    val id: String = "",
    val name: String = "",
    val totalBudget: Int = 0,
    val month: String = "",              // "2026-03"
    val ownerUserId: String = "",        // Firebase UID
    val ownerPhone: String = "",
    val ownerName: String = "",
    val createdAt: Long = 0L,
    val lastModified: Long = 0L
) {
    companion object {
        const val COLLECTION = "sharedBudgets"
    }
}

// ──────────────── BUDGET MEMBER ────────────────

/**
 * A member in a shared budget (Firestore subcollection).
 */
data class FirestoreBudgetMember(
    val id: String = "",
    val budgetId: String = "",
    val name: String = "",
    val phone: String = "",
    val userId: String = "",             // Firebase UID (filled after acceptance)
    val deviceToken: String = "",        // FCM token for push notifications
    val status: String = "pending",      // owner | accepted | pending | rejected
    val isOwner: Boolean = false,
    val totalSpent: Int = 0              // Denormalized for quick settlement display
) {
    companion object {
        const val SUBCOLLECTION = "members"
    }
}

// ──────────────── BUDGET EXPENSE ────────────────

/**
 * An expense in a shared budget (Firestore subcollection).
 */
data class FirestoreBudgetExpense(
    val id: String = "",
    val budgetId: String = "",
    val memberId: String = "",
    val memberName: String = "",
    val category: String = "",
    val amount: Int = 0,
    val note: String = "",
    val date: String = "",               // "2026-03-02"
    val createdAt: Long = 0L
) {
    companion object {
        const val SUBCOLLECTION = "expenses"
    }
}

// ──────────────── BUDGET CATEGORY ────────────────

/**
 * A spending category in a shared budget (Firestore subcollection).
 */
data class FirestoreBudgetCategory(
    val id: String = "",
    val budgetId: String = "",
    val emoji: String = "",
    val name: String = "",
    val limitAmount: Int = 0
) {
    companion object {
        const val SUBCOLLECTION = "categories"
    }
}

// ──────────────── BUDGET INVITE ────────────────

/**
 * An invite code for joining a shared budget.
 * Stored at `/budgetInvites/{inviteCode}`.
 *
 * Invite code format: "BGT-XXXX" (alphanumeric).
 *
 * @property inviteCode The 8-char invite code (e.g. "BGT-1A2B").
 * @property budgetId The shared budget this invite links to.
 * @property budgetName Denormalized for display in the invite UI.
 * @property inviterUserId Firebase UID of the person who created the invite.
 * @property inviterName Display name of the inviter.
 * @property inviteePhone Phone number of the intended recipient (empty = open invite).
 * @property status pending | accepted | expired.
 * @property createdAt Epoch millis.
 * @property expiresAt Epoch millis — invite expires after 7 days.
 */
data class BudgetInvite(
    val inviteCode: String = "",
    val budgetId: String = "",
    val budgetName: String = "",
    val inviterUserId: String = "",
    val inviterName: String = "",
    val inviteePhone: String = "",
    val status: String = "pending",      // pending | accepted | expired
    val createdAt: Long = 0L,
    val expiresAt: Long = 0L
) {
    companion object {
        const val COLLECTION = "budgetInvites"

        /**
         * Generates a random invite code in the format "BGT-XXXX".
         */
        fun generateCode(): String {
            val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
            val random = (1..4).map { chars.random() }.joinToString("")
            return "BGT-$random"
        }
    }
}
