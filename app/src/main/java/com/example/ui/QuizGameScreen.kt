package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundManager
import com.example.data.AiFriendHint
import com.example.data.Difficulty
import com.example.data.GameRoom
import com.example.data.GameSettings
import com.example.data.LevelSystem
import com.example.data.MatchSummary
import com.example.data.QuizBank
import com.example.data.QuizQuestion
import com.example.data.ShopItemType
import com.example.data.UserProfile
import com.example.live.LiveBroadcastStatus
import com.example.live.LiveStreamState
import com.example.ui.theme.CardStroke
import com.example.ui.theme.CardWhite
import com.example.ui.theme.GameBlue
import com.example.ui.theme.GameGold
import com.example.ui.theme.GameGoldBright
import com.example.ui.theme.GameGoldSoft
import com.example.ui.theme.GameGreen
import com.example.ui.theme.GameGreenSoft
import com.example.ui.theme.GameOrange
import com.example.ui.theme.GameOrangeBright
import com.example.ui.theme.GamePurple
import com.example.ui.theme.GameRed
import com.example.ui.theme.GameRedSoft
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.RailBg
import com.example.ui.theme.StatusOnline
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.ceil

private const val POINTS_PER_CORRECT = 10

/**
 * Redesigned Zero-Scroll Landscape Knowledge Colosseum Arena (Adventur, Multiplayer, Tournament).
 * - Full-bleed curved stadium spotlight backdrop with crimson-gold & emerald-slate scholar framing
 *   giving ~96% usable screen width.
 * - LARGE, commanding Question Stage occupying ~50% of the center arena height.
 * - BIG, tactile 2x2 horizontal answer tiles (A–B top row, C–D bottom row, ZERO radio circles).
 * - Slim Broadcast HUD top strip with live glowing countdown progress bar.
 * - Compact Bottom Console Dock with Google profile avatar, timer ring, rolling score & 3 aid items.
 */
@Composable
fun QuizGameScreen(
    config: AppScreen.QuizGame,
    profile: UserProfile,
    playerLevel: Int = 1,
    seenAdventureIds: Set<String>,
    activeRoom: GameRoom?,
    currentUid: String,
    isWinnerEffectPlaying: Boolean = false,
    liveStreamState: LiveStreamState = LiveStreamState(),
    onPauseLive: () -> Unit = {},
    onResumeLive: () -> Unit = {},
    onStopLive: () -> Unit = {},
    onSeenQuestions: (Collection<String>) -> Unit,
    onConsumeAidItem: suspend (ShopItemType) -> Boolean,
    onRequestAiHint: suspend (QuizQuestion) -> Result<AiFriendHint>,
    onTournamentCorrect: (String, Int, Int, Int, Int, Boolean) -> Unit,
    onTournamentSyncOnly: (String, Int, Int, Int, Boolean) -> Unit,
    onSyncProgress: (String, Boolean, Int, Int, Int, Int, String?) -> Unit,
    onFinish: (MatchSummary) -> Unit,
    onExit: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var showLiveMiniControls by remember { mutableStateOf(false) }
    val questions = remember(config.questionSeed, config.isMultiplayer, config.isTournament, config.activeSubjects, config.questionCount) {
        if (config.isMultiplayer || config.isTournament) {
            QuizBank.buildMultiplayerQuestions(
                activeSubjects = config.activeSubjects,
                count = config.questionCount,
                seed = config.questionSeed
            )
        } else {
            QuizBank.buildAdventure500(seenIds = seenAdventureIds, seed = config.questionSeed)
        }
    }

    val isPureSolo = !config.isMultiplayer && !config.isTournament

    var currentIndex by remember { mutableIntStateOf(0) }
    val questionNumber1Based = currentIndex + 1
    val questionDurationMs = if (isPureSolo) LevelSystem.adventurDurationMs(questionNumber1Based) else 15_000L

    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var timedOut by remember { mutableStateOf(false) }
    var pointsGained by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var answeredCount by remember { mutableIntStateOf(0) }
    var myStrikes by remember { mutableIntStateOf(0) }
    var remainingMs by remember(currentIndex) { mutableLongStateOf(questionDurationMs) }
    var matchFinished by remember { mutableStateOf(false) }

    var eliminatedOptions by remember(currentIndex) { mutableStateOf(emptySet<Int>()) }
    var aiHint by remember(currentIndex) { mutableStateOf<AiFriendHint?>(null) }
    var aiLoading by remember(currentIndex) { mutableStateOf(false) }
    var aiError by remember(currentIndex) { mutableStateOf<String?>(null) }
    var usedItemThisQuestion by remember(currentIndex) { mutableStateOf(false) }
    var showCorrectFlash by remember { mutableStateOf(false) }
    var milestoneMessage by remember { mutableStateOf<String?>(null) }
    var milestoneIsMaster by remember { mutableStateOf(false) }

    val matchStartMs = remember { System.currentTimeMillis() }
    val currentQuestion = questions.getOrNull(currentIndex)

    LaunchedEffect(currentQuestion?.id, isPureSolo) {
        if (isPureSolo && currentQuestion != null) onSeenQuestions(listOf(currentQuestion.id))
    }

    val animatedPoints by animateIntAsState(
        targetValue = pointsGained,
        animationSpec = tween(260, easing = FastOutSlowInEasing),
        label = "score_roll"
    )

    fun elapsedSeconds(): Int = ((System.currentTimeMillis() - matchStartMs) / 1000L).toInt().coerceAtLeast(1)

    fun finishEliminated(reason: String) {
        if (matchFinished) return
        matchFinished = true
        // Wrong answer / loss never deducts points!
        onFinish(
            MatchSummary(
                mode = "solo",
                isVictory = false,
                eliminatedReason = reason,
                reachedQuestion = questionNumber1Based,
                targetTotal = questions.size,
                quizCorrect = correctCount,
                quizTotal = answeredCount.coerceAtLeast(1),
                pointsGained = pointsGained,
                penaltyApplied = 0,
                netPoints = pointsGained,
                durationSeconds = elapsedSeconds(),
                activeSubjects = config.activeSubjects
            )
        )
    }

    fun finishCompleted() {
        if (matchFinished) return
        matchFinished = true
        when {
            config.isTournament -> {
                onTournamentSyncOnly(config.tournamentWeekKey, pointsGained, answeredCount, correctCount, true)
                onFinish(
                    MatchSummary(
                        mode = "tournament",
                        isVictory = true,
                        reachedQuestion = questions.size,
                        targetTotal = questions.size,
                        quizCorrect = correctCount,
                        quizTotal = answeredCount.coerceAtLeast(1),
                        pointsGained = pointsGained,
                        penaltyApplied = 0,
                        netPoints = pointsGained,
                        durationSeconds = elapsedSeconds(),
                        tournamentWeekKey = config.tournamentWeekKey
                    )
                )
            }
            config.isMultiplayer -> {
                val oppScore = if (config.isHost) activeRoom?.guestScore?.toInt() ?: 0 else activeRoom?.hostScore?.toInt() ?: 0
                val oppUid = if (config.isHost) activeRoom?.guestUid.orEmpty() else activeRoom?.hostUid.orEmpty()
                val isDraw = pointsGained == oppScore
                val isWin = pointsGained > oppScore
                val winnerUid = when {
                    isDraw -> "DRAW"
                    isWin -> currentUid
                    oppUid.isNotBlank() -> oppUid
                    else -> currentUid
                }
                config.roomId?.let { rid ->
                    onSyncProgress(rid, config.isHost, pointsGained, answeredCount, correctCount, questions.size, winnerUid)
                }
                onFinish(
                    MatchSummary(
                        mode = "multiplayer",
                        isVictory = isWin,
                        isDraw = isDraw,
                        reachedQuestion = questions.size,
                        targetTotal = questions.size,
                        quizCorrect = correctCount,
                        quizTotal = answeredCount.coerceAtLeast(1),
                        pointsGained = pointsGained,
                        penaltyApplied = 0,
                        netPoints = pointsGained,
                        durationSeconds = elapsedSeconds(),
                        opponentName = config.opponentName,
                        opponentScore = oppScore,
                        subjectPoolSource = config.subjectPoolSource,
                        activeSubjects = config.activeSubjects
                    )
                )
            }
            else -> {
                onFinish(
                    MatchSummary(
                        mode = "solo",
                        isVictory = true,
                        reachedQuestion = questions.size,
                        targetTotal = questions.size,
                        quizCorrect = correctCount,
                        quizTotal = answeredCount.coerceAtLeast(1),
                        pointsGained = pointsGained,
                        penaltyApplied = 0,
                        netPoints = pointsGained,
                        durationSeconds = elapsedSeconds(),
                        activeSubjects = config.activeSubjects
                    )
                )
            }
        }
    }

    fun finishMultiplayerStrikeOut() {
        if (matchFinished) return
        matchFinished = true
        val oppScore = if (config.isHost) activeRoom?.guestScore?.toInt() ?: 0 else activeRoom?.hostScore?.toInt() ?: 0
        val oppUid = if (config.isHost) activeRoom?.guestUid.orEmpty() else activeRoom?.hostUid.orEmpty()
        val winnerUid = oppUid.ifBlank { "DRAW" }
        config.roomId?.let { rid ->
            onSyncProgress(rid, config.isHost, pointsGained, answeredCount, correctCount, questions.size, winnerUid)
        }
        onFinish(
            MatchSummary(
                mode = "multiplayer",
                isVictory = false,
                eliminatedReason = "strikes",
                reachedQuestion = questionNumber1Based,
                targetTotal = questions.size,
                quizCorrect = correctCount,
                quizTotal = answeredCount.coerceAtLeast(1),
                pointsGained = pointsGained,
                penaltyApplied = 0,
                netPoints = pointsGained,
                durationSeconds = elapsedSeconds(),
                opponentName = config.opponentName,
                opponentScore = oppScore,
                subjectPoolSource = "random",
                activeSubjects = config.activeSubjects
            )
        )
    }

    LaunchedEffect(activeRoom?.status, activeRoom?.winnerUid) {
        if (config.isMultiplayer && !matchFinished && activeRoom != null && activeRoom.status == "finished") {
            val winnerUid = activeRoom.winnerUid
            if (winnerUid.isNotBlank()) {
                matchFinished = true
                val oppScore = if (config.isHost) activeRoom.guestScore.toInt() else activeRoom.hostScore.toInt()
                onFinish(
                    MatchSummary(
                        mode = "multiplayer",
                        isVictory = winnerUid == currentUid,
                        isDraw = winnerUid == "DRAW",
                        reachedQuestion = questionNumber1Based,
                        targetTotal = questions.size,
                        quizCorrect = correctCount,
                        quizTotal = answeredCount.coerceAtLeast(1),
                        pointsGained = pointsGained,
                        penaltyApplied = 0,
                        netPoints = pointsGained,
                        durationSeconds = elapsedSeconds(),
                        opponentName = config.opponentName,
                        opponentScore = oppScore,
                        subjectPoolSource = "random",
                        activeSubjects = config.activeSubjects
                    )
                )
            }
        }
    }

    fun submitAnswer(optionIdx: Int) {
        if (selectedOption != null || timedOut || matchFinished || currentQuestion == null || aiLoading) return
        selectedOption = optionIdx
        answeredCount++
        val isCorrect = optionIdx == currentQuestion.correctIndex
        if (isCorrect) {
            correctCount++
            pointsGained += POINTS_PER_CORRECT
            SoundManager.playCorrect()
        } else {
            SoundManager.playWrong()
            if (config.isMultiplayer) myStrikes = (myStrikes + 1).coerceAtMost(3)
        }
        val isLast = currentIndex + 1 >= questions.size
        when {
            config.isTournament -> {
                if (isCorrect) onTournamentCorrect(config.tournamentWeekKey, questionNumber1Based, pointsGained, answeredCount, correctCount, isLast)
                else onTournamentSyncOnly(config.tournamentWeekKey, pointsGained, answeredCount, correctCount, isLast)
            }
            config.isMultiplayer && config.roomId != null && myStrikes < 3 -> {
                onSyncProgress(config.roomId, config.isHost, pointsGained, answeredCount, correctCount, questions.size, null)
            }
        }
    }

    // Smooth adaptive countdown timer (15s for Adventur Q1-49 & MP/Tournament; 20s for Q50-99; 30s for Q100-500!)
    LaunchedEffect(currentIndex, selectedOption, timedOut, matchFinished, aiLoading, isWinnerEffectPlaying, milestoneMessage) {
        if (selectedOption != null || timedOut || matchFinished || aiLoading || isWinnerEffectPlaying || milestoneMessage != null || currentQuestion == null) return@LaunchedEffect
        val startingMs = remainingMs
        val startNanos = withFrameNanos { it }
        var lastTickSec = -1
        while (remainingMs > 0L) {
            val now = withFrameNanos { it }
            val elapsedMs = (now - startNanos) / 1_000_000L
            remainingMs = (startingMs - elapsedMs).coerceAtLeast(0L)
            val secNow = ceil(remainingMs / 1000.0).toInt()
            if (secNow in 1..3 && secNow != lastTickSec) {
                lastTickSec = secNow
                SoundManager.playTick()
            }
        }
        timedOut = true
        SoundManager.playWrong()
        answeredCount++
        if (config.isMultiplayer) myStrikes = (myStrikes + 1).coerceAtMost(3)
        if (config.isTournament) {
            onTournamentSyncOnly(config.tournamentWeekKey, pointsGained, answeredCount, correctCount, currentIndex + 1 >= questions.size)
        } else if (config.isMultiplayer && config.roomId != null && myStrikes < 3) {
            onSyncProgress(config.roomId, config.isHost, pointsGained, answeredCount, correctCount, questions.size, null)
        }
    }

    LaunchedEffect(selectedOption, timedOut, isWinnerEffectPlaying) {
        if ((selectedOption == null && !timedOut) || matchFinished || currentQuestion == null) return@LaunchedEffect
        if (isWinnerEffectPlaying) return@LaunchedEffect
        val wasCorrect = selectedOption == currentQuestion.correctIndex && !timedOut
        if (wasCorrect) {
            showCorrectFlash = true
            delay(500L)
            showCorrectFlash = false
        } else {
            delay(750L)
        }

        if (isPureSolo && !wasCorrect) {
            finishEliminated(if (timedOut) "timeout" else "wrong")
            return@LaunchedEffect
        }
        if (config.isMultiplayer && myStrikes >= 3) {
            finishMultiplayerStrikeOut()
            return@LaunchedEffect
        }
        if (currentIndex + 1 >= questions.size) {
            finishCompleted()
        } else {
            val nextQuestionNum = currentIndex + 2
            selectedOption = null
            timedOut = false
            currentIndex++
            when {
                nextQuestionNum == 100 -> {
                    milestoneIsMaster = true
                    milestoneMessage = "Selamat datang Master di level Hard!"
                    delay(2_000L)
                    milestoneMessage = null
                    milestoneIsMaster = false
                }
                nextQuestionNum in listOf(10, 20, 30, 40, 50, 60, 70, 80, 90) -> {
                    milestoneIsMaster = false
                    milestoneMessage = "Great! Kamu sudah berada di pertanyaan ke-$nextQuestionNum"
                    delay(1_000L)
                    milestoneMessage = null
                }
            }
        }
    }

    // Exit button and mid-match exit dialog intentionally removed across all match modes
    BackHandler(enabled = true) { /* Prevent exiting active match */ }

    val timeFraction = (remainingMs.toFloat() / questionDurationMs.toFloat()).coerceIn(0f, 1f)
    val secondsLeft = ceil(remainingMs / 1000.0).toInt().coerceIn(0, 30)
    val timerColor by animateColorAsState(
        targetValue = when {
            aiLoading -> GamePurple
            secondsLeft <= 3 -> GameRed
            questionDurationMs >= 20_000L -> GameGoldBright
            secondsLeft <= 6 -> GameOrangeBright
            else -> GameGreen
        },
        animationSpec = tween(220),
        label = "timer_ring_color"
    )
    val answered = selectedOption != null || timedOut

    val oppScore = if (config.isHost) activeRoom?.guestScore?.toInt() ?: 0 else activeRoom?.hostScore?.toInt() ?: 0
    val oppAns = if (config.isHost) activeRoom?.guestAnswered?.toInt() ?: 0 else activeRoom?.hostAnswered?.toInt() ?: 0
    val oppCorrect = if (config.isHost) activeRoom?.guestCorrect?.toInt() ?: 0 else activeRoom?.hostCorrect?.toInt() ?: 0
    val oppStrikes = (oppAns - oppCorrect).coerceIn(0, 3)

    val inf = rememberInfiniteTransition(label = "arena_pulse")
    val glowAlpha by inf.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.72f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "arena_glow"
    )

    GameBackdrop(showEmbers = true) {
        if (currentQuestion == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = GameOrangeBright)
            }
            return@GameBackdrop
        }

        val subjColor = currentQuestion.subject.accentColor

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val compactH = maxHeight < 440.dp
            val qFontSize = if (compactH) 15.5.sp else 19.sp
            val qLineHeight = if (compactH) 20.sp else 25.sp
            val optFontSize = if (compactH) 12.5.sp else 14.5.sp
            val letterTileSize = if (compactH) 30.dp else 36.dp
            val dockHeight = if (compactH) 42.dp else 48.dp
            val dockAvatar = if (compactH) 32.dp else 38.dp

            // Subtle Full-Bleed Colosseum Arena Lighting & Curved Scholar Framing
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                // Subtle upper spotlight only (desk-like mat & bottom border lines removed!)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(subjColor.copy(alpha = 0.16f * glowAlpha), Color.Transparent),
                        center = Offset(w * 0.5f, h * 0.14f),
                        radius = w * 0.52f
                    ),
                    radius = w * 0.52f,
                    center = Offset(w * 0.5f, h * 0.14f)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 10.dp, vertical = if (compactH) 2.dp else 4.dp),
                verticalArrangement = Arrangement.spacedBy(if (compactH) 4.dp else 6.dp)
            ) {
                // 1. SLIM BROADCAST TOP HUD
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Left: Clean HUD (Pertanyaan no.X label removed so the opening prompt itself is Q1!)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {

                            if (config.isMultiplayer) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = RailBg.copy(alpha = 0.92f),
                                    border = BorderStroke(1.dp, GameBlue.copy(alpha = 0.65f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        AvatarBadge(name = config.opponentName.ifBlank { "Lawan" }, photoUrl = null, size = 20.dp, ringColor = GameBlue, bgColor = GameBlue)
                                        Text("${config.opponentName.ifBlank { "Lawan" }} $oppScore Point", fontSize = 10.sp, color = InkPrimary, fontWeight = FontWeight.Bold, maxLines = 1)
                                        Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                                            repeat(3) { idx ->
                                                val alive = idx < (3 - oppStrikes)
                                                Icon(if (alive) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder, null, tint = if (alive) GameRed else InkMuted, modifier = Modifier.size(10.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Right: Subject Crest + My Hearts (MP) + LIVE Badge
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (liveStreamState.status != LiveBroadcastStatus.STOPPED) {
                                val isLiveNow = liveStreamState.status == LiveBroadcastStatus.LIVE
                                val badgeColor = if (isLiveNow) StatusOnline else GameRed
                                val livePulse = rememberInfiniteTransition(label = "match_live_pulse")
                                val liveDotAlpha by livePulse.animateFloat(
                                    initialValue = if (isLiveNow) 0.45f else 1f,
                                    targetValue = 1f,
                                    animationSpec = infiniteRepeatable(tween(700, easing = FastOutSlowInEasing), RepeatMode.Reverse),
                                    label = "match_live_dot_alpha"
                                )

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Surface(
                                        onClick = {
                                            SoundManager.playTap()
                                            showLiveMiniControls = !showLiveMiniControls
                                        },
                                        shape = RoundedCornerShape(50),
                                        color = badgeColor.copy(alpha = 0.2f),
                                        border = BorderStroke(1.2.dp, badgeColor),
                                        modifier = Modifier.testTag("match_live_badge")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.FiberManualRecord,
                                                contentDescription = if (isLiveNow) "LIVE aktif" else "LIVE dijeda",
                                                tint = badgeColor.copy(alpha = liveDotAlpha),
                                                modifier = Modifier.size(11.dp)
                                            )
                                            Text(
                                                text = "LIVE",
                                                fontSize = 10.sp,
                                                color = badgeColor,
                                                fontWeight = FontWeight.Black,
                                                maxLines = 1
                                            )
                                        }
                                    }

                                    if (showLiveMiniControls) {
                                        Surface(
                                            onClick = {
                                                SoundManager.playTap()
                                                if (isLiveNow) onPauseLive() else onResumeLive()
                                            },
                                            shape = CircleShape,
                                            color = if (isLiveNow) GameRedSoft else StatusOnline.copy(alpha = 0.2f),
                                            border = BorderStroke(1.dp, if (isLiveNow) GameRed else StatusOnline),
                                            modifier = Modifier.size(30.dp).testTag("match_live_pause_resume")
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = if (isLiveNow) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                                    contentDescription = if (isLiveNow) "Jeda LIVE" else "Lanjut LIVE",
                                                    tint = if (isLiveNow) GameRed else StatusOnline,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                            }
                                        }
                                        Surface(
                                            onClick = {
                                                SoundManager.playTap()
                                                showLiveMiniControls = false
                                                onStopLive()
                                            },
                                            shape = CircleShape,
                                            color = GameRed,
                                            modifier = Modifier.size(30.dp).testTag("match_live_stop")
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Filled.Stop,
                                                    contentDescription = "Stop LIVE",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(50),
                                color = subjColor.copy(alpha = 0.22f),
                                border = BorderStroke(1.dp, subjColor.copy(alpha = 0.75f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(currentQuestion.subject.icon(), null, tint = subjColor, modifier = Modifier.size(13.dp))
                                    Text(
                                        text = "${currentQuestion.subject.shortLabel} • ${currentQuestion.difficulty.label}",
                                        fontSize = 10.sp,
                                        color = InkPrimary,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1
                                    )
                                }
                            }

                            if (config.isMultiplayer) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = RailBg.copy(alpha = 0.92f),
                                    border = BorderStroke(1.dp, GameOrangeBright.copy(alpha = 0.55f))
                                ) {
                                    Row(modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                        repeat(3) { idx ->
                                            val alive = idx < (3 - myStrikes)
                                            Icon(if (alive) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder, null, tint = if (alive) GameRed else InkMuted, modifier = Modifier.size(12.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 2. LARGE QUESTION STAGE + BIG 2x2 HORIZONTAL ANSWER GRID (Occupies ENTIRE Center Arena!)
                AnimatedContent(
                    targetState = currentQuestion,
                    transitionSpec = {
                        (slideInHorizontally(tween(220, easing = FastOutSlowInEasing)) { it / 5 } + fadeIn(tween(180))) togetherWith
                            (slideOutHorizontally(tween(180, easing = FastOutSlowInEasing)) { -it / 6 } + fadeOut(tween(140)))
                    },
                    label = "colosseum_question_slide",
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) { q ->
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(if (compactH) 8.dp else 10.dp)
                    ) {
                        // A. CLEAN OPEN QUESTION STAGE (No desk-like border/line underneath, no total question spoiler!)
                        Box(
                            modifier = Modifier
                                .weight(0.95f)
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = if (compactH) 4.dp else 10.dp)
                        ) {
                            // Large Centered Question Copy
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(bottom = if (timedOut || aiLoading || !aiError.isNullOrBlank() || aiHint != null) 24.dp else 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = q.question,
                                    fontSize = qFontSize,
                                    lineHeight = qLineHeight,
                                    color = InkPrimary,
                                    fontWeight = FontWeight.ExtraBold,
                                    textAlign = TextAlign.Center,
                                    maxLines = 5,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                                // Inline Status / AI Hint Footer (never pushes layout!)
                                val statusText = when {
                                    timedOut -> "Waktu habis! Bersiap melanjutkan…"
                                    aiLoading -> "AI sedang menganalisis jawaban teman…"
                                    !aiError.isNullOrBlank() -> aiError!!
                                    aiHint != null -> {
                                        val lts = listOf("A", "B", "C", "D")
                                        "Bantuan AI: " + aiHint!!.percentages.mapIndexed { i, p -> "${lts.getOrElse(i) { "$i" }} $p%" }.joinToString("  •  ")
                                    }
                                    else -> null
                                }
                                if (statusText != null) {
                                    val statusColor = when {
                                        timedOut || !aiError.isNullOrBlank() -> GameRed
                                        aiLoading -> GamePurple
                                        else -> GameGoldBright
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = statusColor.copy(alpha = 0.18f),
                                        border = BorderStroke(0.8.dp, statusColor.copy(alpha = 0.55f)),
                                        modifier = Modifier.align(Alignment.BottomCenter)
                                    ) {
                                        Text(
                                            text = statusText,
                                            fontSize = 10.5.sp,
                                            color = statusColor,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                        }

                        // B. COMPACT, CENTERED 2x2 ANSWER GRID (narrower width, auto-expands vertically for long text!)
                        val letters = listOf("A", "B", "C", "D")
                        val letterColors = listOf(GameBlue, GameOrangeBright, GamePurple, GameGold)
                        val rows = listOf(listOf(0, 1), listOf(2, 3))

                        Box(
                            modifier = Modifier
                                .weight(1.25f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                modifier = Modifier
                                    .widthIn(max = 580.dp)
                                    .fillMaxWidth()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(if (compactH) 6.dp else 8.dp)
                            ) {
                                rows.forEach { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        pair.forEach { idx ->
                                            val optionText = q.options.getOrElse(idx) { "" }
                                            val eliminated = idx in eliminatedOptions && !answered
                                            val isCorrect = idx == q.correctIndex
                                            val isChosen = idx == selectedOption

                                            val tileBg by animateColorAsState(
                                                targetValue = when {
                                                    eliminated -> Color(0x44100808)
                                                    answered && isCorrect -> Color(0xFF0E3B2B)
                                                    answered && isChosen && !isCorrect -> Color(0xFF471214)
                                                    else -> Color(0xF0221111)
                                                },
                                                animationSpec = tween(180),
                                                label = "opt_bg_$idx"
                                            )
                                            val tileBorder by animateColorAsState(
                                                targetValue = when {
                                                    eliminated -> CardStroke.copy(alpha = 0.25f)
                                                    answered && isCorrect -> GameGreen
                                                    answered && isChosen && !isCorrect -> GameRed
                                                    else -> letterColors[idx].copy(alpha = 0.52f)
                                                },
                                                animationSpec = tween(180),
                                                label = "opt_border_$idx"
                                            )
                                            val keyBg = when {
                                                eliminated -> CardStroke.copy(alpha = 0.35f)
                                                answered && isCorrect -> GameGreen
                                                answered && isChosen && !isCorrect -> GameRed
                                                else -> letterColors[idx]
                                            }

                                            Surface(
                                                onClick = { submitAnswer(idx) },
                                                enabled = !answered && !eliminated,
                                                shape = RoundedCornerShape(16.dp),
                                                color = tileBg,
                                                border = BorderStroke(if (answered && (isCorrect || isChosen)) 2.2.dp else 1.2.dp, tileBorder),
                                                shadowElevation = if (eliminated) 0.dp else 6.dp,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = if (compactH) 50.dp else 62.dp)
                                                    .graphicsLayer { alpha = if (eliminated) 0.32f else 1f }
                                                    .testTag("quiz_option_$idx")
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .background(
                                                            Brush.horizontalGradient(
                                                                listOf(keyBg.copy(alpha = if (eliminated) 0.05f else 0.16f), Color.Transparent)
                                                            )
                                                        )
                                                        .padding(horizontal = 9.dp, vertical = 7.dp)
                                                ) {
                                                    // Bold Keystone Letter Tile anchored strictly at the LEFT EDGE
                                                    Box(
                                                        modifier = Modifier
                                                            .align(Alignment.CenterStart)
                                                            .size(if (compactH) 30.dp else 34.dp)
                                                            .clip(RoundedCornerShape(9.dp))
                                                            .background(
                                                                Brush.verticalGradient(listOf(keyBg, keyBg.copy(alpha = 0.78f)))
                                                            ),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        if (answered && isCorrect) {
                                                            Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(18.dp))
                                                        } else if (answered && isChosen && !isCorrect) {
                                                            Icon(Icons.Filled.Close, null, tint = Color.White, modifier = Modifier.size(18.dp))
                                                        } else {
                                                            Text(letters[idx], fontSize = if (compactH) 14.sp else 16.sp, color = Color.White, fontWeight = FontWeight.Black)
                                                        }
                                                    }
                                                    // Centered Answer Text with symmetric horizontal clearance from edge badge
                                                    Text(
                                                        text = optionText,
                                                        fontSize = if (compactH) 12.5.sp else 14.sp,
                                                        lineHeight = if (compactH) 16.sp else 18.sp,
                                                        color = InkPrimary,
                                                        fontWeight = FontWeight.Bold,
                                                        textAlign = TextAlign.Center,
                                                        modifier = Modifier
                                                            .align(Alignment.Center)
                                                            .fillMaxWidth()
                                                            .padding(horizontal = if (compactH) 38.dp else 44.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. SLIM, HIGH-TECH BOTTOM CONSOLE DOCK (Google Photo Avatar + Timer Ring + Score + 3 Aid Power-Ups)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = RailBg.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, CardStroke),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(dockHeight)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Left: Player Google Avatar w/ Moving Circular Timer Ring + Countdown Badge + Live Score
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(dockAvatar + 4.dp), contentAlignment = Alignment.Center) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    drawArc(
                                        color = CardStroke,
                                        startAngle = 0f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        style = Stroke(3.6.dp.toPx())
                                    )
                                    drawArc(
                                        color = timerColor,
                                        startAngle = -90f,
                                        sweepAngle = timeFraction * 360f,
                                        useCenter = false,
                                        style = Stroke(3.6.dp.toPx(), cap = StrokeCap.Round)
                                    )
                                }
                                AvatarBadge(
                                    name = profile.displayName,
                                    photoUrl = profile.photoUrl,
                                    size = dockAvatar - 5.dp,
                                    ringColor = Color.Transparent,
                                    bgColor = GameOrange
                                )
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = timerColor,
                                    border = BorderStroke(1.dp, RailBg),
                                    modifier = Modifier.align(Alignment.BottomEnd)
                                ) {
                                    Text(
                                        text = if (aiLoading) "AI" else "${secondsLeft}d",
                                        fontSize = 8.5.sp,
                                        color = Color(0xFF1A0909),
                                        fontWeight = FontWeight.Black,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 0.5.dp)
                                    )
                                }
                            }
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Filled.Star, null, tint = GameGoldBright, modifier = Modifier.size(14.dp))
                                    Text("$animatedPoints Point", style = MaterialTheme.typography.labelLarge, color = InkPrimary, fontWeight = FontWeight.Black)
                                }
                                Text("Lv.$playerLevel • $correctCount Benar", fontSize = 9.5.sp, color = InkSecondary, fontWeight = FontWeight.Bold)
                            }
                        }

                        // Right: 3 Aid Power-Up Chips
                        val aidHeight = if (compactH) 30.dp else 36.dp
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            ArenaAidChip("50:50", profile.itemFiftyFifty, Icons.Filled.Balance, GameBlue, !answered && !aiLoading && !usedItemThisQuestion && profile.itemFiftyFifty > 0, height = aidHeight) {
                                scope.launch {
                                    if (onConsumeAidItem(ShopItemType.FIFTY_FIFTY)) {
                                        usedItemThisQuestion = true
                                        eliminatedOptions = currentQuestion.options.indices.filter { it != currentQuestion.correctIndex }.shuffled().take(2).toSet()
                                        SoundManager.playTap()
                                    }
                                }
                            }
                            ArenaAidChip("Teman", profile.itemAiFriend, Icons.Filled.Groups, GamePurple, !answered && !aiLoading && !usedItemThisQuestion && profile.itemAiFriend > 0, height = aidHeight) {
                                scope.launch {
                                    aiLoading = true; aiError = null
                                    onRequestAiHint(currentQuestion).onSuccess {
                                        aiHint = it; usedItemThisQuestion = true; SoundManager.playTap()
                                    }.onFailure { e ->
                                        aiError = e.localizedMessage ?: "AI gagal."
                                    }
                                    aiLoading = false
                                }
                            }
                            ArenaAidChip("Pasti", profile.itemAutoAnswer, Icons.Filled.CheckCircle, GameOrangeBright, !answered && !aiLoading && !usedItemThisQuestion && profile.itemAutoAnswer > 0, height = aidHeight) {
                                scope.launch {
                                    if (onConsumeAidItem(ShopItemType.AUTO_ANSWER)) {
                                        usedItemThisQuestion = true
                                        submitAnswer(currentQuestion.correctIndex)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 0.5s Epic Arena-Themed "BENAR!" Victory Strike Banner
            if (showCorrectFlash) {
                CorrectAnswerArenaBanner()
            }

            // Milestone Overlay: Q10..Q90 (1s) & Q100 Master Hard Welcome (2s)
            milestoneMessage?.let { msg ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = if (milestoneIsMaster) 0.72f else 0.52f)),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = if (milestoneIsMaster) Color(0xFF280B0B) else CardWhite,
                        border = BorderStroke(2.dp, if (milestoneIsMaster) GameGoldBright else GameOrangeBright),
                        shadowElevation = 22.dp,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 32.dp, vertical = 22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (milestoneIsMaster) Icons.Filled.AutoAwesome else Icons.Filled.Star,
                                contentDescription = null,
                                tint = GameGoldBright,
                                modifier = Modifier.size(if (milestoneIsMaster) 42.dp else 32.dp)
                            )
                            Text(
                                text = msg,
                                style = if (milestoneIsMaster) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.titleLarge,
                                color = if (milestoneIsMaster) GameGoldBright else InkPrimary,
                                fontWeight = FontWeight.Black,
                                textAlign = TextAlign.Center
                            )
                            if (milestoneIsMaster) {
                                Text(
                                    text = "Pertanyaan Sangat Sulit • 30 Detik/Soal",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = InkSecondary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ArenaAidChip(
    label: String,
    count: Long,
    icon: ImageVector,
    accent: Color,
    enabled: Boolean,
    height: Dp = 40.dp,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(10.dp),
        color = if (enabled) accent.copy(alpha = 0.24f) else CardWhite.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, if (enabled) accent else CardStroke),
        modifier = Modifier.height(height)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(icon, contentDescription = label, tint = if (enabled) accent else InkMuted, modifier = Modifier.size(15.dp))
            Text("$label ($count)", fontSize = 11.sp, color = if (enabled) InkPrimary else InkMuted, fontWeight = FontWeight.ExtraBold)
        }
    }
}

/**
 * Epic arena-themed "BENAR!" strike banner matching SYNTAK's royal obsidian-gold battle style.
 * Features a sculpted winged diamond ribbon, beveled gold-platinum trim, radiating burst glow,
 * flanking mini diamonds, and metallic gold-to-emerald lettering.
 */
@Composable
private fun CorrectAnswerArenaBanner() {
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }

    val popScale by animateFloatAsState(
        targetValue = if (entered) 1f else 0.74f,
        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
        label = "correct_banner_scale"
    )
    val glowAlpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
        label = "correct_banner_alpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.34f * glowAlpha)),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .graphicsLayer {
                    scaleX = popScale
                    scaleY = popScale
                    alpha = glowAlpha
                }
                .width(340.dp)
                .height(108.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val cx = w / 2f
                val cy = h / 2f

                // Soft radial golden-emerald arena impact bloom behind the emblem
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFFDE68A).copy(alpha = 0.34f),
                            Color(0xFF10B981).copy(alpha = 0.22f),
                            Color.Transparent
                        ),
                        center = Offset(cx, cy),
                        radius = w * 0.48f
                    ),
                    radius = w * 0.48f,
                    center = Offset(cx, cy)
                )

                // Horizontal golden light blade slash extending past the banner wings
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0xFFFDE68A).copy(alpha = 0.75f),
                            Color.White,
                            Color(0xFFFDE68A).copy(alpha = 0.75f),
                            Color.Transparent
                        ),
                        startX = 0f,
                        endX = w
                    ),
                    start = Offset(0f, cy),
                    end = Offset(w, cy),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )

                // Sculpted winged diamond-chevron ribbon silhouette
                val bodyHalfW = w * 0.39f
                val wingTipX = w * 0.04f
                val bodyHalfH = h * 0.27f

                val ribbonPath = Path().apply {
                    moveTo(wingTipX, cy)
                    lineTo(cx - bodyHalfW + 18.dp.toPx(), cy - bodyHalfH)
                    lineTo(cx + bodyHalfW - 18.dp.toPx(), cy - bodyHalfH)
                    lineTo(w - wingTipX, cy)
                    lineTo(cx + bodyHalfW - 18.dp.toPx(), cy + bodyHalfH)
                    lineTo(cx - bodyHalfW + 18.dp.toPx(), cy + bodyHalfH)
                    close()
                }

                // Deep sculpted obsidian-emerald metallic fill
                drawPath(
                    path = ribbonPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF0A1F18),
                            Color(0xFF123B2B),
                            Color(0xFF061510)
                        ),
                        startY = cy - bodyHalfH,
                        endY = cy + bodyHalfH
                    )
                )

                // Outer beveled gold & platinum metallic border
                drawPath(
                    path = ribbonPath,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFFB45309),
                            Color(0xFFFDE68A),
                            Color.White,
                            Color(0xFFF59E0B),
                            Color(0xFFFDE68A),
                            Color(0xFF92400E)
                        ),
                        start = Offset(wingTipX, cy - bodyHalfH),
                        end = Offset(w - wingTipX, cy + bodyHalfH)
                    ),
                    style = Stroke(width = 2.6.dp.toPx(), join = StrokeJoin.Miter)
                )

                // Inner crisp filigree trim line
                val innerInset = 5.dp.toPx()
                val innerPath = Path().apply {
                    moveTo(wingTipX + 16.dp.toPx(), cy)
                    lineTo(cx - bodyHalfW + 21.dp.toPx(), cy - bodyHalfH + innerInset)
                    lineTo(cx + bodyHalfW - 21.dp.toPx(), cy - bodyHalfH + innerInset)
                    lineTo(w - wingTipX - 16.dp.toPx(), cy)
                    lineTo(cx + bodyHalfW - 21.dp.toPx(), cy + bodyHalfH - innerInset)
                    lineTo(cx - bodyHalfW + 21.dp.toPx(), cy + bodyHalfH - innerInset)
                    close()
                }
                drawPath(
                    path = innerPath,
                    color = Color(0xFFFDE68A).copy(alpha = 0.42f),
                    style = Stroke(width = 1.dp.toPx(), join = StrokeJoin.Miter)
                )

                // Flanking glowing diamond jewels on left & right wings
                val jewelOffset = bodyHalfW - 26.dp.toPx()
                val jewelR = 5.5.dp.toPx()
                listOf(cx - jewelOffset, cx + jewelOffset).forEach { jx ->
                    val diamond = Path().apply {
                        moveTo(jx, cy - jewelR)
                        lineTo(jx + jewelR, cy)
                        lineTo(jx, cy + jewelR)
                        lineTo(jx - jewelR, cy)
                        close()
                    }
                    drawPath(
                        path = diamond,
                        brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFFDE68A), Color(0xFF10B981)))
                    )
                    drawPath(
                        path = diamond,
                        color = Color.White.copy(alpha = 0.85f),
                        style = Stroke(width = 0.8.dp.toPx(), join = StrokeJoin.Miter)
                    )
                }

                // Subtle 4-point star glint accents at top & bottom crest centers
                listOf(cy - bodyHalfH, cy + bodyHalfH).forEach { sy ->
                    val sr = 6.dp.toPx()
                    val star = Path().apply {
                        moveTo(cx, sy - sr)
                        lineTo(cx + sr * 0.24f, sy - sr * 0.24f)
                        lineTo(cx + sr, sy)
                        lineTo(cx + sr * 0.24f, sy + sr * 0.24f)
                        lineTo(cx, sy + sr)
                        lineTo(cx - sr * 0.24f, sy + sr * 0.24f)
                        lineTo(cx - sr, sy)
                        lineTo(cx - sr * 0.24f, sy - sr * 0.24f)
                        close()
                    }
                    drawPath(path = star, color = Color.White.copy(alpha = 0.92f))
                }
            }

            Text(
                text = "BENAR!",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 27.sp,
                    letterSpacing = 5.sp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White,
                            Color(0xFFFDE68A),
                            Color(0xFF6EE7B7)
                        )
                    ),
                    shadow = Shadow(
                        color = Color(0xFF000000).copy(alpha = 0.85f),
                        offset = Offset(0f, 3f),
                        blurRadius = 10f
                    )
                ),
                fontWeight = FontWeight.Black,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.testTag("correct_answer_banner")
            )
        }
    }
}

