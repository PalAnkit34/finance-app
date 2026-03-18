package com.finfree.app.data.repository

import com.finfree.app.data.model.*
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for all challenge-related Firestore operations.
 * Injected via Hilt → used by ChallengeViewModel.
 */
@Singleton
class ChallengeRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    // ────────── Collection References ──────────
    private val challengesRef = firestore.collection(Challenge.COLLECTION)
    private val leaderboardRef = firestore.collection(UserRanking.COLLECTION)

    // ════════════════════════════════════════════
    //  CREATE CHALLENGE
    // ════════════════════════════════════════════

    /**
     * Creates a new challenge and adds the creator as the first participant.
     * Returns the generated challenge ID.
     */
    suspend fun createChallenge(
        challenge: Challenge,
        creatorParticipant: ChallengeParticipant
    ): String {
        val docRef = challengesRef.document()
        val challengeWithId = challenge.copy(
            id = docRef.id,
            inviteCode = generateInviteCode(),
            createdAt = System.currentTimeMillis()
        )

        // Write challenge document
        docRef.set(challengeWithId).await()

        // Add creator as first participant
        docRef.collection(ChallengeParticipant.SUBCOLLECTION)
            .document(creatorParticipant.userId)
            .set(creatorParticipant.copy(joinedAt = System.currentTimeMillis()))
            .await()

        return docRef.id
    }

    // ════════════════════════════════════════════
    //  JOIN CHALLENGE
    // ════════════════════════════════════════════

    /**
     * Finds a challenge by invite code.
     * Returns null if not found or if the challenge is not active.
     */
    suspend fun findByInviteCode(code: String): Challenge? {
        val snapshot = challengesRef
            .whereEqualTo("inviteCode", code)
            .whereEqualTo("status", Challenge.STATUS_ACTIVE)
            .limit(1)
            .get()
            .await()

        return snapshot.documents.firstOrNull()?.toObject(Challenge::class.java)
    }

    /**
     * Adds a participant to a challenge and increments participant count.
     */
    suspend fun joinChallenge(challengeId: String, participant: ChallengeParticipant) {
        val challengeDoc = challengesRef.document(challengeId)

        // Add participant
        challengeDoc.collection(ChallengeParticipant.SUBCOLLECTION)
            .document(participant.userId)
            .set(participant.copy(joinedAt = System.currentTimeMillis()))
            .await()

        // Increment participant count
        firestore.runTransaction { transaction ->
            val snapshot = transaction.get(challengeDoc)
            val currentCount = snapshot.getLong("participantCount")?.toInt() ?: 0
            transaction.update(challengeDoc, "participantCount", currentCount + 1)
        }.await()
    }

    // ════════════════════════════════════════════
    //  OBSERVE CHALLENGES (REAL-TIME)
    // ════════════════════════════════════════════

    /**
     * Observes all active challenges created by a user (real-time).
     */
    fun observeUserChallenges(userId: String): Flow<List<Challenge>> = callbackFlow {
        val listener = challengesRef
            .whereEqualTo("creatorId", userId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val challenges = snapshot?.toObjects(Challenge::class.java) ?: emptyList()
                trySend(challenges)
            }

        awaitClose { listener.remove() }
    }

    /**
     * Observes all public active challenges (for discovery).
     */
    fun observePublicChallenges(): Flow<List<Challenge>> = callbackFlow {
        val listener = challengesRef
            .whereEqualTo("visibility", Challenge.VISIBILITY_PUBLIC)
            .whereEqualTo("status", Challenge.STATUS_ACTIVE)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(20)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val challenges = snapshot?.toObjects(Challenge::class.java) ?: emptyList()
                trySend(challenges)
            }

        awaitClose { listener.remove() }
    }

    /**
     * Observes a single challenge by ID (real-time).
     */
    fun observeChallenge(challengeId: String): Flow<Challenge?> = callbackFlow {
        val listener = challengesRef.document(challengeId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val challenge = snapshot?.toObject(Challenge::class.java)
                trySend(challenge)
            }

        awaitClose { listener.remove() }
    }

    /**
     * Observes participants of a challenge (real-time).
     */
    fun observeParticipants(challengeId: String): Flow<List<ChallengeParticipant>> = callbackFlow {
        val listener = challengesRef.document(challengeId)
            .collection(ChallengeParticipant.SUBCOLLECTION)
            .orderBy("totalSaved", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val participants = snapshot?.toObjects(ChallengeParticipant::class.java) ?: emptyList()
                trySend(participants)
            }

        awaitClose { listener.remove() }
    }

    /**
     * Observes activity log of a challenge (real-time).
     */
    fun observeActivities(challengeId: String): Flow<List<ChallengeActivity>> = callbackFlow {
        val listener = challengesRef.document(challengeId)
            .collection(ChallengeActivity.SUBCOLLECTION)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .limit(20)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val activities = snapshot?.toObjects(ChallengeActivity::class.java) ?: emptyList()
                trySend(activities)
            }

        awaitClose { listener.remove() }
    }

    // ════════════════════════════════════════════
    //  UPDATE PROGRESS / LOG ACTIVITY
    // ════════════════════════════════════════════

    /**
     * Updates a participant's progress and total saved amount.
     */
    suspend fun updateParticipantProgress(
        challengeId: String,
        userId: String,
        progress: Float,
        totalSaved: Int,
        streak: Int
    ) {
        challengesRef.document(challengeId)
            .collection(ChallengeParticipant.SUBCOLLECTION)
            .document(userId)
            .update(
                mapOf(
                    "progress" to progress,
                    "totalSaved" to totalSaved,
                    "streak" to streak
                )
            ).await()
    }

    /**
     * Logs an activity entry in a challenge.
     */
    suspend fun logActivity(challengeId: String, activity: ChallengeActivity) {
        val docRef = challengesRef.document(challengeId)
            .collection(ChallengeActivity.SUBCOLLECTION)
            .document()

        docRef.set(activity.copy(id = docRef.id, timestamp = System.currentTimeMillis())).await()
    }

    // ════════════════════════════════════════════
    //  END CHALLENGE / DECLARE WINNER
    // ════════════════════════════════════════════

    /**
     * Marks a challenge as completed and determines the winner.
     * Awards virtual points to all participants.
     *
     * @return The winning participant (highest totalSaved), or null if no participants.
     */
    suspend fun endChallenge(challengeId: String): ChallengeParticipant? {
        // 1. Get all participants
        val participantsSnapshot = challengesRef.document(challengeId)
            .collection(ChallengeParticipant.SUBCOLLECTION)
            .orderBy("totalSaved", Query.Direction.DESCENDING)
            .get()
            .await()

        val participants = participantsSnapshot.toObjects(ChallengeParticipant::class.java)
        if (participants.isEmpty()) return null

        val winner = participants.first()

        // 2. Mark winner
        challengesRef.document(challengeId)
            .collection(ChallengeParticipant.SUBCOLLECTION)
            .document(winner.userId)
            .update("isWinner", true)
            .await()

        // 3. Mark challenge as completed
        challengesRef.document(challengeId)
            .update("status", Challenge.STATUS_COMPLETED)
            .await()

        // 4. Award points to all participants
        participants.forEach { participant ->
            val points = if (participant.userId == winner.userId) {
                PointRewards.CHALLENGE_WIN
            } else {
                PointRewards.CHALLENGE_COMPLETE
            }
            awardPoints(participant.userId, participant.displayName, points)
        }

        return winner
    }

    // ════════════════════════════════════════════
    //  LEADERBOARD / RANKING
    // ════════════════════════════════════════════

    /**
     * Awards virtual points to a user and updates their global ranking.
     */
    suspend fun awardPoints(userId: String, displayName: String, points: Int) {
        val userDoc = leaderboardRef.document(userId)

        firestore.runTransaction { transaction ->
            val snapshot = transaction.get(userDoc)

            if (snapshot.exists()) {
                val currentPoints = snapshot.getLong("totalPoints")?.toInt() ?: 0
                val newPoints = currentPoints + points
                transaction.update(userDoc, mapOf(
                    "totalPoints" to newPoints,
                    "tier" to UserRanking.tierFromPoints(newPoints)
                ))
            } else {
                // First time — create ranking entry
                val ranking = UserRanking(
                    userId = userId,
                    displayName = displayName,
                    totalPoints = points,
                    tier = UserRanking.tierFromPoints(points)
                )
                transaction.set(userDoc, ranking)
            }
        }.await()
    }

    /**
     * Observes the global leaderboard (top N users by points, real-time).
     */
    fun observeLeaderboard(limit: Int = 20): Flow<List<UserRanking>> = callbackFlow {
        val listener = leaderboardRef
            .orderBy("totalPoints", Query.Direction.DESCENDING)
            .limit(limit.toLong())
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val rankings = snapshot?.toObjects(UserRanking::class.java) ?: emptyList()
                // Assign computed rank
                val ranked = rankings.mapIndexed { index, ranking ->
                    ranking.copy(rank = index + 1)
                }
                trySend(ranked)
            }

        awaitClose { listener.remove() }
    }

    /**
     * Gets a single user's ranking.
     */
    suspend fun getUserRanking(userId: String): UserRanking? {
        return leaderboardRef.document(userId)
            .get()
            .await()
            .toObject(UserRanking::class.java)
    }

    // ════════════════════════════════════════════
    //  UTILS
    // ════════════════════════════════════════════

    /**
     * Generates a random 6-character alphanumeric invite code.
     * Format: "CHG-XXXXXX"
     */
    private fun generateInviteCode(): String {
        val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
        val random = (1..6).map { chars.random() }.joinToString("")
        return "CHG-$random"
    }
}
