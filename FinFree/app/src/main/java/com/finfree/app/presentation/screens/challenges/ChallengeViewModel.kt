package com.finfree.app.presentation.screens.challenges

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finfree.app.data.auth.FirebaseAuthHelper
import com.finfree.app.data.model.*
import com.finfree.app.data.repository.ChallengeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

// ════════════════════════════════════════════════
//  UI STATE
// ════════════════════════════════════════════════

/**
 * State for the Challenges list screens (SavingsChallengesScreen).
 */
data class ChallengesListUiState(
    val myChallenges: List<Challenge> = emptyList(),
    val publicChallenges: List<Challenge> = emptyList(),
    val leaderboard: List<UserRanking> = emptyList(),
    val myRanking: UserRanking? = null,
    val isLoading: Boolean = true,
    val error: String? = null
)

/**
 * State for a single Challenge Detail screen.
 */
data class ChallengeDetailUiState(
    val challenge: Challenge? = null,
    val participants: List<ChallengeParticipant> = emptyList(),
    val activities: List<ChallengeActivity> = emptyList(),
    val myParticipation: ChallengeParticipant? = null,
    val isLoading: Boolean = true,
    val error: String? = null
)

/**
 * State for the Create Challenge flow.
 */
data class CreateChallengeUiState(
    val isCreating: Boolean = false,
    val createdChallengeId: String? = null,
    val inviteCode: String? = null,
    val error: String? = null
)

/**
 * State for the Join Challenge flow.
 */
data class JoinChallengeUiState(
    val isJoining: Boolean = false,
    val foundChallenge: Challenge? = null,
    val joinSuccess: Boolean = false,
    val error: String? = null
)

// ════════════════════════════════════════════════
//  VIEW MODEL
// ════════════════════════════════════════════════

@HiltViewModel
class ChallengeViewModel @Inject constructor(
    private val repository: ChallengeRepository,
    private val authHelper: FirebaseAuthHelper
) : ViewModel() {

    private val userId get() = authHelper.currentUser?.uid ?: ""
    private val userName get() = authHelper.currentUser?.displayName ?: "User"

    // ── State Flows ──
    private val _listState = MutableStateFlow(ChallengesListUiState())
    val listState: StateFlow<ChallengesListUiState> = _listState.asStateFlow()

    private val _detailState = MutableStateFlow(ChallengeDetailUiState())
    val detailState: StateFlow<ChallengeDetailUiState> = _detailState.asStateFlow()

    private val _createState = MutableStateFlow(CreateChallengeUiState())
    val createState: StateFlow<CreateChallengeUiState> = _createState.asStateFlow()

    private val _joinState = MutableStateFlow(JoinChallengeUiState())
    val joinState: StateFlow<JoinChallengeUiState> = _joinState.asStateFlow()

    init {
        loadChallenges()
        loadLeaderboard()
        loadMyRanking()
    }

    // ════════════════════════════════════════════
    //  LOAD / OBSERVE CHALLENGES
    // ════════════════════════════════════════════

    private fun loadChallenges() {
        if (userId.isEmpty()) return

        // My challenges (real-time)
        viewModelScope.launch {
            repository.observeUserChallenges(userId).collect { challenges ->
                _listState.update {
                    it.copy(myChallenges = challenges, isLoading = false)
                }
            }
        }

        // Public challenges (real-time)
        viewModelScope.launch {
            repository.observePublicChallenges().collect { challenges ->
                _listState.update {
                    it.copy(publicChallenges = challenges)
                }
            }
        }
    }

    private fun loadLeaderboard() {
        viewModelScope.launch {
            repository.observeLeaderboard(20).collect { rankings ->
                _listState.update {
                    it.copy(leaderboard = rankings)
                }
            }
        }
    }

    private fun loadMyRanking() {
        if (userId.isEmpty()) return
        viewModelScope.launch {
            try {
                val ranking = repository.getUserRanking(userId)
                _listState.update { it.copy(myRanking = ranking) }
            } catch (_: Exception) { }
        }
    }

    // ════════════════════════════════════════════
    //  CREATE CHALLENGE
    // ════════════════════════════════════════════

    /**
     * Creates a new challenge from the form data.
     *
     * @param name Challenge name
     * @param description Challenge description
     * @param category Category (Saving, Spending Limit, etc.)
     * @param targetAmount Goal amount in ₹
     * @param period Weekly | Monthly | Custom
     * @param dailyLimit Optional daily limit in ₹
     * @param rules Challenge rules text
     * @param penalty Optional penalty text
     * @param visibility PRIVATE | FRIENDS_ONLY | PUBLIC
     */
    fun createChallenge(
        name: String,
        description: String,
        category: String,
        targetAmount: Int,
        period: String,
        dailyLimit: Int,
        rules: String,
        penalty: String,
        visibility: String
    ) {
        if (userId.isEmpty()) {
            _createState.update { it.copy(error = "Please sign in first") }
            return
        }

        _createState.update { it.copy(isCreating = true, error = null) }

        viewModelScope.launch {
            try {
                // Calculate dates based on period
                val now = System.currentTimeMillis()
                val durationMillis = when (period) {
                    "Weekly" -> 7L * 24 * 60 * 60 * 1000
                    "Monthly" -> 30L * 24 * 60 * 60 * 1000
                    else -> 30L * 24 * 60 * 60 * 1000 // Default to Monthly
                }

                val startDate = java.time.LocalDate.now().toString()
                val endDate = java.time.LocalDate.now()
                    .plusDays(durationMillis / (24 * 60 * 60 * 1000))
                    .toString()

                val challenge = Challenge(
                    name = name,
                    description = description,
                    category = category,
                    targetAmount = targetAmount,
                    period = period,
                    dailyLimit = dailyLimit,
                    rules = rules,
                    penalty = penalty,
                    visibility = visibility,
                    startDate = startDate,
                    endDate = endDate,
                    creatorId = userId,
                    creatorName = userName,
                    participantCount = 1
                )

                val creatorParticipant = ChallengeParticipant(
                    userId = userId,
                    displayName = userName
                )

                val challengeId = repository.createChallenge(challenge, creatorParticipant)

                // Fetch the created challenge to get the invite code
                val created = repository.findByInviteCode("") // Will use the ID instead
                _createState.update {
                    it.copy(
                        isCreating = false,
                        createdChallengeId = challengeId,
                        error = null
                    )
                }
            } catch (e: Exception) {
                _createState.update {
                    it.copy(isCreating = false, error = e.message ?: "Failed to create challenge")
                }
            }
        }
    }

    /**
     * Resets the create state after navigation.
     */
    fun resetCreateState() {
        _createState.value = CreateChallengeUiState()
    }

    // ════════════════════════════════════════════
    //  JOIN CHALLENGE (VIA INVITE CODE)
    // ════════════════════════════════════════════

    /**
     * Searches for a challenge by invite code.
     */
    fun searchByInviteCode(code: String) {
        if (code.isBlank()) {
            _joinState.update { it.copy(error = "Please enter an invite code") }
            return
        }

        _joinState.update { it.copy(isJoining = true, error = null) }

        viewModelScope.launch {
            try {
                val challenge = repository.findByInviteCode(code.trim().uppercase())
                if (challenge != null) {
                    _joinState.update {
                        it.copy(isJoining = false, foundChallenge = challenge)
                    }
                } else {
                    _joinState.update {
                        it.copy(isJoining = false, error = "No active challenge found with this code")
                    }
                }
            } catch (e: Exception) {
                _joinState.update {
                    it.copy(isJoining = false, error = e.message ?: "Search failed")
                }
            }
        }
    }

    /**
     * Joins a found challenge.
     */
    fun joinChallenge(challengeId: String) {
        if (userId.isEmpty()) {
            _joinState.update { it.copy(error = "Please sign in first") }
            return
        }

        _joinState.update { it.copy(isJoining = true, error = null) }

        viewModelScope.launch {
            try {
                val participant = ChallengeParticipant(
                    userId = userId,
                    displayName = userName
                )
                repository.joinChallenge(challengeId, participant)
                _joinState.update {
                    it.copy(isJoining = false, joinSuccess = true)
                }
            } catch (e: Exception) {
                _joinState.update {
                    it.copy(isJoining = false, error = e.message ?: "Failed to join challenge")
                }
            }
        }
    }

    /**
     * Resets the join state after navigation.
     */
    fun resetJoinState() {
        _joinState.value = JoinChallengeUiState()
    }

    // ════════════════════════════════════════════
    //  CHALLENGE DETAIL (OBSERVE SINGLE CHALLENGE)
    // ════════════════════════════════════════════

    /**
     * Starts observing a specific challenge and its participants/activities.
     * Call when navigating to ChallengeDetailScreen.
     */
    fun loadChallengeDetail(challengeId: String) {
        _detailState.update { it.copy(isLoading = true) }

        // Challenge data (real-time)
        viewModelScope.launch {
            repository.observeChallenge(challengeId).collect { challenge ->
                _detailState.update {
                    it.copy(challenge = challenge, isLoading = false)
                }
            }
        }

        // Participants (real-time)
        viewModelScope.launch {
            repository.observeParticipants(challengeId).collect { participants ->
                val myParticipation = participants.find { it.userId == userId }
                _detailState.update {
                    it.copy(
                        participants = participants,
                        myParticipation = myParticipation
                    )
                }
            }
        }

        // Activities (real-time)
        viewModelScope.launch {
            repository.observeActivities(challengeId).collect { activities ->
                _detailState.update {
                    it.copy(activities = activities)
                }
            }
        }
    }

    // ════════════════════════════════════════════
    //  LOG ACTIVITY / UPDATE PROGRESS
    // ════════════════════════════════════════════

    /**
     * Logs an activity entry and awards points.
     */
    fun logActivity(
        challengeId: String,
        emoji: String,
        description: String,
        amount: Int = 0
    ) {
        viewModelScope.launch {
            try {
                val activity = ChallengeActivity(
                    userId = userId,
                    userName = userName,
                    emoji = emoji,
                    description = description,
                    amount = amount
                )
                repository.logActivity(challengeId, activity)

                // Award activity log points
                repository.awardPoints(userId, userName, PointRewards.ACTIVITY_LOG)

                // Update participant progress
                val currentDetail = _detailState.value
                val myData = currentDetail.myParticipation ?: return@launch
                val challenge = currentDetail.challenge ?: return@launch

                val newSaved = myData.totalSaved + amount
                val newProgress = if (challenge.targetAmount > 0) {
                    (newSaved.toFloat() / challenge.targetAmount).coerceIn(0f, 1f)
                } else 0f
                val newStreak = myData.streak + 1

                repository.updateParticipantProgress(
                    challengeId = challengeId,
                    userId = userId,
                    progress = newProgress,
                    totalSaved = newSaved,
                    streak = newStreak
                )

                // Check milestone bonuses
                checkMilestoneBonus(myData.progress, newProgress)

            } catch (_: Exception) { }
        }
    }

    /**
     * Checks if a milestone was crossed and awards bonus points.
     */
    private suspend fun checkMilestoneBonus(oldProgress: Float, newProgress: Float) {
        val milestones = listOf(
            0.25f to PointRewards.MILESTONE_25,
            0.50f to PointRewards.MILESTONE_50,
            0.75f to PointRewards.MILESTONE_75,
            1.00f to PointRewards.MILESTONE_100
        )

        milestones.forEach { (threshold, points) ->
            if (oldProgress < threshold && newProgress >= threshold) {
                repository.awardPoints(userId, userName, points)
            }
        }
    }

    // ════════════════════════════════════════════
    //  END CHALLENGE (DECLARE WINNER)
    // ════════════════════════════════════════════

    /**
     * Ends a challenge, declares winner, and awards points.
     * Only the creator can end a challenge.
     */
    fun endChallenge(challengeId: String) {
        viewModelScope.launch {
            try {
                val winner = repository.endChallenge(challengeId)
                // UI will auto-update via snapshot listeners
            } catch (_: Exception) { }
        }
    }
}
