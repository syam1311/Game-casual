package com.example.ui

import android.app.Application
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundManager
import com.example.auth.EmailAuthHelper
import com.example.auth.EmailProviderDisabledException
import com.example.auth.onGoogleSignInClicked
import com.example.auth.signOutUser
import com.example.data.AiFriendHint
import com.example.data.AiHintService
import com.example.data.BorderCosmetic
import com.example.data.DailyMission
import com.example.data.EduRepository
import com.example.data.FriendshipRecord
import com.example.data.GameNotification
import com.example.data.GameRoom
import com.example.data.GlobalBroadcast
import com.example.data.LeaderboardEntry
import com.example.data.LevelSystem
import com.example.data.LiveSessionRecord
import com.example.data.LocalGameState
import com.example.data.MatchSummary
import com.example.data.NameBackgroundCosmetic
import com.example.data.NameColorCosmetic
import com.example.data.PlayerActivityState
import com.example.data.QuizBank
import com.example.data.QuizQuestion
import com.example.data.RoomEffectEvent
import com.example.data.ShopCatalog
import com.example.data.ShopItemType
import com.example.data.SubjectType
import com.example.data.TournamentParticipant
import com.example.data.TournamentPhase
import com.example.data.TournamentRoom
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.WibSchedule
import com.example.live.LiveBroadcastStatus
import com.example.live.LiveStreamController
import com.example.live.LiveStreamService
import com.example.live.LiveStreamState
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.DocumentSnapshot
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

sealed interface AppScreen {
    data object Home : AppScreen
    data object Profile : AppScreen
    data object Tournament : AppScreen
    data object MultiplayerLobby : AppScreen
    data class QuizGame(
        val isMultiplayer: Boolean,
        val isTournament: Boolean = false,
        val isHost: Boolean = true,
        val roomId: String? = null,
        val tournamentWeekKey: String = "",
        val opponentName: String = "",
        val activeSubjects: List<SubjectType> = SubjectType.all,
        val subjectPoolSource: String = "random",
        val questionCount: Int = QuizBank.ADVENTURE_TOTAL_QUESTIONS,
        val questionSeed: Long = System.nanoTime()
    ) : AppScreen
    data class Result(val summary: MatchSummary) : AppScreen
}

data class PaginatedUiState<T>(
    val items: List<T> = emptyList(),
    val isLoading: Boolean = true,
    val isLoadingMore: Boolean = false,
    val hasMore: Boolean = false,
    val error: String? = null
)

data class LevelUpCelebration(
    val id: Long,
    val newLevel: Int,
    val title: String,
    val goldReward: Long,
    val diamondReward: Long
)

@OptIn(ExperimentalCoroutinesApi::class)
class EduViewModel(application: Application) : AndroidViewModel(application) {

    private companion object {
        const val MAX_SEEN_IDS = 350
        const val MAX_NOTIFS = 18
    }

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val repository = EduRepository(application)
    private val localState = LocalGameState(application)
    private var cloudActivity = PlayerActivityState()
    private var activityObserverJob: Job? = null

    private val _currentUser = MutableStateFlow(auth.currentUser)
    val currentUser: StateFlow<FirebaseUser?> = _currentUser.asStateFlow()

    private val _guestProfile = MutableStateFlow(localState.loadGuestProfile())

    private val _isInitialReady = MutableStateFlow(false)
    val isInitialReady: StateFlow<Boolean> = _isInitialReady.asStateFlow()

    private val _authLoading = MutableStateFlow(false)
    val authLoading: StateFlow<Boolean> = _authLoading.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _authInfo = MutableStateFlow<String?>(null)
    val authInfo: StateFlow<String?> = _authInfo.asStateFlow()

    private val _pendingAuthEmail = MutableStateFlow(EmailAuthHelper.getPendingEmail(application))
    val pendingAuthEmail: StateFlow<String> = _pendingAuthEmail.asStateFlow()

    private val _emailAuthStep = MutableStateFlow(EmailAuthStep.ENTER_EMAIL)
    val emailAuthStep: StateFlow<EmailAuthStep> = _emailAuthStep.asStateFlow()

    private val _emailProviderDisabled = MutableStateFlow(false)
    val emailProviderDisabled: StateFlow<Boolean> = _emailProviderDisabled.asStateFlow()

    private val _emailLinkState = MutableStateFlow<EmailLinkUiState?>(null)
    val emailLinkState: StateFlow<EmailLinkUiState?> = _emailLinkState.asStateFlow()

    private val _isGuestSession = MutableStateFlow(false)
    val isGuestSession: StateFlow<Boolean> = _isGuestSession.asStateFlow()

    private val _showOptionalAuth = MutableStateFlow(false)
    val showOptionalAuth: StateFlow<Boolean> = _showOptionalAuth.asStateFlow()

    // Level 1–120 state (cloud-backed per account UID; starts fresh at Level 1 for every new account)
    private val _playerLevel = MutableStateFlow(1)
    val playerLevel: StateFlow<Int> = _playerLevel.asStateFlow()

    private val _playerXp = MutableStateFlow(0L)
    val playerXp: StateFlow<Long> = _playerXp.asStateFlow()

    private val _levelUpEvent = MutableStateFlow<LevelUpCelebration?>(null)
    val levelUpEvent: StateFlow<LevelUpCelebration?> = _levelUpEvent.asStateFlow()

    // Guests play strictly as standalone random-name local players (NO account linking allowed!)
    val needsMandatoryLink: StateFlow<Boolean> = MutableStateFlow(false).asStateFlow()

    // Daily Missions, Login Streak, & In-App Activity Notifications (cloud-backed per account UID)
    private val _dailyMissions = MutableStateFlow(localState.buildDailyMissions(0, 0, 0, emptySet()))
    val dailyMissions: StateFlow<List<DailyMission>> = _dailyMissions.asStateFlow()

    private val _canClaimStreak = MutableStateFlow(true)
    val canClaimStreak: StateFlow<Boolean> = _canClaimStreak.asStateFlow()

    private val _streakDay = MutableStateFlow(0)
    val streakDay: StateFlow<Int> = _streakDay.asStateFlow()

    private val _notifications = MutableStateFlow<List<GameNotification>>(emptyList())
    val notifications: StateFlow<List<GameNotification>> = _notifications.asStateFlow()

    private val _hasUnreadNotifications = MutableStateFlow(false)
    val hasUnreadNotifications: StateFlow<Boolean> = _hasUnreadNotifications.asStateFlow()

    private val _screen = MutableStateFlow<AppScreen>(AppScreen.Home)
    val screen: StateFlow<AppScreen> = _screen.asStateFlow()

    // Fullscreen transition loading overlay (Guest login, Auth link, Adventur, Turnamen, Multi Player)
    private val _isTransitionLoading = MutableStateFlow(false)
    val isTransitionLoading: StateFlow<Boolean> = _isTransitionLoading.asStateFlow()
    private val _transitionLabel = MutableStateFlow("Menyiapkan Arena...")
    val transitionLabel: StateFlow<String> = _transitionLabel.asStateFlow()
    private val _transitionMinDurationMs = MutableStateFlow<Long?>(null)
    val transitionMinDurationMs: StateFlow<Long?> = _transitionMinDurationMs.asStateFlow()
    private var transitionUsesBattleDrums = false
    private var transitionCallback: (() -> Unit)? = null

    fun triggerTransitionLoading(label: String, onFinished: () -> Unit) {
        _transitionLabel.value = label
        _transitionMinDurationMs.value = null
        transitionUsesBattleDrums = false
        transitionCallback = onFinished
        _isTransitionLoading.value = true
    }

    fun triggerMatchTransitionLoading(label: String, minDurationMs: Long = 3_200L, onFinished: () -> Unit) {
        _transitionLabel.value = label
        _transitionMinDurationMs.value = minDurationMs
        transitionUsesBattleDrums = true
        transitionCallback = onFinished
        SoundManager.startBattleDrums()
        _isTransitionLoading.value = true
    }

    fun completeTransitionLoading() {
        val cb = transitionCallback
        val stopDrums = transitionUsesBattleDrums
        transitionCallback = null
        transitionUsesBattleDrums = false
        _transitionMinDurationMs.value = null
        _isTransitionLoading.value = false
        if (stopDrums) {
            SoundManager.stopBattleDrums()
        }
        cb?.invoke()
    }

    // Multiplayer match-found ready-check ("Masuk" / "Batal" + 30s countdown)
    data class PendingMpReadyMatch(
        val room: GameRoom,
        val isHost: Boolean,
        val opponentName: String
    )
    private val _mpReadyMatch = MutableStateFlow<PendingMpReadyMatch?>(null)
    val mpReadyMatch: StateFlow<PendingMpReadyMatch?> = _mpReadyMatch.asStateFlow()

    // Multiplayer room & teammate invite state (accepted friends only)
    data class MpTeammateInvite(
        val uid: String,
        val name: String,
        val playerId: String,
        val photoUrl: String
    )
    private val _mpRoomCreated = MutableStateFlow(false)
    val mpRoomCreated: StateFlow<Boolean> = _mpRoomCreated.asStateFlow()
    private val _mpRoomTeammate = MutableStateFlow<MpTeammateInvite?>(null)
    val mpRoomTeammate: StateFlow<MpTeammateInvite?> = _mpRoomTeammate.asStateFlow()

    // Tournament room & ready state (min 4 players, instant start when all ready)
    private val _tournamentRoomCreated = MutableStateFlow(false)
    val tournamentRoomCreated: StateFlow<Boolean> = _tournamentRoomCreated.asStateFlow()
    private val _tournamentLocalReady = MutableStateFlow(false)
    val tournamentLocalReady: StateFlow<Boolean> = _tournamentLocalReady.asStateFlow()

    private val _isSavingResult = MutableStateFlow(false)
    val isSavingResult: StateFlow<Boolean> = _isSavingResult.asStateFlow()

    private val _saveError = MutableStateFlow<String?>(null)
    val saveError: StateFlow<String?> = _saveError.asStateFlow()

    val sfxVolume: StateFlow<Float> = SoundManager.sfxVolume

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val _activeEffectEvent = MutableStateFlow<RoomEffectEvent?>(null)
    val activeEffectEvent: StateFlow<RoomEffectEvent?> = _activeEffectEvent.asStateFlow()

    // Exclusive Cosmetics (Borders, Name Colors, Name Backgrounds & Medals — cloud-backed per UID)
    private val _ownedBorders = MutableStateFlow<Set<String>>(emptySet())
    val ownedBorders: StateFlow<Set<String>> = _ownedBorders.asStateFlow()
    private val _equippedBorderId = MutableStateFlow<String?>(null)
    val equippedBorderId: StateFlow<String?> = _equippedBorderId.asStateFlow()

    private val _ownedNameColors = MutableStateFlow<Set<String>>(emptySet())
    val ownedNameColors: StateFlow<Set<String>> = _ownedNameColors.asStateFlow()
    private val _equippedNameColorId = MutableStateFlow<String?>(null)
    val equippedNameColorId: StateFlow<String?> = _equippedNameColorId.asStateFlow()

    private val _ownedNameBgs = MutableStateFlow<Set<String>>(emptySet())
    val ownedNameBgs: StateFlow<Set<String>> = _ownedNameBgs.asStateFlow()
    private val _equippedNameBgId = MutableStateFlow<String?>(null)
    val equippedNameBgId: StateFlow<String?> = _equippedNameBgId.asStateFlow()

    private val _hasAdventureMedal6 = MutableStateFlow(false)
    val hasAdventureMedal6: StateFlow<Boolean> = _hasAdventureMedal6.asStateFlow()

    // Global Real-Time Broadcasts (Transparent Marquee >=500D / Lv20-100 & Fullscreen Lv120)
    private val _activeMarqueeBroadcast = MutableStateFlow<GlobalBroadcast?>(null)
    val activeMarqueeBroadcast: StateFlow<GlobalBroadcast?> = _activeMarqueeBroadcast.asStateFlow()
    private val _activeLevel120Broadcast = MutableStateFlow<GlobalBroadcast?>(null)
    val activeLevel120Broadcast: StateFlow<GlobalBroadcast?> = _activeLevel120Broadcast.asStateFlow()

    // Functional LIVE Broadcasting State (1080p 60fps MediaProjection)
    val liveStreamState: StateFlow<LiveStreamState> = LiveStreamController.state
    private val _isSelfLive = MutableStateFlow(false)
    val isSelfLive: StateFlow<Boolean> = _isSelfLive.asStateFlow()
    private val _liveSessions = MutableStateFlow<List<LiveSessionRecord>>(emptyList())
    val liveSessions: StateFlow<List<LiveSessionRecord>> = _liveSessions.asStateFlow()

    private var broadcastJob: Job? = null
    private var liveSessionsJob: Job? = null
    private var liveRoomsJob: Job? = null
    private var latestRemoteLiveSessions: List<LiveSessionRecord> = emptyList()
    private var latestWaitingRoomsAsLive: List<LiveSessionRecord> = emptyList()
    private var lastObservedLiveStatus: LiveBroadcastStatus = LiveBroadcastStatus.STOPPED

    private val seenAdventureIds: LinkedHashSet<String> = LinkedHashSet()

    private val _isRankingTabActive = MutableStateFlow(false)
    private val _isFriendsTabActive = MutableStateFlow(false)
    private val _isLobbyOpen = MutableStateFlow(false)
    private val _tournamentWeekKey = MutableStateFlow(WibSchedule.currentInfo().weekKey)
    val tournamentWeekKey: StateFlow<String> = _tournamentWeekKey.asStateFlow()

    private val _friendSearchState = MutableStateFlow<UiState<LeaderboardEntry?>>(UiState.Success(null))
    val friendSearchState: StateFlow<UiState<LeaderboardEntry?>> = _friendSearchState.asStateFlow()
    private val _friendSearchPerformed = MutableStateFlow(false)
    val friendSearchPerformed: StateFlow<Boolean> = _friendSearchPerformed.asStateFlow()

    private val _activeRoomId = MutableStateFlow<String?>(null)
    private val _activeRoom = MutableStateFlow<GameRoom?>(null)
    val activeRoom: StateFlow<GameRoom?> = _activeRoom.asStateFlow()

    private val _roomError = MutableStateFlow<String?>(null)
    val roomError: StateFlow<String?> = _roomError.asStateFlow()

    private val _roomBusy = MutableStateFlow(false)
    val roomBusy: StateFlow<Boolean> = _roomBusy.asStateFlow()

    private var roomObserverJob: Job? = null
    private var tournamentEventJob: Job? = null

    private val _leaderboardSoloPage = MutableStateFlow(PaginatedUiState<LeaderboardEntry>(isLoading = false))
    val leaderboardSoloPage: StateFlow<PaginatedUiState<LeaderboardEntry>> = _leaderboardSoloPage.asStateFlow()
    private var lastSoloDoc: DocumentSnapshot? = null
    private var extraSoloItems: List<LeaderboardEntry> = emptyList()

    private val _leaderboardMpPage = MutableStateFlow(PaginatedUiState<LeaderboardEntry>(isLoading = false))
    val leaderboardMpPage: StateFlow<PaginatedUiState<LeaderboardEntry>> = _leaderboardMpPage.asStateFlow()
    private var lastMpDoc: DocumentSnapshot? = null
    private var extraMpItems: List<LeaderboardEntry> = emptyList()

    private var soloLbJob: Job? = null
    private var mpLbJob: Job? = null

    // Unified profile stream: Cloud Firestore when linked, Local Guest Profile for Levels 1–2!
    val profileState: StateFlow<UiState<UserProfile>> = _currentUser
        .flatMapLatest { user ->
            if (user == null) {
                combine(_guestProfile) { arr -> UiState.Success(arr[0]) }
            } else {
                repository.observeProfile(user.uid)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Success(_guestProfile.value))

    val friendshipsState: StateFlow<UiState<List<FriendshipRecord>>> = combine(
        _currentUser, _isFriendsTabActive
    ) { user, active -> if (user != null && active) user.uid else null }
        .flatMapLatest { uid ->
            if (uid == null) flowOf(UiState.Success(emptyList()))
            else repository.observeFriendships(uid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Success(emptyList()))

    val tournamentRoomState: StateFlow<TournamentRoom?> = combine(
        _currentUser, _tournamentWeekKey
    ) { user, wk -> if (user != null) wk else null }
        .flatMapLatest { wk ->
            if (wk == null) flowOf(null) else repository.observeTournamentRoom(wk)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val tournamentParticipantsState: StateFlow<List<TournamentParticipant>> = combine(
        _currentUser, _tournamentWeekKey
    ) { user, wk -> if (user != null) wk else null }
        .flatMapLatest { wk ->
            if (wk == null) flowOf(emptyList()) else repository.observeTournamentParticipants(wk)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val waitingRoomsState: StateFlow<UiState<List<GameRoom>>> = combine(
        _currentUser, _isLobbyOpen, _activeRoomId
    ) { user, open, roomId ->
        if (user != null && open && roomId == null) user.uid else null
    }.flatMapLatest { uid ->
        if (uid == null) flowOf(UiState.Success(emptyList()))
        else repository.observeWaitingRooms()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Success(emptyList()))

    private val authStateListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        val user = firebaseAuth.currentUser
        _currentUser.value = user
        if (user != null) {
            _showOptionalAuth.value = false
            if (cloudActivity.userId != user.uid) {
                resetActivityInMemory(user.uid)
            }
            startGlobalRealtimeListeners()
            startActivityObserver(user.uid)
            viewModelScope.launch {
                repository.ensureUserProfile(user)
                repository.loadOrInitActivityState(user.uid).onSuccess { loaded ->
                    if (_currentUser.value?.uid == user.uid) {
                        applyCloudActivity(loaded)
                    }
                }
                _isInitialReady.value = true
            }
        } else {
            activityObserverJob?.cancel()
            activityObserverJob = null
            resetActivityInMemory("")
            _isInitialReady.value = true
            stopGlobalRealtimeListeners()
            stopRankingListeners()
            detachActiveRoom()
            stopTournamentEvents()
        }
    }

    private fun startActivityObserver(uid: String) {
        activityObserverJob?.cancel()
        activityObserverJob = viewModelScope.launch {
            repository.observeActivityState(uid).collect { remote ->
                if (remote != null && _currentUser.value?.uid == uid) {
                    applyCloudActivity(remote)
                }
            }
        }
    }

    private fun resetActivityInMemory(uid: String) {
        cloudActivity = PlayerActivityState(userId = uid, level = 1L, xp = 0L)
        _playerLevel.value = 1
        _playerXp.value = 0L
        _ownedBorders.value = emptySet()
        _equippedBorderId.value = null
        _ownedNameColors.value = emptySet()
        _equippedNameColorId.value = null
        _ownedNameBgs.value = emptySet()
        _equippedNameBgId.value = null
        _hasAdventureMedal6.value = false
        _dailyMissions.value = localState.buildDailyMissions(0, 0, 0, emptySet())
        _streakDay.value = 0
        _canClaimStreak.value = true
        _notifications.value = emptyList()
        _hasUnreadNotifications.value = false
        synchronized(seenAdventureIds) { seenAdventureIds.clear() }
    }

    private fun applyCloudActivity(s: PlayerActivityState) {
        val today = localState.todayKey()
        val sameDay = s.missionDayKey == today
        val cor = if (sameDay) s.todayCorrect.toInt() else 0
        val mat = if (sameDay) s.todayMatches.toInt() else 0
        val stg = if (sameDay) s.todayAdvStage.toInt() else 0
        val claimed = if (sameDay) s.claimedMissions.toSet() else emptySet()

        cloudActivity = s
        _playerLevel.value = s.level.toInt().coerceIn(1, LevelSystem.MAX_LEVEL)
        _playerXp.value = s.xp.coerceAtLeast(0L)
        _ownedBorders.value = s.ownedBorders.toSet()
        _equippedBorderId.value = s.equippedBorderId.takeIf { it.isNotBlank() }
        _ownedNameColors.value = s.ownedNameColors.toSet()
        _equippedNameColorId.value = s.equippedNameColorId.takeIf { it.isNotBlank() }
        _ownedNameBgs.value = s.ownedNameBgs.toSet()
        _equippedNameBgId.value = s.equippedNameBgId.takeIf { it.isNotBlank() }
        _hasAdventureMedal6.value = s.hasAdventureMedal6
        _dailyMissions.value = localState.buildDailyMissions(cor, mat, stg, claimed)
        _streakDay.value = s.streakDay.toInt().coerceIn(0, 30)
        _canClaimStreak.value = s.streakLastKey != today
        _notifications.value = localState.decodeNotificationList(s.notifications)
        _hasUnreadNotifications.value = s.hasUnreadNotifications
        synchronized(seenAdventureIds) {
            seenAdventureIds.clear()
            seenAdventureIds.addAll(s.seenAdventureIds)
        }
    }

    private fun updateCloudActivity(transform: (PlayerActivityState) -> PlayerActivityState) {
        val uid = _currentUser.value?.uid
        val base = cloudActivity.copy(userId = uid.orEmpty())
        val updated = transform(base).copy(userId = uid.orEmpty())
        applyCloudActivity(updated)
        if (uid != null && !_isGuestSession.value) {
            viewModelScope.launch {
                repository.saveActivityState(uid, updated)
            }
        }
    }

    init {
        auth.addAuthStateListener(authStateListener)
        viewModelScope.launch {
            LiveStreamController.state.collect { s ->
                val isActiveOrPaused = s.status != LiveBroadcastStatus.STOPPED
                _isSelfLive.value = isActiveOrPaused

                if (s.status != lastObservedLiveStatus) {
                    lastObservedLiveStatus = s.status
                    rebuildCombinedLiveList()

                    val profile = currentProfileOrGuest()
                    if (_currentUser.value != null) {
                        val modeLabel = when (s.status) {
                            LiveBroadcastStatus.LIVE -> "LIVE ${s.qualityLabel}"
                            LiveBroadcastStatus.PAUSED -> "JEDA ${s.qualityLabel}"
                            LiveBroadcastStatus.STOPPED -> "LIVE"
                        }
                        repository.setLiveSession(
                            profile = profile,
                            level = _playerLevel.value,
                            modeLabel = modeLabel,
                            title = "Arena SYNTAK",
                            active = isActiveOrPaused
                        )
                    }
                }

                when {
                    !s.errorMessage.isNullOrBlank() -> {
                        _feedbackMessage.value = s.errorMessage
                        LiveStreamController.clearTransientMessages()
                    }
                    !s.lastSavedMessage.isNullOrBlank() -> {
                        _feedbackMessage.value = s.lastSavedMessage
                        LiveStreamController.clearTransientMessages()
                    }
                }
            }
        }
    }

    override fun onCleared() {
        auth.removeAuthStateListener(authStateListener)
        activityObserverJob?.cancel()
        stopGlobalRealtimeListeners()
        stopRankingListeners()
        roomObserverJob?.cancel()
        tournamentEventJob?.cancel()
        super.onCleared()
    }

    private fun currentProfileOrGuest(): UserProfile =
        (profileState.value as? UiState.Success)?.data ?: _guestProfile.value

    private fun pushNotification(title: String, detail: String) {
        val safeTitle = title.replace("::", " ").replace("||", " ")
        val safeDetail = detail.replace("::", " ").replace("||", " ")
        val entry = "n_${System.currentTimeMillis()}::$safeTitle::$safeDetail::${localState.nowClock()}"
        updateCloudActivity { s ->
            val next = (listOf(entry) + s.notifications).take(MAX_NOTIFS)
            s.copy(notifications = next, hasUnreadNotifications = true)
        }
    }

    fun markNotificationsRead() {
        if (!_hasUnreadNotifications.value) return
        updateCloudActivity { s -> s.copy(hasUnreadNotifications = false) }
    }

    private fun awardXpAndLevelRewards(gainedXp: Long, profileSnapshot: UserProfile) {
        if (gainedXp <= 0L) return
        val progress = LevelSystem.addXp(_playerLevel.value, _playerXp.value, gainedXp)
        updateCloudActivity { s ->
            s.copy(level = progress.level.toLong(), xp = progress.xpInLevel)
        }

        if (progress.levelsGained > 0) {
            val gold = progress.rewardGold
            val dia = progress.rewardDiamonds
            SoundManager.playWinner()
            _levelUpEvent.value = LevelUpCelebration(
                id = System.currentTimeMillis(),
                newLevel = progress.level,
                title = progress.title,
                goldReward = gold,
                diamondReward = dia
            )
            // Bonus claim rewards are intentionally NOT pushed to the notification bell!
            // Global Broadcasts for Level 20–100 (marquee) and Level 120 (luxury fullscreen!)
            if (progress.level >= 120) {
                emitOrShowBroadcast(
                    type = "level_120",
                    profile = profileSnapshot,
                    message = "${profileSnapshot.displayName.ifBlank { "Petualang" }} telah mencapai puncak Level 120 — TRANSENDEN!",
                    level = 120
                )
            } else if (progress.level in 20..100) {
                emitOrShowBroadcast(
                    type = "level_milestone",
                    profile = profileSnapshot,
                    message = "★ SELAMAT! ${profileSnapshot.displayName.ifBlank { "Petualang" }} baru saja mencapai Level ${progress.level} (${progress.title})!",
                    level = progress.level
                )
            }
            if (_currentUser.value == null) {
                val updated = profileSnapshot.copy(
                    gold = profileSnapshot.gold + gold,
                    diamonds = profileSnapshot.diamonds + dia
                )
                _guestProfile.value = updated
                localState.saveGuestProfile(updated)
            } else {
                viewModelScope.launch {
                    repository.grantRewardCurrencies(profileSnapshot, gold, dia)
                }
            }
        }
    }

    private fun startGlobalRealtimeListeners() {
        if (broadcastJob == null) {
            broadcastJob = viewModelScope.launch {
                repository.observeGlobalBroadcasts().collect { b ->
                    if (b == null) return@collect
                    if (b.type == "level_120") {
                        _activeLevel120Broadcast.value = b
                    } else {
                        _activeMarqueeBroadcast.value = b
                    }
                }
            }
        }
        if (liveSessionsJob == null) {
            liveSessionsJob = viewModelScope.launch {
                repository.observeLiveSessions().collect { list ->
                    latestRemoteLiveSessions = list
                    rebuildCombinedLiveList()
                }
            }
        }
        if (liveRoomsJob == null) {
            liveRoomsJob = viewModelScope.launch {
                repository.observeWaitingRooms().collect { state ->
                    if (state is UiState.Success) {
                        latestWaitingRoomsAsLive = state.data.map { room ->
                            LiveSessionRecord(
                                id = "room_${room.roomCode}",
                                userId = room.hostUid,
                                displayName = room.hostName.ifBlank { "Host Arena" },
                                photoUrl = "",
                                level = 1L,
                                modeLabel = "Duel 1v1",
                                title = "Room ${room.roomCode}",
                                active = true
                            )
                        }
                        rebuildCombinedLiveList()
                    }
                }
            }
        }
    }

    private fun stopGlobalRealtimeListeners() {
        broadcastJob?.cancel(); broadcastJob = null
        liveSessionsJob?.cancel(); liveSessionsJob = null
        liveRoomsJob?.cancel(); liveRoomsJob = null
        latestRemoteLiveSessions = emptyList()
        latestWaitingRoomsAsLive = emptyList()
        _isSelfLive.value = LiveStreamController.state.value.status != LiveBroadcastStatus.STOPPED
        rebuildCombinedLiveList()
    }

    private fun rebuildCombinedLiveList() {
        val merged = LinkedHashMap<String, LiveSessionRecord>()
        val liveState = LiveStreamController.state.value
        if (liveState.status != LiveBroadcastStatus.STOPPED) {
            val me = currentProfileOrGuest()
            val isPaused = liveState.status == LiveBroadcastStatus.PAUSED
            merged[me.userId.ifBlank { "guest_local" }] = LiveSessionRecord(
                id = "self_live",
                userId = me.userId.ifBlank { "guest_local" },
                displayName = me.displayName.ifBlank { "Kamu" },
                photoUrl = me.photoUrl,
                level = _playerLevel.value.toLong(),
                modeLabel = if (isPaused) "JEDA ${liveState.qualityLabel}" else "LIVE ${liveState.qualityLabel}",
                title = if (isPaused) "Siaran Dijeda" else "Sedang Live!",
                active = true
            )
        }
        latestRemoteLiveSessions.forEach { merged.putIfAbsent(it.userId, it) }
        latestWaitingRoomsAsLive.forEach { merged.putIfAbsent(it.userId, it) }
        _liveSessions.value = merged.values.toList()
    }

    private fun emitOrShowBroadcast(
        type: String,
        profile: UserProfile,
        message: String,
        itemName: String = "",
        diamondPrice: Long = 0L,
        level: Int = _playerLevel.value
    ) {
        val localObj = GlobalBroadcast(
            id = "local_${System.nanoTime()}",
            type = type,
            senderUid = profile.userId,
            senderName = profile.displayName.ifBlank { "Petualang" },
            senderPhotoUrl = profile.photoUrl,
            message = message,
            itemName = itemName,
            diamondPrice = diamondPrice,
            level = level.toLong()
        )
        if (type == "level_120") _activeLevel120Broadcast.value = localObj
        else _activeMarqueeBroadcast.value = localObj

        if (_currentUser.value != null) {
            viewModelScope.launch {
                repository.emitGlobalBroadcast(
                    type = type,
                    profile = profile,
                    message = message,
                    itemName = itemName,
                    diamondPrice = diamondPrice,
                    level = level
                )
            }
        }
    }

    fun dismissMarqueeBroadcast() {
        _activeMarqueeBroadcast.value = null
    }

    fun dismissLevel120Broadcast() {
        _activeLevel120Broadcast.value = null
    }

    fun pauseLive() {
        if (LiveStreamController.state.value.status == LiveBroadcastStatus.LIVE) {
            LiveStreamService.pause(getApplication())
        }
    }

    fun resumeLive() {
        if (LiveStreamController.state.value.status == LiveBroadcastStatus.PAUSED) {
            LiveStreamService.resume(getApplication())
        }
    }

    fun stopLive() {
        if (LiveStreamController.state.value.status != LiveBroadcastStatus.STOPPED) {
            LiveStreamService.stop(getApplication())
        }
    }

    fun onLiveCapturePermissionDenied() {
        _feedbackMessage.value = "Izin tangkap layar diperlukan untuk LIVE 1080p 60fps."
    }

    fun dismissLevelUp() {
        _levelUpEvent.value = null
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun dismissEffectEvent() {
        _activeEffectEvent.value = null
    }

    fun requestOptionalSignIn() {
        if (_currentUser.value == null) {
            _authError.value = null
            _showOptionalAuth.value = true
        }
    }

    fun dismissOptionalSignIn() {
        _showOptionalAuth.value = false
    }

    fun previewEffect(type: String) {
        val profile = currentProfileOrGuest()
        _activeEffectEvent.value = RoomEffectEvent(
            id = "preview_${System.nanoTime()}",
            type = type,
            senderUid = profile.userId,
            senderName = profile.displayName.ifBlank { "Kamu" },
            senderPhotoUrl = profile.photoUrl,
            roundNumber = if (type == "winner") 10L else 0L
        )
    }

    fun getSeenAdventureIds(): Set<String> = synchronized(seenAdventureIds) { HashSet(seenAdventureIds) }

    fun recordSeenAdventureQuestions(ids: Collection<String>) {
        if (ids.isEmpty()) return
        val snapshot: List<String>
        synchronized(seenAdventureIds) {
            ids.forEach { id ->
                seenAdventureIds.remove(id)
                seenAdventureIds.add(id)
            }
            while (seenAdventureIds.size > MAX_SEEN_IDS) {
                val it = seenAdventureIds.iterator()
                if (it.hasNext()) {
                    it.next()
                    it.remove()
                }
            }
            snapshot = ArrayList(seenAdventureIds)
        }
        updateCloudActivity { s -> s.copy(seenAdventureIds = snapshot) }
    }

    // -------------------------------------------------------------------------
    // Daily Missions & 30-Day Streak (cloud-backed per account UID)
    // -------------------------------------------------------------------------
    fun claimMission(missionId: String) {
        val mission = _dailyMissions.value.firstOrNull { it.id == missionId } ?: return
        if (mission.claimed || mission.progress < mission.target) return
        val today = localState.todayKey()
        updateCloudActivity { s ->
            val sameDay = s.missionDayKey == today
            val curClaimed = if (sameDay) s.claimedMissions else emptyList()
            s.copy(
                missionDayKey = today,
                todayCorrect = if (sameDay) s.todayCorrect else 0L,
                todayMatches = if (sameDay) s.todayMatches else 0L,
                todayAdvStage = if (sameDay) s.todayAdvStage else 0L,
                claimedMissions = (curClaimed + missionId).distinct()
            )
        }
        val profile = currentProfileOrGuest()

        val hasCurrencyReward = mission.rewardGold > 0L || mission.rewardDiamonds > 0L
        if (_currentUser.value == null) {
            val updated = if (hasCurrencyReward) {
                profile.copy(
                    gold = profile.gold + mission.rewardGold,
                    diamonds = profile.diamonds + mission.rewardDiamonds
                )
            } else {
                profile
            }
            _guestProfile.value = updated
            if (hasCurrencyReward) {
                localState.saveGuestProfile(updated)
            }
            awardXpAndLevelRewards(mission.rewardXp, updated)
        } else {
            if (hasCurrencyReward) {
                viewModelScope.launch {
                    repository.grantRewardCurrencies(profile, mission.rewardGold, mission.rewardDiamonds)
                }
            }
            awardXpAndLevelRewards(mission.rewardXp, profile)
        }
        SoundManager.playCorrect()
        // Bonus claim is shown via toast only, NOT added to the notification bell!
        val rewardParts = buildList {
            if (mission.rewardGold > 0L) add("+${mission.rewardGold}G")
            if (mission.rewardDiamonds > 0L) add("+${mission.rewardDiamonds}D")
            if (mission.rewardXp > 0L) add("+${mission.rewardXp} XP")
        }.joinToString(" ")
        _feedbackMessage.value = "Hadiah misi diklaim: $rewardParts!"
    }

    fun claimDailyStreak() {
        val today = localState.todayKey()
        if (cloudActivity.streakLastKey == today) {
            _feedbackMessage.value = "Bonus harian sudah diklaim. Reset pukul 07:00 WIB."
            return
        }
        val current = cloudActivity.streakDay.toInt().coerceIn(0, 30)
        val day = if (current >= 30) 1 else current + 1
        val (gold, dia) = localState.streakRewardForDay(day)
        updateCloudActivity { s ->
            s.copy(streakDay = day.toLong(), streakLastKey = today)
        }
        val profile = currentProfileOrGuest()
        if (_currentUser.value == null) {
            val updated = profile.copy(gold = profile.gold + gold, diamonds = profile.diamonds + dia)
            _guestProfile.value = updated
            localState.saveGuestProfile(updated)
            awardXpAndLevelRewards(50L, updated)
        } else {
            viewModelScope.launch { repository.grantRewardCurrencies(profile, gold, dia) }
            awardXpAndLevelRewards(50L, profile)
        }
        SoundManager.playWinner()
        val rewardLabel = when {
            dia > 0L -> "+$dia Diamond"
            else -> "+$gold Gold"
        }
        val cycleSuffix = if (day == 30) " (Siklus reset kembali besok 07:00 WIB!)" else ""
        _feedbackMessage.value = "Bonus Login Hari ke-$day: $rewardLabel!$cycleSuffix"
    }

    // -------------------------------------------------------------------------
    // Redeem Code
    // -------------------------------------------------------------------------
    fun redeemCode(rawCode: String) {
        val clean = rawCode.trim().uppercase(Locale.ROOT)
        if (clean.isEmpty()) {
            _feedbackMessage.value = "Masukkan kode redeem terlebih dahulu."
            return
        }
        val user = _currentUser.value
        if (user == null || _isGuestSession.value) {
            _feedbackMessage.value = "Kode redeem hanya untuk akun tertaut (Email / Google)."
            return
        }
        val reward = localState.lookupRedeemCode(clean)
        if (reward == null) {
            _feedbackMessage.value = "Kode \"$clean\" tidak ditemukan atau tidak valid."
            return
        }
        if (clean in cloudActivity.redeemedCodes) {
            _feedbackMessage.value = "Kode \"$clean\" sudah pernah kamu tukarkan."
            return
        }
        val profile = currentProfileOrGuest()
        viewModelScope.launch {
            repository.redeemCodeForLinkedAccount(
                profile = profile,
                code = clean,
                goldDelta = reward.gold,
                diamondDelta = reward.diamonds
            ).onSuccess { redeemedNow ->
                updateCloudActivity { s ->
                    s.copy(redeemedCodes = (s.redeemedCodes + clean).distinct())
                }
                if (!redeemedNow) {
                    _feedbackMessage.value = "Kode \"$clean\" sudah pernah digunakan pada akun ini."
                } else {
                    val parts = buildList {
                        if (reward.gold > 0L) add("+${reward.gold} Gold")
                        if (reward.diamonds > 0L) add("+${reward.diamonds} Diamond")
                    }.joinToString(" & ")
                    _feedbackMessage.value = "Kode $clean berhasil! $parts"
                }
            }.onFailure {
                _feedbackMessage.value = "Gagal menukar kode. Periksa koneksi lalu coba lagi."
            }
        }
    }

    // -------------------------------------------------------------------------
    // Rename Player (500 Diamond)
    // -------------------------------------------------------------------------
    fun renamePlayer(rawName: String) {
        val clean = rawName.trim()
        val user = _currentUser.value
        if (user == null || _isGuestSession.value) {
            _feedbackMessage.value = "Ganti nama hanya tersedia untuk akun tertaut (Email / Google)."
            return
        }
        if (clean.length !in 2..20) {
            _feedbackMessage.value = "Nama pemain harus 2–20 karakter."
            return
        }
        val profile = currentProfileOrGuest()
        if (clean.equals(profile.displayName.trim(), ignoreCase = false)) {
            _feedbackMessage.value = "Nama baru sama dengan nama saat ini."
            return
        }
        if (profile.diamonds < ShopCatalog.PRICE_RENAME_DIAMONDS) {
            _feedbackMessage.value = "Diamond tidak cukup! Ganti nama membutuhkan ${ShopCatalog.PRICE_RENAME_DIAMONDS} Diamond."
            return
        }
        viewModelScope.launch {
            repository.renamePlayer(profile, clean, ShopCatalog.PRICE_RENAME_DIAMONDS)
                .onSuccess {
                    _feedbackMessage.value = "Nama berhasil diganti menjadi \"$clean\" (-500 Diamond)."
                }
                .onFailure { e ->
                    _feedbackMessage.value = e.localizedMessage ?: "Gagal mengganti nama."
                }
        }
    }

    // -------------------------------------------------------------------------
    // Auth: Email Verification Flow + Standalone Random Guest Mode
    // -------------------------------------------------------------------------
    fun sendEmailVerification(email: String, forceRetry: Boolean = false) {
        if (_authLoading.value) return
        if (_emailProviderDisabled.value && !forceRetry) {
            _authError.value = "Login Email belum aktif di Firebase Console proyek gen-lang-client-0268030836. " +
                "Aktifkan Email/Password → Email link, atau gunakan tombol Masuk dengan Google."
            return
        }
        val clean = email.trim()
        _authLoading.value = true
        _authError.value = null
        _authInfo.value = null
        if (forceRetry) {
            _emailProviderDisabled.value = false
        }
        viewModelScope.launch {
            EmailAuthHelper.sendVerificationEmail(getApplication(), clean).onSuccess {
                _emailProviderDisabled.value = false
                _pendingAuthEmail.value = clean
                _emailAuthStep.value = EmailAuthStep.VERIFY_CODE
                _authInfo.value = "Tautan/kode verifikasi sudah dikirim ke $clean."
            }.onFailure { e ->
                if (e is EmailProviderDisabledException) {
                    _emailProviderDisabled.value = true
                }
                _authError.value = e.localizedMessage ?: "Gagal mengirim verifikasi ke email."
            }
            _authLoading.value = false
        }
    }

    fun verifyEmailCodeOrLink(email: String, rawCodeOrLink: String) {
        if (_authLoading.value) return
        _authLoading.value = true
        _authError.value = null
        _authInfo.value = null
        viewModelScope.launch {
            EmailAuthHelper.verifyEmailLink(getApplication(), email, rawCodeOrLink).onSuccess { user ->
                _currentUser.value = user
                _isGuestSession.value = false
                if (user.displayName.isNullOrBlank()) {
                    _emailAuthStep.value = EmailAuthStep.ENTER_NAME
                    _authInfo.value = "Email terverifikasi! Silakan masukkan nama pemain."
                } else {
                    repository.ensureUserProfile(user)
                    _emailAuthStep.value = EmailAuthStep.ENTER_EMAIL
                    triggerTransitionLoading("Memuat Beranda SYNTAK...") {
                        _screen.value = AppScreen.Home
                    }
                }
            }.onFailure { e ->
                _authError.value = e.localizedMessage ?: "Kode/tautan verifikasi tidak valid."
            }
            _authLoading.value = false
        }
    }

    fun handleIncomingEmailLink(rawLink: String?) {
        val link = rawLink?.trim().orEmpty()
        if (link.isEmpty() || !EmailAuthHelper.isSignInLink(link)) return

        val savedEmail = EmailAuthHelper.getPendingEmail(getApplication())
            .ifBlank { EmailAuthHelper.extractEmailHintFromLink(link) }

        if (EmailAuthHelper.isValidEmail(savedEmail)) {
            _pendingAuthEmail.value = savedEmail
            verifyIncomingEmailLink(savedEmail, link)
        } else {
            _emailLinkState.value = EmailLinkUiState.NeedsEmail(link = link)
        }
    }

    fun verifyIncomingEmailLink(email: String, rawLink: String) {
        val cleanEmail = email.trim()
        val link = rawLink.trim()
        if (!EmailAuthHelper.isValidEmail(cleanEmail)) {
            _emailLinkState.value = EmailLinkUiState.NeedsEmail(
                link = link,
                errorMessage = "Masukkan alamat email yang valid."
            )
            return
        }
        _emailLinkState.value = EmailLinkUiState.Verifying(cleanEmail)
        viewModelScope.launch {
            EmailAuthHelper.verifyEmailLink(getApplication(), cleanEmail, link).onSuccess { user ->
                _pendingAuthEmail.value = cleanEmail
                _currentUser.value = user
                _isGuestSession.value = false
                if (user.displayName.isNullOrBlank()) {
                    _emailLinkState.value = EmailLinkUiState.Success("Email terverifikasi! Lanjut isi nama pemain.")
                    kotlinx.coroutines.delay(850L)
                    _emailLinkState.value = null
                    _emailAuthStep.value = EmailAuthStep.ENTER_NAME
                    _authInfo.value = "Email terverifikasi! Silakan masukkan nama pemain."
                } else {
                    repository.ensureUserProfile(user)
                    _emailLinkState.value = EmailLinkUiState.Success("Email terverifikasi!")
                    kotlinx.coroutines.delay(500L)
                    _emailLinkState.value = null
                    _emailAuthStep.value = EmailAuthStep.ENTER_EMAIL
                    triggerTransitionLoading("Memuat Beranda SYNTAK...") {
                        _screen.value = AppScreen.Home
                    }
                }
            }.onFailure { e ->
                _emailLinkState.value = EmailLinkUiState.Error(
                    e.localizedMessage ?: "Tautan verifikasi tidak valid atau sudah kedaluwarsa."
                )
            }
        }
    }

    fun dismissEmailLinkScreen() {
        _emailLinkState.value = null
        _authError.value = null
    }

    fun submitPlayerName(rawName: String) {
        val user = auth.currentUser ?: run {
            _authError.value = "Sesi verifikasi tidak ditemukan. Silakan verifikasi ulang."
            _emailAuthStep.value = EmailAuthStep.ENTER_EMAIL
            return
        }
        val cleanName = rawName.trim()
        if (cleanName.length < 2) {
            _authError.value = "Nama minimal 2 karakter."
            return
        }
        _authLoading.value = true
        _authError.value = null
        viewModelScope.launch {
            EmailAuthHelper.updateDisplayName(user, cleanName).onSuccess {
                repository.ensureUserProfile(user)
                _authInfo.value = null
                _authLoading.value = false
                triggerTransitionLoading("Memuat Beranda SYNTAK...") {
                    _currentUser.value = auth.currentUser
                    _isGuestSession.value = false
                    _emailAuthStep.value = EmailAuthStep.ENTER_EMAIL
                    _screen.value = AppScreen.Home
                }
            }.onFailure { e ->
                _authError.value = e.localizedMessage ?: "Gagal menyimpan nama pemain."
            }
            _authLoading.value = false
        }
    }

    fun backToEmailStep() {
        _authError.value = null
        _authInfo.value = null
        _emailAuthStep.value = EmailAuthStep.ENTER_EMAIL
    }

    fun enterAsGuest() {
        val freshGuest = localState.loadGuestProfile(regenerateName = true)
        _guestProfile.value = freshGuest
        resetActivityInMemory("")
        _authError.value = null
        _authInfo.value = null
        triggerTransitionLoading("Memasuki Mode Tamu...") {
            _isGuestSession.value = true
            _screen.value = AppScreen.Home
        }
    }

    fun signInWithGoogle(activityContext: Context) {
        if (_authLoading.value) return
        _authLoading.value = true
        _authError.value = null
        _authInfo.value = null
        val credentialManager = CredentialManager.create(activityContext)
        onGoogleSignInClicked(
            context = activityContext,
            credentialManager = credentialManager,
            scope = viewModelScope,
            onAuthSuccess = { photoUrl ->
                val user = auth.currentUser
                if (user != null) {
                    viewModelScope.launch {
                        repository.ensureUserProfile(user, photoUrl)
                        _authLoading.value = false
                        triggerTransitionLoading("Memuat Beranda SYNTAK...") {
                            _currentUser.value = auth.currentUser
                            _isGuestSession.value = false
                            _emailAuthStep.value = EmailAuthStep.ENTER_EMAIL
                            _screen.value = AppScreen.Home
                        }
                    }
                } else {
                    _authLoading.value = false
                    _authError.value = "Gagal membaca sesi akun Google. Coba lagi."
                }
            },
            onAuthError = { message ->
                _authLoading.value = false
                _authError.value = message
            },
            onAuthCancelled = {
                _authLoading.value = false
            }
        )
    }

    fun setSfxVolume(volume: Float) = SoundManager.setSfxVolume(volume)

    fun signOut(context: Context) {
        detachActiveRoom()
        stopRankingListeners()
        stopTournamentEvents()
        val wasGuest = _isGuestSession.value
        _isGuestSession.value = false
        _emailAuthStep.value = EmailAuthStep.ENTER_EMAIL
        _authError.value = null
        _authInfo.value = null
        if (wasGuest) {
            _guestProfile.value = localState.loadGuestProfile(regenerateName = true)
        } else {
            localState.regenerateGuestName()
        }
        val credentialManager = CredentialManager.create(context)
        signOutUser(
            credentialManager = credentialManager,
            scope = viewModelScope,
            onSignOutComplete = {
                _currentUser.value = null
                _screen.value = AppScreen.Home
            }
        )
    }

    // -------------------------------------------------------------------------
    // Shop & Aid Items (Supports both Guest Mode & Linked Cloud Accounts!)
    // -------------------------------------------------------------------------
    fun buyItem(item: ShopItemType) {
        val profile = currentProfileOrGuest()
        if (_currentUser.value == null) {
            val owned = when (item) {
                ShopItemType.FIFTY_FIFTY -> profile.itemFiftyFifty
                ShopItemType.AI_FRIEND -> profile.itemAiFriend
                ShopItemType.AUTO_ANSWER -> profile.itemAutoAnswer
            }
            if (owned >= item.maxOwned) {
                _feedbackMessage.value = "Batas maksimal ${item.maxOwned} item tercapai."
                return
            }
            if (profile.gold < item.priceGold) {
                _feedbackMessage.value = "Gold tidak cukup!"
                return
            }
            val updated = when (item) {
                ShopItemType.FIFTY_FIFTY -> profile.copy(gold = profile.gold - item.priceGold, itemFiftyFifty = owned + 1)
                ShopItemType.AI_FRIEND -> profile.copy(gold = profile.gold - item.priceGold, itemAiFriend = owned + 1)
                ShopItemType.AUTO_ANSWER -> profile.copy(gold = profile.gold - item.priceGold, itemAutoAnswer = owned + 1)
            }
            _guestProfile.value = updated
            localState.saveGuestProfile(updated)
            SoundManager.playCorrect()
            pushNotification("Pembelian Berhasil", "${item.title} ditambahkan ke tas.")
            _feedbackMessage.value = "Berhasil membeli ${item.title}!"
            return
        }
        viewModelScope.launch {
            repository.buyShopItem(item, profile).onSuccess {
                SoundManager.playCorrect()
                pushNotification("Pembelian Berhasil", "${item.title} ditambahkan ke tas.")
                _feedbackMessage.value = "Berhasil membeli ${item.title}!"
            }.onFailure { e ->
                _feedbackMessage.value = e.localizedMessage ?: "Pembelian gagal."
            }
        }
    }

    fun buyWinnerEffectOption(priceDiamond: Long, durationMs: Long?, label: String) {
        val profile = currentProfileOrGuest()
        if (_currentUser.value == null) {
            if (profile.diamonds < priceDiamond) {
                _feedbackMessage.value = "Diamond tidak cukup!"
                return
            }
            val updated = if (durationMs == null) {
                profile.copy(diamonds = profile.diamonds - priceDiamond, winnerEffectPermanent = true)
            } else {
                val base = maxOf(System.currentTimeMillis(), profile.winnerEffectExpiresAtMs)
                profile.copy(diamonds = profile.diamonds - priceDiamond, winnerEffectExpiresAtMs = base + durationMs)
            }
            _guestProfile.value = updated
            localState.saveGuestProfile(updated)
            _feedbackMessage.value = "Efek Winner ($label) aktif!"
            previewEffect("winner")
            return
        }
        viewModelScope.launch {
            repository.buyWinnerEffect(priceDiamond, durationMs, profile).onSuccess {
                _feedbackMessage.value = "Efek Winner ($label) aktif!"
                previewEffect("winner")
            }.onFailure { e ->
                _feedbackMessage.value = e.localizedMessage ?: "Pembelian gagal."
            }
        }
    }

    fun buyEntryEffectPermanent() {
        val profile = currentProfileOrGuest()
        if (_currentUser.value == null) {
            if (profile.diamonds < ShopCatalog.PRICE_ENTRY_PERM_DIAMOND) {
                _feedbackMessage.value = "Diamond tidak cukup!"
                return
            }
            val updated = profile.copy(
                diamonds = profile.diamonds - ShopCatalog.PRICE_ENTRY_PERM_DIAMOND,
                entryEffectPermanent = true
            )
            _guestProfile.value = updated
            localState.saveGuestProfile(updated)
            _feedbackMessage.value = "Efek Masuk Room Permanen aktif!"
            emitOrShowBroadcast(
                type = "purchase",
                profile = updated,
                message = "✦ ${updated.displayName.ifBlank { "Sultan" }} baru saja membeli DIMINATOR (${ShopCatalog.PRICE_ENTRY_PERM_DIAMOND} Diamond)!",
                itemName = "DIMINATOR Permanen",
                diamondPrice = ShopCatalog.PRICE_ENTRY_PERM_DIAMOND
            )
            previewEffect("entry")
            return
        }
        viewModelScope.launch {
            repository.buyEntryEffectPermanent(profile).onSuccess {
                _feedbackMessage.value = "Efek Masuk Room Permanen aktif!"
                emitOrShowBroadcast(
                    type = "purchase",
                    profile = profile,
                    message = "✦ ${profile.displayName.ifBlank { "Sultan" }} baru saja membeli DIMINATOR (${ShopCatalog.PRICE_ENTRY_PERM_DIAMOND} Diamond)!",
                    itemName = "DIMINATOR Permanen",
                    diamondPrice = ShopCatalog.PRICE_ENTRY_PERM_DIAMOND
                )
                previewEffect("entry")
            }.onFailure { e ->
                _feedbackMessage.value = e.localizedMessage ?: "Pembelian gagal."
            }
        }
    }

    fun buyBorder(border: BorderCosmetic) {
        if (border.id in _ownedBorders.value) {
            equipBorder(border.id)
            return
        }
        val profile = currentProfileOrGuest()
        if (border.priceDiamond > 0L && profile.diamonds < border.priceDiamond) {
            _feedbackMessage.value = "Diamond tidak cukup!"
            return
        }
        if (border.priceGold > 0L && profile.gold < border.priceGold) {
            _feedbackMessage.value = "Gold tidak cukup!"
            return
        }
        val goldDelta = -border.priceGold
        val diaDelta = -border.priceDiamond
        val finishPurchase: () -> Unit = {
            updateCloudActivity { s ->
                s.copy(
                    ownedBorders = (s.ownedBorders + border.id).distinct(),
                    equippedBorderId = border.id
                )
            }
            SoundManager.playWinner()
            pushNotification("Border Dibeli", "Border ${border.title} aktif digunakan!")
            _feedbackMessage.value = "Border ${border.title} dibeli & dipasang!"
            if (border.priceDiamond >= ShopCatalog.MARQUEE_MIN_DIAMOND) {
                emitOrShowBroadcast(
                    type = "purchase",
                    profile = profile,
                    message = "✦ ${profile.displayName.ifBlank { "Sultan" }} membeli Border ${border.title} (${border.priceDiamond} Diamond)!",
                    itemName = "Border ${border.title}",
                    diamondPrice = border.priceDiamond
                )
            }
        }
        if (_currentUser.value == null) {
            val updated = profile.copy(gold = profile.gold + goldDelta, diamonds = profile.diamonds + diaDelta)
            _guestProfile.value = updated
            localState.saveGuestProfile(updated)
            finishPurchase()
        } else {
            viewModelScope.launch {
                repository.grantRewardCurrencies(profile, goldDelta, diaDelta).onSuccess {
                    finishPurchase()
                }.onFailure { e ->
                    _feedbackMessage.value = e.localizedMessage ?: "Pembelian gagal."
                }
            }
        }
    }

    fun equipBorder(borderId: String?) {
        updateCloudActivity { s -> s.copy(equippedBorderId = borderId.orEmpty()) }
        SoundManager.playTap()
        _feedbackMessage.value = if (borderId == null) "Border dilepas." else "Border dipasang!"
    }

    fun buyNameColor(cosmetic: NameColorCosmetic) {
        if (cosmetic.id in _ownedNameColors.value) {
            equipNameColor(cosmetic.id)
            return
        }
        val profile = currentProfileOrGuest()
        if (cosmetic.priceDiamond > 0L && profile.diamonds < cosmetic.priceDiamond) {
            _feedbackMessage.value = "Diamond tidak cukup!"
            return
        }
        if (cosmetic.priceGold > 0L && profile.gold < cosmetic.priceGold) {
            _feedbackMessage.value = "Gold tidak cukup!"
            return
        }
        val goldDelta = -cosmetic.priceGold
        val diaDelta = -cosmetic.priceDiamond
        val finishPurchase: () -> Unit = {
            updateCloudActivity { s ->
                s.copy(
                    ownedNameColors = (s.ownedNameColors + cosmetic.id).distinct(),
                    equippedNameColorId = cosmetic.id
                )
            }
            SoundManager.playWinner()
            pushNotification("Warna Nama Dibeli", "Efek warna ${cosmetic.title} aktif digunakan!")
            _feedbackMessage.value = "Warna nama ${cosmetic.title} dibeli & dipasang!"
            if (cosmetic.priceDiamond >= ShopCatalog.MARQUEE_MIN_DIAMOND) {
                emitOrShowBroadcast(
                    type = "purchase",
                    profile = profile,
                    message = "✦ ${profile.displayName.ifBlank { "Sultan" }} membeli Warna Nama ${cosmetic.title} (${cosmetic.priceDiamond} Diamond)!",
                    itemName = "Warna Nama ${cosmetic.title}",
                    diamondPrice = cosmetic.priceDiamond
                )
            }
        }
        if (_currentUser.value == null) {
            val updated = profile.copy(gold = profile.gold + goldDelta, diamonds = profile.diamonds + diaDelta)
            _guestProfile.value = updated
            localState.saveGuestProfile(updated)
            finishPurchase()
        } else {
            viewModelScope.launch {
                repository.grantRewardCurrencies(profile, goldDelta, diaDelta).onSuccess {
                    finishPurchase()
                }.onFailure { e ->
                    _feedbackMessage.value = e.localizedMessage ?: "Pembelian gagal."
                }
            }
        }
    }

    fun equipNameColor(colorId: String?) {
        updateCloudActivity { s -> s.copy(equippedNameColorId = colorId.orEmpty()) }
        SoundManager.playTap()
        _feedbackMessage.value = if (colorId == null) "Warna nama dikembalikan default." else "Warna nama dipasang!"
    }

    fun buyNameBackground(cosmetic: NameBackgroundCosmetic) {
        if (cosmetic.id in _ownedNameBgs.value) {
            equipNameBackground(cosmetic.id)
            return
        }
        val profile = currentProfileOrGuest()
        if (cosmetic.priceDiamond > 0L && profile.diamonds < cosmetic.priceDiamond) {
            _feedbackMessage.value = "Diamond tidak cukup!"
            return
        }
        if (cosmetic.priceGold > 0L && profile.gold < cosmetic.priceGold) {
            _feedbackMessage.value = "Gold tidak cukup!"
            return
        }
        val goldDelta = -cosmetic.priceGold
        val diaDelta = -cosmetic.priceDiamond
        val finishPurchase: () -> Unit = {
            updateCloudActivity { s ->
                s.copy(
                    ownedNameBgs = (s.ownedNameBgs + cosmetic.id).distinct(),
                    equippedNameBgId = cosmetic.id
                )
            }
            SoundManager.playWinner()
            pushNotification("Latar Nama Dibeli", "Latar nama ${cosmetic.title} aktif digunakan!")
            _feedbackMessage.value = "Latar nama ${cosmetic.title} dibeli & dipasang!"
            if (cosmetic.priceDiamond >= ShopCatalog.MARQUEE_MIN_DIAMOND) {
                emitOrShowBroadcast(
                    type = "purchase",
                    profile = profile,
                    message = "✦ ${profile.displayName.ifBlank { "Sultan" }} membeli Latar Nama ${cosmetic.title} (${cosmetic.priceDiamond} Diamond)!",
                    itemName = "Latar Nama ${cosmetic.title}",
                    diamondPrice = cosmetic.priceDiamond
                )
            }
        }
        if (_currentUser.value == null) {
            val updated = profile.copy(gold = profile.gold + goldDelta, diamonds = profile.diamonds + diaDelta)
            _guestProfile.value = updated
            localState.saveGuestProfile(updated)
            finishPurchase()
        } else {
            viewModelScope.launch {
                repository.grantRewardCurrencies(profile, goldDelta, diaDelta).onSuccess {
                    finishPurchase()
                }.onFailure { e ->
                    _feedbackMessage.value = e.localizedMessage ?: "Pembelian gagal."
                }
            }
        }
    }

    fun equipNameBackground(bgId: String?) {
        updateCloudActivity { s -> s.copy(equippedNameBgId = bgId.orEmpty()) }
        SoundManager.playTap()
        _feedbackMessage.value = if (bgId == null) "Latar nama dilepas." else "Latar nama dipasang!"
    }

    suspend fun consumeAidItem(item: ShopItemType): Boolean {
        val profile = currentProfileOrGuest()
        val owned = when (item) {
            ShopItemType.FIFTY_FIFTY -> profile.itemFiftyFifty
            ShopItemType.AI_FRIEND -> profile.itemAiFriend
            ShopItemType.AUTO_ANSWER -> profile.itemAutoAnswer
        }
        if (owned <= 0L) return false
        if (_currentUser.value == null) {
            val updated = when (item) {
                ShopItemType.FIFTY_FIFTY -> profile.copy(itemFiftyFifty = (owned - 1).coerceAtLeast(0L))
                ShopItemType.AI_FRIEND -> profile.copy(itemAiFriend = (owned - 1).coerceAtLeast(0L))
                ShopItemType.AUTO_ANSWER -> profile.copy(itemAutoAnswer = (owned - 1).coerceAtLeast(0L))
            }
            _guestProfile.value = updated
            localState.saveGuestProfile(updated)
            return true
        }
        return repository.consumeAidItem(item, owned).isSuccess
    }

    suspend fun requestAiFriendHint(question: QuizQuestion): Result<AiFriendHint> {
        val profile = currentProfileOrGuest()
        val owned = profile.itemAiFriend
        if (owned <= 0L) return Result.failure(IllegalStateException("Item Bantuan AI habis! Beli di Shop."))
        if (!consumeAidItem(ShopItemType.AI_FRIEND)) {
            return Result.failure(IllegalStateException("Gagal memakai item AI."))
        }
        val aiResult = AiHintService.getFriendPercentages(question)
        if (aiResult.isFailure && _currentUser.value != null) {
            repository.refundAidItem(ShopItemType.AI_FRIEND, owned)
        }
        return aiResult
    }

    // -------------------------------------------------------------------------
    // Friends (Requires Google Account)
    // -------------------------------------------------------------------------
    fun setFriendsTabActive(active: Boolean) {
        _isFriendsTabActive.value = active
    }

    fun searchFriendExact(query: String) {
        if (_currentUser.value == null) {
            _feedbackMessage.value = "Tautkan akun Google untuk mencari teman."
            return
        }
        val q = query.trim()
        if (q.isEmpty()) {
            _friendSearchPerformed.value = false
            _friendSearchState.value = UiState.Success(null)
            return
        }
        _friendSearchPerformed.value = true
        _friendSearchState.value = UiState.Loading
        viewModelScope.launch {
            repository.searchPlayerExact(q).onSuccess { result ->
                _friendSearchState.value = UiState.Success(result)
            }.onFailure { e ->
                _friendSearchState.value = UiState.Error(e.localizedMessage ?: "Pencarian gagal")
            }
        }
    }

    fun sendFriendInvite(target: LeaderboardEntry) {
        val me = currentProfileOrGuest()
        if (_currentUser.value == null) { requestOptionalSignIn(); return }
        viewModelScope.launch {
            repository.sendFriendRequest(me, target).onSuccess {
                _feedbackMessage.value = "Undangan teman dikirim ke ${target.displayName}!"
            }.onFailure { e ->
                _feedbackMessage.value = e.localizedMessage ?: "Gagal mengirim undangan."
            }
        }
    }

    fun acceptFriendInvite(pairId: String) {
        if (_currentUser.value == null) return
        viewModelScope.launch {
            repository.acceptFriendRequest(pairId).onSuccess {
                _feedbackMessage.value = "Pertemanan diterima!"
            }.onFailure { e ->
                _feedbackMessage.value = e.localizedMessage ?: "Gagal menerima undangan."
            }
        }
    }

    fun removeFriend(pairId: String) {
        if (_currentUser.value == null) return
        viewModelScope.launch {
            repository.removeFriendship(pairId).onSuccess {
                _feedbackMessage.value = "Relasi pertemanan dihapus."
            }
        }
    }

    // -------------------------------------------------------------------------
    // Weekly Tournament
    // -------------------------------------------------------------------------
    fun openTournamentScreen() {
        val user = _currentUser.value
        if (user == null) {
            _feedbackMessage.value = "Mode Tamu tidak dapat mengikuti Turnamen. Keluar & login dengan Email!"
            return
        }
        val info = WibSchedule.currentInfo()
        _tournamentWeekKey.value = info.weekKey
        val alreadyRegistered = info.weekKey in cloudActivity.tournamentRegisteredWeeks ||
            tournamentParticipantsState.value.any { it.userId == user.uid }
        if (alreadyRegistered && info.phase != TournamentPhase.LIVE_WEDNESDAY) {
            _feedbackMessage.value = "Kamu sudah terdaftar! Halaman turnamen dibuka kembali saat Turnamen dimulai (Rabu 07:30–22:00 WIB)."
            return
        }
        stopRankingListeners()
        _screen.value = AppScreen.Tournament
    }

    fun registerCurrentTournament() {
        val user = _currentUser.value
        if (user == null) {
            _feedbackMessage.value = "Mode Tamu tidak dapat mendaftar Turnamen!"
            return
        }
        val profile = currentProfileOrGuest()
        val info = WibSchedule.currentInfo()
        if (info.phase != TournamentPhase.REGISTRATION_OPEN) {
            _feedbackMessage.value = "Registrasi turnamen hanya dibuka saat Praregistrasi (Minggu–Senin WIB)."
            return
        }
        viewModelScope.launch {
            repository.registerForTournament(info.weekKey, profile).onSuccess {
                updateCloudActivity { s ->
                    s.copy(tournamentRegisteredWeeks = (s.tournamentRegisteredWeeks + info.weekKey).distinct())
                }
                _feedbackMessage.value = "Registrasi berhasil! Tunggu Turnamen dimulai (Rabu 07:30–22:00 WIB)."
                // Automatically exit Tournament/registration page back to Home
                _tournamentRoomCreated.value = false
                _tournamentLocalReady.value = false
                _screen.value = AppScreen.Home
            }.onFailure { e ->
                _feedbackMessage.value = e.localizedMessage ?: "Gagal mendaftar turnamen."
            }
        }
    }

    fun createTournamentRoom() {
        if (_currentUser.value == null) {
            _feedbackMessage.value = "Mode Tamu tidak dapat membuat Room Turnamen."
            return
        }
        _tournamentRoomCreated.value = true
        _tournamentLocalReady.value = false
    }

    fun leaveTournamentRoom() {
        val uid = _currentUser.value?.uid
        val wk = _tournamentWeekKey.value
        if (uid != null && _tournamentLocalReady.value) {
            viewModelScope.launch { repository.setTournamentReady(wk, uid, false) }
        }
        _tournamentLocalReady.value = false
        _tournamentRoomCreated.value = false
    }

    fun pressTournamentStartReady() {
        if (_currentUser.value == null) {
            requestOptionalSignIn()
            return
        }
        val profile = currentProfileOrGuest()
        val info = WibSchedule.currentInfo()
        val participants = tournamentParticipantsState.value
        val room = tournamentRoomState.value
        if (participants.size < 4) {
            _feedbackMessage.value = "Minimal 4 pemain di ruang untuk memulai turnamen."
            return
        }
        val nextReady = !_tournamentLocalReady.value
        _tournamentLocalReady.value = nextReady
        viewModelScope.launch {
            repository.setTournamentReady(info.weekKey, profile.userId, nextReady)
        }
        if (nextReady) {
            // Check if all participants are now ready -> launch immediately without loading screen!
            val serverReadySet = room?.readyUids.orEmpty().toSet() +
                participants.filter { it.isReady }.map { it.userId }.toSet() +
                setOf(profile.userId)
            val allReady = participants.isNotEmpty() && participants.all { it.userId in serverReadySet }
            if (allReady && info.phase == TournamentPhase.LIVE_WEDNESDAY) {
                enterTournamentArenaInstant()
            } else if (info.phase != TournamentPhase.LIVE_WEDNESDAY) {
                _feedbackMessage.value = "Siap! Turnamen dimulai setiap hari Rabu (07:30–22:00 WIB)."
            } else {
                _feedbackMessage.value = "Status kamu: SIAP. Menunggu pemain lain menekan Mulai."
            }
        }
    }

    fun enterTournamentArena() {
        if (_currentUser.value == null) { requestOptionalSignIn(); return }
        val profile = currentProfileOrGuest()
        val info = WibSchedule.currentInfo()
        val participants = tournamentParticipantsState.value
        val isRegistered = participants.any { it.userId == profile.userId }
        if (info.phase != TournamentPhase.LIVE_WEDNESDAY) {
            _feedbackMessage.value = "Arena turnamen dibuka setiap Rabu pukul 07:30–22:00 WIB."
            return
        }
        if (!isRegistered) {
            _feedbackMessage.value = "Kamu belum registrasi pada hari Minggu–Senin."
            return
        }
        if (participants.size < 4) {
            _feedbackMessage.value = "Minimal 4 pemain untuk memulai turnamen."
            return
        }
        enterTournamentArenaInstant()
    }

    private fun enterTournamentArenaInstant() {
        val profile = currentProfileOrGuest()
        val info = WibSchedule.currentInfo()
        val room = tournamentRoomState.value
        _tournamentLocalReady.value = false
        startTournamentEvents(info.weekKey)
        if (profile.hasActiveEntryEffect()) {
            viewModelScope.launch { repository.emitTournamentEffect(info.weekKey, "entry", profile, 0) }
        }
        val targetQuiz = AppScreen.QuizGame(
            isMultiplayer = false,
            isTournament = true,
            isHost = false,
            tournamentWeekKey = info.weekKey,
            activeSubjects = SubjectType.all,
            subjectPoolSource = "tournament",
            questionCount = room?.questionCount?.toInt() ?: 12,
            questionSeed = room?.questionSeed ?: info.weekKey.hashCode().toLong().let { kotlin.math.abs(it) + 1L }
        )
        triggerMatchTransitionLoading("Memasuki Arena Turnamen...") {
            _screen.value = targetQuiz
        }
    }

    fun claimTournamentReward(rank: Int) {
        if (_currentUser.value == null) return
        val profile = currentProfileOrGuest()
        val wk = _tournamentWeekKey.value
        viewModelScope.launch {
            repository.claimTournamentReward(wk, profile, rank).onSuccess { (g, d) ->
                _feedbackMessage.value = "Reward diklaim: +$g Gold & +$d Diamond!"
            }.onFailure { e ->
                _feedbackMessage.value = e.localizedMessage ?: "Gagal klaim reward."
            }
        }
    }

    private fun startTournamentEvents(weekKey: String) {
        tournamentEventJob?.cancel()
        tournamentEventJob = viewModelScope.launch {
            repository.observeTournamentEvents(weekKey).collect { evt ->
                if (evt != null) _activeEffectEvent.value = evt
            }
        }
    }

    private fun stopTournamentEvents() {
        tournamentEventJob?.cancel()
        tournamentEventJob = null
    }

    fun onTournamentCorrectAnswer(weekKey: String, roundNumber: Int, score: Int, answered: Int, correct: Int, finished: Boolean) {
        val profile = currentProfileOrGuest()
        viewModelScope.launch {
            repository.syncTournamentProgress(weekKey, profile, score, answered, correct, finished)
            if (profile.hasActiveWinnerEffect()) {
                repository.emitTournamentEffect(weekKey, "winner", profile, roundNumber)
            }
        }
    }

    fun syncTournamentOnly(weekKey: String, score: Int, answered: Int, correct: Int, finished: Boolean) {
        val profile = currentProfileOrGuest()
        viewModelScope.launch {
            repository.syncTournamentProgress(weekKey, profile, score, answered, correct, finished)
        }
    }

    // -------------------------------------------------------------------------
    // Dual Leaderboards
    // -------------------------------------------------------------------------
    fun setRankingTabActive(active: Boolean) {
        if (_isRankingTabActive.value == active) return
        _isRankingTabActive.value = active
        if (active && _currentUser.value != null) {
            startRankingListeners()
        } else {
            stopRankingListeners()
        }
    }

    private fun startRankingListeners() {
        if (soloLbJob == null) {
            soloLbJob = viewModelScope.launch {
                repository.observeLeaderboardFirstPage("soloPoints").collect { state ->
                    when (state) {
                        is UiState.Loading -> _leaderboardSoloPage.update { it.copy(isLoading = it.items.isEmpty(), error = null) }
                        is UiState.Error -> _leaderboardSoloPage.update { it.copy(isLoading = false, error = state.message) }
                        is UiState.Success -> {
                            val firstIds = state.data.items.map { it.userId }.toSet()
                            val mergedExtras = extraSoloItems.filterNot { it.userId in firstIds }
                            if (extraSoloItems.isEmpty()) lastSoloDoc = state.data.lastSnapshot
                            _leaderboardSoloPage.value = PaginatedUiState(
                                items = state.data.items + mergedExtras,
                                isLoading = false,
                                isLoadingMore = false,
                                hasMore = if (extraSoloItems.isEmpty()) state.data.hasMore else _leaderboardSoloPage.value.hasMore,
                                error = null
                            )
                        }
                    }
                }
            }
        }
        if (mpLbJob == null) {
            mpLbJob = viewModelScope.launch {
                repository.observeLeaderboardFirstPage("multiplayerPoints").collect { state ->
                    when (state) {
                        is UiState.Loading -> _leaderboardMpPage.update { it.copy(isLoading = it.items.isEmpty(), error = null) }
                        is UiState.Error -> _leaderboardMpPage.update { it.copy(isLoading = false, error = state.message) }
                        is UiState.Success -> {
                            val firstIds = state.data.items.map { it.userId }.toSet()
                            val mergedExtras = extraMpItems.filterNot { it.userId in firstIds }
                            if (extraMpItems.isEmpty()) lastMpDoc = state.data.lastSnapshot
                            _leaderboardMpPage.value = PaginatedUiState(
                                items = state.data.items + mergedExtras,
                                isLoading = false,
                                isLoadingMore = false,
                                hasMore = if (extraMpItems.isEmpty()) state.data.hasMore else _leaderboardMpPage.value.hasMore,
                                error = null
                            )
                        }
                    }
                }
            }
        }
    }

    private fun stopRankingListeners() {
        soloLbJob?.cancel(); soloLbJob = null
        mpLbJob?.cancel(); mpLbJob = null
    }

    fun loadMoreLeaderboardSolo() {
        val cursor = lastSoloDoc ?: return
        if (_leaderboardSoloPage.value.isLoadingMore || !_leaderboardSoloPage.value.hasMore) return
        _leaderboardSoloPage.update { it.copy(isLoadingMore = true) }
        viewModelScope.launch {
            repository.loadMoreLeaderboard("soloPoints", cursor).onSuccess { page ->
                lastSoloDoc = page.lastSnapshot
                val existingIds = _leaderboardSoloPage.value.items.map { it.userId }.toSet()
                val fresh = page.items.filterNot { it.userId in existingIds }
                extraSoloItems = extraSoloItems + fresh
                _leaderboardSoloPage.update { it.copy(items = it.items + fresh, isLoadingMore = false, hasMore = page.hasMore) }
            }.onFailure { e ->
                _leaderboardSoloPage.update { it.copy(isLoadingMore = false, error = e.localizedMessage) }
            }
        }
    }

    fun loadMoreLeaderboardMp() {
        val cursor = lastMpDoc ?: return
        if (_leaderboardMpPage.value.isLoadingMore || !_leaderboardMpPage.value.hasMore) return
        _leaderboardMpPage.update { it.copy(isLoadingMore = true) }
        viewModelScope.launch {
            repository.loadMoreLeaderboard("multiplayerPoints", cursor).onSuccess { page ->
                lastMpDoc = page.lastSnapshot
                val existingIds = _leaderboardMpPage.value.items.map { it.userId }.toSet()
                val fresh = page.items.filterNot { it.userId in existingIds }
                extraMpItems = extraMpItems + fresh
                _leaderboardMpPage.update { it.copy(items = it.items + fresh, isLoadingMore = false, hasMore = page.hasMore) }
            }.onFailure { e ->
                _leaderboardMpPage.update { it.copy(isLoadingMore = false, error = e.localizedMessage) }
            }
        }
    }

    // -------------------------------------------------------------------------
    // Navigation & Multiplayer
    // -------------------------------------------------------------------------
    fun openProfileScreen() {
        stopRankingListeners()
        _screen.value = AppScreen.Profile
    }

    fun startAdventure() {
        _saveError.value = null
        _isLobbyOpen.value = false
        stopRankingListeners()
        val targetQuiz = AppScreen.QuizGame(
            isMultiplayer = false,
            isTournament = false,
            isHost = true,
            activeSubjects = SubjectType.all,
            subjectPoolSource = "adventure",
            questionCount = QuizBank.ADVENTURE_TOTAL_QUESTIONS,
            questionSeed = System.nanoTime()
        )
        triggerMatchTransitionLoading("Memuat Mode Adventur...") {
            _screen.value = targetQuiz
        }
    }

    fun openMultiplayerLobby() {
        if (_currentUser.value == null) {
            _feedbackMessage.value = "Mode Tamu tidak dapat mengikuti Multiplayer. Keluar & login dengan Email!"
            return
        }
        _roomError.value = null
        _mpReadyMatch.value = null
        // Enter the Room directly — no "Buat Room" pre-screen!
        _mpRoomCreated.value = true
        _mpRoomTeammate.value = null
        _isLobbyOpen.value = true
        stopRankingListeners()
        _screen.value = AppScreen.MultiplayerLobby
    }

    fun createMpRoom() {
        if (_currentUser.value == null) return
        _roomError.value = null
        _mpReadyMatch.value = null
        _mpRoomCreated.value = true
    }

    fun leaveMpRoom() {
        cancelActiveRoomAndGoHome()
    }

    fun inviteFriendToMpRoom(friend: MpTeammateInvite) {
        _mpRoomTeammate.value = friend
        _feedbackMessage.value = "${friend.name} diundang sebagai rekan satu room!"
    }

    fun clearMpTeammate() {
        _mpRoomTeammate.value = null
    }

    fun findOnlineMatch() {
        if (_roomBusy.value || _currentUser.value == null) return
        val profile = currentProfileOrGuest()
        _mpReadyMatch.value = null
        _roomBusy.value = true
        _roomError.value = null
        viewModelScope.launch {
            repository.findOrCreateOnlineMatch(profile).onSuccess { room ->
                val isHost = room.hostUid == profile.userId
                attachRoomObserver(room.roomCode, isHost = isHost)
                if (!isHost && room.status == "playing") {
                    _mpReadyMatch.value = PendingMpReadyMatch(
                        room = room,
                        isHost = false,
                        opponentName = room.hostName.ifBlank { "Lawan" }
                    )
                }
            }.onFailure { e ->
                _roomError.value = e.localizedMessage ?: "Gagal mencari lawan online. Coba lagi."
            }
            _roomBusy.value = false
        }
    }

    private fun attachRoomObserver(roomId: String, isHost: Boolean) {
        roomObserverJob?.cancel()
        _activeRoomId.value = roomId
        roomObserverJob = viewModelScope.launch {
            repository.observeRoom(roomId).collect { room ->
                _activeRoom.value = room
                if (room != null && isHost && room.status == "playing" && _screen.value is AppScreen.MultiplayerLobby && _mpReadyMatch.value == null) {
                    _mpReadyMatch.value = PendingMpReadyMatch(
                        room = room,
                        isHost = true,
                        opponentName = room.guestName.ifBlank { "Lawan" }
                    )
                }
            }
        }
    }

    fun acceptMpReadyMatch() {
        val pending = _mpReadyMatch.value ?: return
        val room = pending.room
        _mpReadyMatch.value = null
        _isLobbyOpen.value = false
        if (pending.isHost && room.guestHasEntryEffect) {
            _activeEffectEvent.value = RoomEffectEvent(
                id = "mp_entry_guest_${room.roomCode}",
                type = "entry",
                senderUid = room.guestUid,
                senderName = room.guestName.ifBlank { "Lawan" }
            )
        } else if (!pending.isHost && room.hostHasEntryEffect) {
            _activeEffectEvent.value = RoomEffectEvent(
                id = "mp_entry_host_${room.roomCode}",
                type = "entry",
                senderUid = room.hostUid,
                senderName = room.hostName.ifBlank { "Lawan" }
            )
        }
        val targetQuiz = AppScreen.QuizGame(
            isMultiplayer = true,
            isHost = pending.isHost,
            roomId = room.roomCode,
            opponentName = pending.opponentName,
            activeSubjects = if (pending.isHost) SubjectType.fromIds(room.activeSubjects).ifEmpty { SubjectType.all } else SubjectType.all,
            subjectPoolSource = if (pending.isHost) room.subjectPoolSource else "random",
            questionCount = room.questionCount.toInt(),
            questionSeed = room.questionSeed
        )
        triggerMatchTransitionLoading("Memasuki Arena Multi Player...") {
            _screen.value = targetQuiz
        }
    }

    fun cancelMpReadyMatch() {
        val roomId = _activeRoomId.value
        val wasHost = _mpReadyMatch.value?.isHost == true
        _mpReadyMatch.value = null
        if (roomId != null && wasHost) {
            viewModelScope.launch { repository.cancelRoom(roomId) }
        }
        detachActiveRoom()
        // Return player back to the created Room page instead of auto-researching
        _mpRoomCreated.value = true
        _feedbackMessage.value = "Pertandingan dibatalkan. Kembali ke Room."
    }

    fun cancelActiveRoomAndGoHome() {
        val roomId = _activeRoomId.value
        val currentRoom = _activeRoom.value
        if (roomId != null && currentRoom?.status == "waiting") {
            viewModelScope.launch { repository.cancelRoom(roomId) }
        }
        detachActiveRoom()
        _isLobbyOpen.value = false
        _screen.value = AppScreen.Home
    }

    fun cancelWaitingRoomOnly() {
        val roomId = _activeRoomId.value
        val currentRoom = _activeRoom.value
        if (roomId != null && currentRoom?.status == "waiting") {
            viewModelScope.launch { repository.cancelRoom(roomId) }
        }
        detachActiveRoom()
    }

    private fun detachActiveRoom() {
        roomObserverJob?.cancel(); roomObserverJob = null
        _activeRoomId.value = null; _activeRoom.value = null
    }

    fun syncMultiplayerProgress(
        roomId: String,
        isHost: Boolean,
        score: Int,
        answered: Int,
        correct: Int,
        questionCount: Int,
        winnerUid: String? = null
    ) {
        viewModelScope.launch {
            repository.syncQuizProgress(roomId, isHost, score, answered, correct, questionCount, winnerUid)
        }
    }

    fun finishQuiz(summary: MatchSummary) {
        // Track daily missions, Adventure medal, and XP in cloud activity!
        val today = localState.todayKey()
        val stageDelta = if (summary.mode == "solo") summary.reachedQuestion.toLong() else 0L
        val unlockedMedal = summary.mode == "solo" && (summary.quizCorrect >= 6 || summary.reachedQuestion >= 7)
        val shouldNotifyMedal = unlockedMedal && !_hasAdventureMedal6.value
        updateCloudActivity { s ->
            val sameDay = s.missionDayKey == today
            s.copy(
                missionDayKey = today,
                todayCorrect = (if (sameDay) s.todayCorrect else 0L) + summary.quizCorrect.coerceAtLeast(0).toLong(),
                todayMatches = (if (sameDay) s.todayMatches else 0L) + 1L,
                todayAdvStage = maxOf(if (sameDay) s.todayAdvStage else 0L, stageDelta),
                claimedMissions = if (sameDay) s.claimedMissions else emptyList(),
                hasAdventureMedal6 = s.hasAdventureMedal6 || unlockedMedal
            )
        }
        val gainedXp = summary.quizCorrect * LevelSystem.XP_PER_CORRECT + LevelSystem.XP_MATCH_COMPLETE

        val profile = currentProfileOrGuest()
        if (shouldNotifyMedal) {
            pushNotification(
                "Medali Eksklusif Terbuka!",
                "Kamu menyelesaikan 6 soal di mode Adventur dan meraih Medali Sayap Kristal."
            )
        }
        if (summary.mode == "tournament") {
            stopTournamentEvents()
            _screen.value = AppScreen.Tournament
        } else {
            _screen.value = AppScreen.Result(summary)
        }
        detachActiveRoom()

        if (_currentUser.value == null) {
            // Save Guest Progress locally (Adventur best-score rule preserved!)
            val attemptSolo = summary.netPoints.coerceAtLeast(0).toLong()
            val newSolo = if (summary.mode == "solo") maxOf(profile.soloPoints, attemptSolo) else profile.soloPoints
            val newBest = if (summary.mode == "solo") maxOf(profile.bestStage, summary.reachedQuestion.toLong()) else profile.bestStage
            val updated = profile.copy(
                soloPoints = newSolo,
                totalPoints = newSolo + profile.multiplayerPoints,
                soloWins = profile.soloWins + if (summary.mode == "solo" && summary.isVictory) 1L else 0L,
                soloLosses = profile.soloLosses + if (summary.mode == "solo" && !summary.isVictory) 1L else 0L,
                bestStage = newBest,
                totalQuizCorrect = profile.totalQuizCorrect + summary.quizCorrect.toLong(),
                totalQuizAnswered = profile.totalQuizAnswered + summary.quizTotal.toLong()
            )
            _guestProfile.value = updated
            localState.saveGuestProfile(updated)
            awardXpAndLevelRewards(gainedXp, updated)
            pushNotification(
                "Adventur Selesai (Stage ${summary.reachedQuestion})",
                "${summary.quizCorrect} benar • +$gainedXp XP"
            )
            return
        }

        // Linked Google Account: save to Firestore + grant Level XP/rewards
        _isSavingResult.value = true
        _saveError.value = null
        viewModelScope.launch {
            repository.recordMatchResult(summary, profile).onSuccess {
                awardXpAndLevelRewards(gainedXp, profile)
                pushNotification(
                    if (summary.mode == "multiplayer") "Hasil Duel Online" else "Hasil Adventur",
                    "${summary.quizCorrect} benar • ${summary.netPoints} Point • +$gainedXp XP"
                )
            }.onFailure { e ->
                _saveError.value = e.localizedMessage ?: "Gagal menyimpan hasil ke cloud."
            }
            _isSavingResult.value = false
        }
    }

    fun returnHome() {
        detachActiveRoom()
        stopTournamentEvents()
        _isLobbyOpen.value = false
        _screen.value = AppScreen.Home
        if (_isRankingTabActive.value && _currentUser.value != null) {
            startRankingListeners()
        }
    }
}
