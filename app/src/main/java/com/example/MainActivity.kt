package com.example

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.graphics.Color
import android.hardware.display.DisplayManager
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Bundle
import android.view.Display
import android.view.View
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.audio.SoundManager
import com.example.auth.configureAppCheck
import com.example.data.GameSettings
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.live.LiveStreamService
import com.example.ui.AppScreen
import com.example.ui.AuthScreen
import com.example.ui.EduViewModel
import com.example.ui.EmailAuthStep
import com.example.ui.EmailLinkVerifyScreen
import com.example.ui.FpsOverlayBadge
import com.example.ui.HomeScreen
import com.example.ui.Level120TransendenOverlay
import com.example.ui.LoadingScreen
import com.example.ui.MatchResultScreen
import com.example.ui.MultiplayerLobbyScreen
import com.example.ui.ProfileScreen
import com.example.ui.QuizGameScreen
import com.example.ui.RoomEffectOverlay
import com.example.ui.TournamentScreen
import com.example.ui.TransparentMarqueeTicker
import com.example.ui.theme.CardWhite
import com.example.ui.theme.EduLegendsTheme
import com.example.ui.theme.GameGoldBright
import com.example.ui.theme.GameOrange
import com.example.ui.theme.GameOrangeBright
import com.example.ui.theme.InkPrimary
import kotlinx.coroutines.delay

private fun screenDepth(screen: AppScreen): Int = when (screen) {
    is AppScreen.Home -> 0
    is AppScreen.Profile, is AppScreen.Tournament, is AppScreen.MultiplayerLobby -> 1
    is AppScreen.QuizGame -> 2
    is AppScreen.Result -> 3
}

class MainActivity : ComponentActivity() {
    private var pendingEmailLinkFromIntent: String? = null
    private var latestIntentLinkState by mutableStateOf<String?>(null)

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val link = intent.dataString?.trim()
        if (!link.isNullOrEmpty()) {
            pendingEmailLinkFromIntent = link
            latestIntentLinkState = link
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Force automatic LANDSCAPE orientation only (no portrait!)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE

        // Never enter sleep mode while the game is open in the foreground and force hardware acceleration
        window.addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED
        )

        // Smooth HDR10 / Wide Color Gamut window rendering when supported by display hardware
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            window.colorMode = when {
                resources.configuration.isScreenHdr -> ActivityInfo.COLOR_MODE_HDR
                resources.configuration.isScreenWideColorGamut -> ActivityInfo.COLOR_MODE_WIDE_COLOR_GAMUT
                else -> ActivityInfo.COLOR_MODE_DEFAULT
            }
        }

        val launchLink = intent?.dataString?.trim()
        if (!launchLink.isNullOrEmpty()) {
            pendingEmailLinkFromIntent = launchLink
            latestIntentLinkState = launchLink
        }

        configureAppCheck(this, intent)
        GameSettings.init(this)
        SoundManager.init(this)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        // Adaptive refresh rate matching device capability (60Hz / 90Hz / 120Hz / 144Hz+)
        applyHighestSupportedRefreshRate()

        setContent {
            EduLegendsTheme {
                val vm: EduViewModel = viewModel()
                val context = LocalContext.current

                var splashDone by rememberSaveable { mutableStateOf(false) }

                val currentUser by vm.currentUser.collectAsStateWithLifecycle()
                val authLoading by vm.authLoading.collectAsStateWithLifecycle()
                val authError by vm.authError.collectAsStateWithLifecycle()
                val authInfo by vm.authInfo.collectAsStateWithLifecycle()
                val pendingAuthEmail by vm.pendingAuthEmail.collectAsStateWithLifecycle()
                val emailAuthStep by vm.emailAuthStep.collectAsStateWithLifecycle()
                val emailProviderDisabled by vm.emailProviderDisabled.collectAsStateWithLifecycle()
                val emailLinkState by vm.emailLinkState.collectAsStateWithLifecycle()
                val isGuestSession by vm.isGuestSession.collectAsStateWithLifecycle()

                LaunchedEffect(latestIntentLinkState) {
                    val incoming = latestIntentLinkState ?: pendingEmailLinkFromIntent
                    if (!incoming.isNullOrBlank()) {
                        pendingEmailLinkFromIntent = null
                        latestIntentLinkState = null
                        vm.handleIncomingEmailLink(incoming)
                    }
                }

                val playerLevel by vm.playerLevel.collectAsStateWithLifecycle()
                val playerXp by vm.playerXp.collectAsStateWithLifecycle()
                val levelUpEvent by vm.levelUpEvent.collectAsStateWithLifecycle()
                val dailyMissions by vm.dailyMissions.collectAsStateWithLifecycle()
                val canClaimStreak by vm.canClaimStreak.collectAsStateWithLifecycle()
                val streakDay by vm.streakDay.collectAsStateWithLifecycle()
                val notifications by vm.notifications.collectAsStateWithLifecycle()
                val hasUnreadNotifications by vm.hasUnreadNotifications.collectAsStateWithLifecycle()

                val screen by vm.screen.collectAsStateWithLifecycle()
                val profileState by vm.profileState.collectAsStateWithLifecycle()
                val sfxVolume by vm.sfxVolume.collectAsStateWithLifecycle()
                val feedbackMessage by vm.feedbackMessage.collectAsStateWithLifecycle()
                val activeEffectEvent by vm.activeEffectEvent.collectAsStateWithLifecycle()
                val ownedBorders by vm.ownedBorders.collectAsStateWithLifecycle()
                val equippedBorderId by vm.equippedBorderId.collectAsStateWithLifecycle()
                val ownedNameColors by vm.ownedNameColors.collectAsStateWithLifecycle()
                val equippedNameColorId by vm.equippedNameColorId.collectAsStateWithLifecycle()
                val ownedNameBgs by vm.ownedNameBgs.collectAsStateWithLifecycle()
                val equippedNameBgId by vm.equippedNameBgId.collectAsStateWithLifecycle()
                val hasAdventureMedal6 by vm.hasAdventureMedal6.collectAsStateWithLifecycle()
                val activeMarqueeBroadcast by vm.activeMarqueeBroadcast.collectAsStateWithLifecycle()
                val activeLevel120Broadcast by vm.activeLevel120Broadcast.collectAsStateWithLifecycle()
                val liveStreamState by vm.liveStreamState.collectAsStateWithLifecycle()
                val liveSessions by vm.liveSessions.collectAsStateWithLifecycle()
                val isTransitionLoading by vm.isTransitionLoading.collectAsStateWithLifecycle()
                val transitionLabel by vm.transitionLabel.collectAsStateWithLifecycle()
                val transitionMinDurationMs by vm.transitionMinDurationMs.collectAsStateWithLifecycle()
                DisposableEffect(Unit) {
                    onDispose { SoundManager.stopBattleDrums() }
                }
                val mpReadyMatch by vm.mpReadyMatch.collectAsStateWithLifecycle()
                val mpRoomCreated by vm.mpRoomCreated.collectAsStateWithLifecycle()
                val mpRoomTeammate by vm.mpRoomTeammate.collectAsStateWithLifecycle()
                val tournamentRoomCreated by vm.tournamentRoomCreated.collectAsStateWithLifecycle()
                val tournamentLocalReady by vm.tournamentLocalReady.collectAsStateWithLifecycle()

                val projectionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.StartActivityForResult()
                ) { result ->
                    val data = result.data
                    if (result.resultCode == Activity.RESULT_OK && data != null) {
                        LiveStreamService.start(context, result.resultCode, data)
                    } else {
                        vm.onLiveCapturePermissionDenied()
                    }
                }

                val launchCapturePrompt = {
                    val mpm = context.getSystemService(MediaProjectionManager::class.java)
                    if (mpm != null) {
                        projectionLauncher.launch(mpm.createScreenCaptureIntent())
                    } else {
                        vm.onLiveCapturePermissionDenied()
                    }
                }

                val notificationPermissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission()
                ) {
                    // Proceed with screen capture regardless of notification permission result
                    launchCapturePrompt()
                }

                val requestStartLive: () -> Unit = {
                    if (
                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                    ) {
                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        launchCapturePrompt()
                    }
                }

                val friendshipsState by vm.friendshipsState.collectAsStateWithLifecycle()
                val friendSearchState by vm.friendSearchState.collectAsStateWithLifecycle()
                val friendSearchPerformed by vm.friendSearchPerformed.collectAsStateWithLifecycle()

                val tournamentRoom by vm.tournamentRoomState.collectAsStateWithLifecycle()
                val tournamentParticipants by vm.tournamentParticipantsState.collectAsStateWithLifecycle()

                val leaderboardSoloPage by vm.leaderboardSoloPage.collectAsStateWithLifecycle()
                val leaderboardMpPage by vm.leaderboardMpPage.collectAsStateWithLifecycle()

                val waitingRoomsState by vm.waitingRoomsState.collectAsStateWithLifecycle()
                val activeRoom by vm.activeRoom.collectAsStateWithLifecycle()
                val roomBusy by vm.roomBusy.collectAsStateWithLifecycle()
                val roomError by vm.roomError.collectAsStateWithLifecycle()

                val isSavingResult by vm.isSavingResult.collectAsStateWithLifecycle()
                val saveError by vm.saveError.collectAsStateWithLifecycle()

                val safeProfile = (profileState as? UiState.Success)?.data ?: UserProfile(displayName = "Petualang")

                LaunchedEffect(feedbackMessage) {
                    if (!feedbackMessage.isNullOrBlank()) {
                        delay(2600L)
                        vm.clearFeedback()
                    }
                }

                LaunchedEffect(levelUpEvent?.id) {
                    if (levelUpEvent != null) {
                        delay(3400L)
                        vm.dismissLevelUp()
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    when {
                        emailLinkState != null -> {
                            EmailLinkVerifyScreen(
                                state = emailLinkState!!,
                                defaultEmail = pendingAuthEmail,
                                onConfirmEmailAndVerify = { email, link ->
                                    vm.verifyIncomingEmailLink(email, link)
                                },
                                onBackToLogin = { vm.dismissEmailLinkScreen() }
                            )
                        }
                        !splashDone -> {
                            LoadingScreen(
                                isIntroSplash = true,
                                onLoadingFinished = { splashDone = true }
                            )
                        }
                        (currentUser == null && !isGuestSession) || (currentUser != null && emailAuthStep == EmailAuthStep.ENTER_NAME) -> {
                            AuthScreen(
                                step = emailAuthStep,
                                pendingEmail = pendingAuthEmail,
                                isLoading = authLoading,
                                infoMessage = authInfo,
                                errorMessage = authError,
                                emailProviderDisabled = emailProviderDisabled,
                                onSendVerification = { vm.sendEmailVerification(it) },
                                onRetryEmailVerification = { vm.sendEmailVerification(it, forceRetry = true) },
                                onVerifyEmail = { email, code -> vm.verifyEmailCodeOrLink(email, code) },
                                onBackToEmail = { vm.backToEmailStep() },
                                onSubmitPlayerName = { vm.submitPlayerName(it) },
                                onGoogleSignIn = { vm.signInWithGoogle(context) },
                                onGuestLogin = { vm.enterAsGuest() }
                            )
                        }
                        else -> {
                            AnimatedContent(
                                targetState = screen,
                                transitionSpec = {
                                    val forward = screenDepth(targetState) >= screenDepth(initialState)
                                    val duration = 240
                                    val easing = FastOutSlowInEasing
                                    if (forward) {
                                        (slideInHorizontally(tween(duration, easing = easing)) { it / 6 } + fadeIn(tween(duration))) togetherWith
                                            (slideOutHorizontally(tween(duration, easing = easing)) { -it / 7 } + fadeOut(tween(160)))
                                    } else {
                                        (slideInHorizontally(tween(duration, easing = easing)) { -it / 6 } + fadeIn(tween(duration))) togetherWith
                                            (slideOutHorizontally(tween(duration, easing = easing)) { it / 7 } + fadeOut(tween(160)))
                                    }
                                },
                                label = "app_screen_transition"
                            ) { activeScreen ->
                                when (activeScreen) {
                                    is AppScreen.Home -> HomeScreen(
                                        profileState = profileState,
                                        playerLevel = playerLevel,
                                        playerXp = playerXp,
                                        isGuest = currentUser == null,
                                        dailyMissions = dailyMissions,
                                        streakDay = streakDay,
                                        canClaimStreak = canClaimStreak,
                                        notifications = notifications,
                                        hasUnreadNotifications = hasUnreadNotifications,
                                        onMarkNotificationsRead = { vm.markNotificationsRead() },
                                        tournamentRoom = tournamentRoom,
                                        tournamentParticipants = tournamentParticipants,
                                        friendshipsState = friendshipsState,
                                        friendSearchState = friendSearchState,
                                        friendSearchPerformed = friendSearchPerformed,
                                        leaderboardSoloPage = leaderboardSoloPage,
                                        leaderboardMpPage = leaderboardMpPage,
                                        onOpenProfile = { vm.openProfileScreen() },
                                        onOpenTournament = { vm.openTournamentScreen() },
                                        onStartAdventure = { vm.startAdventure() },
                                        onOpenMultiplayer = { vm.openMultiplayerLobby() },
                                        onClaimMission = { vm.claimMission(it) },
                                        onClaimDailyStreak = { vm.claimDailyStreak() },
                                        onRequestSignIn = { vm.requestOptionalSignIn() },
                                        onFriendsTabChanged = { vm.setFriendsTabActive(it) },
                                        onRankingTabChanged = { vm.setRankingTabActive(it) },
                                        onSearchFriendExact = { vm.searchFriendExact(it) },
                                        onSendFriendInvite = { vm.sendFriendInvite(it) },
                                        onAcceptFriendInvite = { vm.acceptFriendInvite(it) },
                                        onRemoveFriendship = { vm.removeFriend(it) },
                                        onBuyItem = { vm.buyItem(it) },
                                        onBuyWinnerEffect = { price, dur, label -> vm.buyWinnerEffectOption(price, dur, label) },
                                        onBuyEntryEffectPermanent = { vm.buyEntryEffectPermanent() },
                                        ownedBorders = ownedBorders,
                                        equippedBorderId = equippedBorderId,
                                        ownedNameColors = ownedNameColors,
                                        equippedNameColorId = equippedNameColorId,
                                        ownedNameBgs = ownedNameBgs,
                                        equippedNameBgId = equippedNameBgId,
                                        hasAdventureMedal6 = hasAdventureMedal6,
                                        liveStreamState = liveStreamState,
                                        liveSessions = liveSessions,
                                        onBuyBorder = { vm.buyBorder(it) },
                                        onEquipBorder = { vm.equipBorder(it) },
                                        onBuyNameColor = { vm.buyNameColor(it) },
                                        onEquipNameColor = { vm.equipNameColor(it) },
                                        onBuyNameBg = { vm.buyNameBackground(it) },
                                        onEquipNameBg = { vm.equipNameBackground(it) },
                                        onStartLive = requestStartLive,
                                        onPauseLive = { vm.pauseLive() },
                                        onResumeLive = { vm.resumeLive() },
                                        onStopLive = { vm.stopLive() },
                                        sfxVolume = sfxVolume,
                                        onSfxVolumeChange = { vm.setSfxVolume(it) },
                                        onSignOut = { vm.signOut(context) },
                                        onSwitchAccount = { vm.signOut(context) },
                                        onPreviewEffect = { vm.previewEffect(it) },
                                        onLoadMoreSoloLeaderboard = { vm.loadMoreLeaderboardSolo() },
                                        onLoadMoreMpLeaderboard = { vm.loadMoreLeaderboardMp() }
                                    )

                                    is AppScreen.Profile -> ProfileScreen(
                                        profile = safeProfile,
                                        playerLevel = playerLevel,
                                        playerXp = playerXp,
                                        isGuest = currentUser == null,
                                        equippedBorderId = equippedBorderId,
                                        equippedNameColorId = equippedNameColorId,
                                        equippedNameBgId = equippedNameBgId,
                                        hasAdventureMedal6 = hasAdventureMedal6,
                                        onRedeemCode = { vm.redeemCode(it) },
                                        onRenamePlayer = { vm.renamePlayer(it) },
                                        onRequestSignIn = { vm.requestOptionalSignIn() },
                                        onSignOut = { vm.signOut(context) },
                                        onBack = { vm.returnHome() }
                                    )

                                    is AppScreen.Tournament -> TournamentScreen(
                                        profile = safeProfile,
                                        room = tournamentRoom,
                                        participants = tournamentParticipants,
                                        currentLevel = playerLevel,
                                        currentBorderId = equippedBorderId,
                                        isRoomCreated = tournamentRoomCreated,
                                        isLocalReady = tournamentLocalReady,
                                        onCreateRoom = { vm.createTournamentRoom() },
                                        onLeaveRoom = { vm.leaveTournamentRoom() },
                                        onPressStartReady = { vm.pressTournamentStartReady() },
                                        onRegister = { vm.registerCurrentTournament() },
                                        onEnterArena = { vm.enterTournamentArena() },
                                        onClaimReward = { rank -> vm.claimTournamentReward(rank) },
                                        onBack = { vm.returnHome() }
                                    )

                                    is AppScreen.MultiplayerLobby -> MultiplayerLobbyScreen(
                                        waitingRoomsState = waitingRoomsState,
                                        activeRoom = activeRoom,
                                        currentUid = currentUser?.uid.orEmpty(),
                                        currentDisplayName = safeProfile.displayName,
                                        currentPhotoUrl = safeProfile.photoUrl,
                                        currentLevel = playerLevel,
                                        currentBorderId = equippedBorderId,
                                        friendshipsState = friendshipsState,
                                        isRoomCreated = mpRoomCreated,
                                        invitedTeammate = mpRoomTeammate,
                                        roomBusy = roomBusy,
                                        roomError = roomError,
                                        pendingReadyMatch = mpReadyMatch,
                                        onCreateRoom = { vm.createMpRoom() },
                                        onLeaveRoom = { vm.leaveMpRoom() },
                                        onInviteFriend = { vm.inviteFriendToMpRoom(it) },
                                        onClearTeammate = { vm.clearMpTeammate() },
                                        onAcceptReadyMatch = { vm.acceptMpReadyMatch() },
                                        onCancelReadyMatch = { vm.cancelMpReadyMatch() },
                                        onFindOnlineMatch = { vm.findOnlineMatch() },
                                        onCancelWaitingRoom = { vm.cancelWaitingRoomOnly() },
                                        onBack = { vm.cancelActiveRoomAndGoHome() }
                                    )

                                    is AppScreen.QuizGame -> QuizGameScreen(
                                        config = activeScreen,
                                        profile = safeProfile,
                                        playerLevel = playerLevel,
                                        seenAdventureIds = vm.getSeenAdventureIds(),
                                        activeRoom = activeRoom,
                                        currentUid = currentUser?.uid.orEmpty(),
                                        isWinnerEffectPlaying = activeEffectEvent?.type == "winner",
                                        liveStreamState = liveStreamState,
                                        onPauseLive = { vm.pauseLive() },
                                        onResumeLive = { vm.resumeLive() },
                                        onStopLive = { vm.stopLive() },
                                        onSeenQuestions = { ids -> vm.recordSeenAdventureQuestions(ids) },
                                        onConsumeAidItem = { item -> vm.consumeAidItem(item) },
                                        onRequestAiHint = { q -> vm.requestAiFriendHint(q) },
                                        onTournamentCorrect = { wk, r, s, a, c, f -> vm.onTournamentCorrectAnswer(wk, r, s, a, c, f) },
                                        onTournamentSyncOnly = { wk, s, a, c, f -> vm.syncTournamentOnly(wk, s, a, c, f) },
                                        onSyncProgress = { roomId, isHost, score, answered, correct, count, winnerUid ->
                                            vm.syncMultiplayerProgress(roomId, isHost, score, answered, correct, count, winnerUid)
                                        },
                                        onFinish = { summary -> vm.finishQuiz(summary) },
                                        onExit = { vm.returnHome() }
                                    )

                                    is AppScreen.Result -> MatchResultScreen(
                                        summary = activeScreen.summary,
                                        isSaving = isSavingResult,
                                        saveError = saveError,
                                        playerName = safeProfile.displayName,
                                        playerPhotoUrl = safeProfile.photoUrl,
                                        playerLevel = playerLevel,
                                        equippedBorderId = equippedBorderId,
                                        equippedNameColorId = equippedNameColorId,
                                        onPlayAgain = {
                                            if (activeScreen.summary.mode == "multiplayer") vm.openMultiplayerLobby()
                                            else vm.startAdventure()
                                        },
                                        onBackHome = { vm.returnHome() }
                                    )
                                }
                            }
                        }
                    }

                    // Fullscreen Transition Loading Overlay (Guest / Account / Adventur / Turnamen / Multi Player)
                    if (isTransitionLoading) {
                        LoadingScreen(
                            statusText = transitionLabel,
                            isQuickTransition = true,
                            minDurationMs = transitionMinDurationMs,
                            onLoadingFinished = { vm.completeTransitionLoading() }
                        )
                    }

                    // Global Winner & Room-Entry Effect Broadcast Overlay
                    RoomEffectOverlay(event = activeEffectEvent, onDismiss = { vm.dismissEffectEvent() })

                    // Level-Up Celebration Banner (+10.000 Gold & +10 Diamond!)
                    AnimatedVisibility(
                        visible = levelUpEvent != null,
                        enter = fadeIn() + scaleIn(initialScale = 0.8f),
                        exit = fadeOut() + scaleOut(targetScale = 0.9f),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                            .padding(top = 14.dp)
                    ) {
                        val evt = levelUpEvent
                        if (evt != null) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = CardWhite,
                                border = BorderStroke(2.dp, GameGoldBright),
                                shadowElevation = 14.dp
                            ) {
                                Row(
                                    modifier = Modifier
                                        .background(Brush.horizontalGradient(listOf(GameOrange.copy(alpha = 0.25f), GameGoldBright.copy(alpha = 0.16f))))
                                        .padding(horizontal = 20.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Filled.EmojiEvents, null, tint = GameGoldBright, modifier = Modifier.size(22.dp))
                                    Column {
                                        Text(
                                            text = "NAIK KE LEVEL ${evt.newLevel} — ${evt.title.uppercase()}!",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = InkPrimary,
                                            fontWeight = FontWeight.Black
                                        )
                                        Text(
                                            text = "Bonus: +${evt.goldReward} Gold & +${evt.diamondReward} Diamond",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = GameGoldBright,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Global Feedback Toast Banner
                    AnimatedVisibility(
                        visible = !feedbackMessage.isNullOrBlank(),
                        enter = fadeIn(),
                        exit = fadeOut(),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                            .padding(bottom = 18.dp, start = 20.dp, end = 20.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = CardWhite,
                            border = BorderStroke(1.5.dp, GameOrangeBright),
                            shadowElevation = 8.dp
                        ) {
                            Text(
                                text = feedbackMessage.orEmpty(),
                                style = MaterialTheme.typography.labelLarge,
                                color = InkPrimary,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp)
                            )
                        }
                    }

                    // Global Transparent Running Marquee Ticker (NO background box — pure glowing text!)
                    TransparentMarqueeTicker(
                        broadcast = activeMarqueeBroadcast,
                        onFinished = { vm.dismissMarqueeBroadcast() },
                        modifier = Modifier.align(Alignment.TopCenter)
                    )

                    // Global Ultra-Luxury FULL-SCREEN Level 120 TRANSENDEN Broadcast (ALL players incl. self!)
                    Level120TransendenOverlay(
                        broadcast = activeLevel120Broadcast,
                        onDismiss = { vm.dismissLevel120Broadcast() }
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        applyHighestSupportedRefreshRate()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
    }

    override fun onPause() {
        super.onPause()
    }

    private fun applyHighestSupportedRefreshRate() {
        val displayManager = getSystemService(DisplayManager::class.java) ?: return
        val display = displayManager.getDisplay(Display.DEFAULT_DISPLAY) ?: return
        val currentMode = display.mode
        val supported = display.supportedModes.orEmpty()
        // Prefer highest refresh rate at native physical resolution so OEMs never ignore the request
        val bestMode = supported
            .filter {
                it.physicalWidth == currentMode.physicalWidth &&
                    it.physicalHeight == currentMode.physicalHeight
            }
            .maxByOrNull { it.refreshRate }
            ?: supported.maxByOrNull { it.refreshRate }
            ?: return

        val attrs = window.attributes
        if (attrs.preferredDisplayModeId != bestMode.modeId ||
            attrs.preferredRefreshRate != bestMode.refreshRate
        ) {
            attrs.preferredDisplayModeId = bestMode.modeId
            attrs.preferredRefreshRate = bestMode.refreshRate
            window.attributes = attrs
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM &&
            window.decorView.requestedFrameRate != View.REQUESTED_FRAME_RATE_CATEGORY_HIGH
        ) {
            window.decorView.requestedFrameRate = View.REQUESTED_FRAME_RATE_CATEGORY_HIGH
        }
    }
}
