package com.finfree.app.data.model

/**
 * ═══════════════════════════════════════════════════════
 *  Firestore Data Models for Gamified Challenge System
 * ═══════════════════════════════════════════════════════
 *
 * Firestore Structure:
 *   /challenges/{challengeId}                      → Challenge
 *   /challenges/{challengeId}/participants/{uId}   → ChallengeParticipant
 *   /challenges/{challengeId}/activities/{actId}   → ChallengeActivity
 *   /leaderboard/{userId}                          → UserRanking
 */

// ──────────────── CHALLENGE ────────────────

/**
 * Represents a challenge document in Firestore.
 *
 * @property id Auto-generated Firestore document ID.
 * @property name Display name, e.g. "No Coffee Month".
 * @property description Short description of the challenge.
 * @property category One of: Saving, Spending Limit, Investment, Debt Payoff.
 * @property type ChallengeType: EXPENSE_TRACKING, EDUCATIONAL, CUSTOM.
 * @property visibility PRIVATE, FRIENDS_ONLY, PUBLIC.
 * @property targetAmount Goal amount in ₹ (e.g. 3000).
 * @property rules User-defined rules for the challenge.
 * @property penalty Optional penalty text if user breaks rules.
 * @property startDate ISO date string (e.g. "2026-03-01").
 * @property endDate ISO date string (e.g. "2026-03-31").
 * @property period Weekly, Monthly, or Custom duration.
 * @property dailyLimit Optional daily spending limit in ₹.
 * @property creatorId Firebase UID of the creator.
 * @property creatorName Display name of the creator.
 * @property inviteCode 6-char alphanumeric code for Private/Friends-Only challenges.
 * @property status ACTIVE, COMPLETED, CANCELLED.
 * @property participantCount Denormalized count for list display.
 * @property createdAt Firestore server timestamp (millis).
 */
data class Challenge(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val category: String = "",             // Saving | Spending Limit | Investment | Debt Payoff
    val type: String = "EXPENSE_TRACKING", // EXPENSE_TRACKING | EDUCATIONAL | CUSTOM
    val visibility: String = "PRIVATE",    // PRIVATE | FRIENDS_ONLY | PUBLIC
    val targetAmount: Int = 0,
    val rules: String = "",
    val penalty: String = "",
    val startDate: String = "",
    val endDate: String = "",
    val period: String = "Monthly",        // Weekly | Monthly | Custom
    val dailyLimit: Int = 0,
    val creatorId: String = "",
    val creatorName: String = "",
    val inviteCode: String = "",
    val status: String = "ACTIVE",         // ACTIVE | COMPLETED | CANCELLED
    val participantCount: Int = 0,
    val createdAt: Long = 0L
) {
    /** Firestore requires a no-arg constructor — this class already has defaults. */
    companion object {
        const val COLLECTION = "challenges"

        // Visibility options
        const val VISIBILITY_PRIVATE = "PRIVATE"
        const val VISIBILITY_FRIENDS = "FRIENDS_ONLY"
        const val VISIBILITY_PUBLIC = "PUBLIC"

        // Status options
        const val STATUS_ACTIVE = "ACTIVE"
        const val STATUS_COMPLETED = "COMPLETED"
        const val STATUS_CANCELLED = "CANCELLED"

        // Challenge types
        const val TYPE_EXPENSE = "EXPENSE_TRACKING"
        const val TYPE_EDUCATIONAL = "EDUCATIONAL"
        const val TYPE_CUSTOM = "CUSTOM"
    }
}

// ──────────────── PARTICIPANT ────────────────

/**
 * A participant in a challenge. Stored as a subcollection.
 * Document ID = Firebase UID.
 *
 * @property userId Firebase UID.
 * @property displayName User's display name.
 * @property progress 0.0 to 1.0 representing completion percentage.
 * @property totalSaved Amount saved/tracked so far in ₹.
 * @property streak Consecutive days of compliance.
 * @property pointsEarned Points earned from this challenge specifically.
 * @property joinedAt Epoch millis when user joined.
 * @property isWinner Set to true when challenge ends and this user wins.
 */
data class ChallengeParticipant(
    val userId: String = "",
    val displayName: String = "",
    val progress: Float = 0f,
    val totalSaved: Int = 0,
    val streak: Int = 0,
    val pointsEarned: Int = 0,
    val joinedAt: Long = 0L,
    val isWinner: Boolean = false
) {
    companion object {
        const val SUBCOLLECTION = "participants"
    }
}

// ──────────────── ACTIVITY ────────────────

/**
 * An activity log entry in a challenge. Stored as a subcollection.
 *
 * @property id Auto-generated Firestore document ID.
 * @property userId Firebase UID of the user who logged this.
 * @property userName Display name (denormalized for fast display).
 * @property emoji Activity emoji (e.g. "☕", "💰").
 * @property description What happened (e.g. "Skipped morning coffee").
 * @property amount Optional amount saved (e.g. 150).
 * @property timestamp Epoch millis.
 */
data class ChallengeActivity(
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val emoji: String = "",
    val description: String = "",
    val amount: Int = 0,
    val timestamp: Long = 0L
) {
    companion object {
        const val SUBCOLLECTION = "activities"
    }
}

// ──────────────── USER RANKING (GLOBAL LEADERBOARD) ────────────────

/**
 * Global user ranking. Stored at `/leaderboard/{userId}`.
 *
 * @property userId Firebase UID (document ID).
 * @property displayName User's display name.
 * @property totalPoints Cumulative points from all challenges.
 * @property rank Computed rank (updated when points change).
 * @property tier Badge tier based on points: Bronze → Silver → Gold → Diamond → Champion.
 * @property challengesWon Total number of challenges won.
 * @property challengesCompleted Total number of challenges completed (win or lose).
 * @property currentStreak Current active streak across challenges.
 * @property longestStreak Longest streak ever achieved.
 * @property totalSaved Total ₹ saved across all challenges.
 */
data class UserRanking(
    val userId: String = "",
    val displayName: String = "",
    val totalPoints: Int = 0,
    val rank: Int = 0,
    val tier: String = "Bronze",
    val challengesWon: Int = 0,
    val challengesCompleted: Int = 0,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val totalSaved: Int = 0
) {
    companion object {
        const val COLLECTION = "leaderboard"

        /**
         * Returns the tier name based on accumulated points.
         *
         * 0–499      → Bronze
         * 500–1499   → Silver
         * 1500–3999  → Gold
         * 4000–9999  → Diamond
         * 10000+     → Champion
         */
        fun tierFromPoints(points: Int): String = when {
            points >= 10000 -> "Champion"
            points >= 4000  -> "Diamond"
            points >= 1500  -> "Gold"
            points >= 500   -> "Silver"
            else            -> "Bronze"
        }

        fun tierEmoji(tier: String): String = when (tier) {
            "Champion" -> "🏆"
            "Diamond"  -> "💎"
            "Gold"     -> "🥇"
            "Silver"   -> "🥈"
            "Bronze"   -> "🥉"
            else       -> "🏅"
        }
    }
}

// ──────────────── POINT REWARDS ────────────────

/**
 * Defines how many virtual points are awarded for various achievements.
 */
object PointRewards {
    const val CHALLENGE_WIN = 500            // Winning a challenge
    const val CHALLENGE_COMPLETE = 200       // Completing (but not winning) a challenge
    const val DAILY_STREAK_BONUS = 10        // Per day of streak
    const val MILESTONE_25 = 50              // Reaching 25% milestone
    const val MILESTONE_50 = 100             // Reaching 50% milestone
    const val MILESTONE_75 = 150             // Reaching 75% milestone
    const val MILESTONE_100 = 200            // Reaching 100% milestone
    const val ACTIVITY_LOG = 5               // Logging an activity entry
}
