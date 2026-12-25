package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.audio.SoundManager
import com.example.data.BorderCosmetic
import com.example.data.DailyMission
import com.example.data.FriendshipRecord
import com.example.data.GameNotification
import com.example.data.GameSettings
import com.example.data.LeaderboardEntry
import com.example.data.LevelSystem
import com.example.data.LiveSessionRecord
import com.example.data.NameBackgroundCosmetic
import com.example.data.NameColorCosmetic
import com.example.data.ShopItemType
import com.example.data.SubjectType
import com.example.data.TournamentParticipant
import com.example.data.TournamentPhase
import com.example.data.TournamentRoom
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.WibSchedule
import com.example.live.LiveBroadcastStatus
import com.example.live.LiveStreamState
import com.example.ui.theme.GamePurple
import com.example.ui.theme.CardCream
import com.example.ui.theme.CardStroke
import com.example.ui.theme.CardWhite
import com.example.ui.theme.GameBlue
import com.example.ui.theme.GameBlueSoft
import com.example.ui.theme.GameGold
import com.example.ui.theme.GameGoldBright
import com.example.ui.theme.GameGoldSoft
import com.example.ui.theme.GameGreen
import com.example.ui.theme.GameOrange
import com.example.ui.theme.GameOrangeBright
import com.example.ui.theme.GameOrangeSoft
import com.example.ui.theme.GameRed
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.RailBg
import com.example.ui.theme.StatusOnline
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Landscape AAA Gaming Launcher Hub modeled directly after Reference Image #1.
 * Features: Left Vertical Icon Rail, Top Greeting/Search/Wallet/Notification Bar,
 * Featured Hero Banner, 3-Card Activities/Modes, Level 1–120 Progress Strip,
 * Right Quick Stack + Your Statistics (500-question Win Rate Ring), and Far-Right Friends Rail.
 */
@Composable
fun HomeScreen(
    profileState: UiState<UserProfile>,
    playerLevel: Int,
    playerXp: Long,
    isGuest: Boolean,
    dailyMissions: List<DailyMission>,
    streakDay: Int,
    canClaimStreak: Boolean,
    notifications: List<GameNotification>,
    hasUnreadNotifications: Boolean = false,
    onMarkNotificationsRead: () -> Unit = {},
    tournamentRoom: TournamentRoom?,
    tournamentParticipants: List<TournamentParticipant>,
    friendshipsState: UiState<List<FriendshipRecord>>,
    friendSearchState: UiState<LeaderboardEntry?>,
    friendSearchPerformed: Boolean,
    leaderboardSoloPage: PaginatedUiState<LeaderboardEntry>,
    leaderboardMpPage: PaginatedUiState<LeaderboardEntry>,
    onOpenProfile: () -> Unit,
    onOpenTournament: () -> Unit,
    onStartAdventure: () -> Unit,
    onOpenMultiplayer: () -> Unit,
    onClaimMission: (String) -> Unit,
    onClaimDailyStreak: () -> Unit,
    onRequestSignIn: () -> Unit,
    onFriendsTabChanged: (Boolean) -> Unit,
    onRankingTabChanged: (Boolean) -> Unit,
    onSearchFriendExact: (String) -> Unit,
    onSendFriendInvite: (LeaderboardEntry) -> Unit,
    onAcceptFriendInvite: (String) -> Unit,
    onRemoveFriendship: (String) -> Unit,
    onBuyItem: (ShopItemType) -> Unit,
    onBuyWinnerEffect: (Long, Long?, String) -> Unit,
    onBuyEntryEffectPermanent: () -> Unit,
    ownedBorders: Set<String> = emptySet(),
    equippedBorderId: String? = null,
    ownedNameColors: Set<String> = emptySet(),
    equippedNameColorId: String? = null,
    ownedNameBgs: Set<String> = emptySet(),
    equippedNameBgId: String? = null,
    hasAdventureMedal6: Boolean = false,
    liveStreamState: LiveStreamState = LiveStreamState(),
    liveSessions: List<LiveSessionRecord> = emptyList(),
    onBuyBorder: (BorderCosmetic) -> Unit = {},
    onEquipBorder: (String?) -> Unit = {},
    onBuyNameColor: (NameColorCosmetic) -> Unit = {},
    onEquipNameColor: (String?) -> Unit = {},
    onBuyNameBg: (NameBackgroundCosmetic) -> Unit = {},
    onEquipNameBg: (String?) -> Unit = {},
    onStartLive: () -> Unit = {},
    onPauseLive: () -> Unit = {},
    onResumeLive: () -> Unit = {},
    onStopLive: () -> Unit = {},
    sfxVolume: Float = 0.8f,
    onSfxVolumeChange: (Float) -> Unit = {},
    onSignOut: () -> Unit = {},
    onSwitchAccount: () -> Unit = {},
    onPreviewEffect: (String) -> Unit,
    onLoadMoreSoloLeaderboard: () -> Unit,
    onLoadMoreMpLeaderboard: () -> Unit
) {
    // 0=Hub, 1=Misi/Event, 2=Teman, 3=Shop, 4=Ranking
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var previousTabBeforeFriends by rememberSaveable { mutableIntStateOf(0) }
    var showNotifications by remember { mutableStateOf(false) }
    var showLiveStrip by remember { mutableStateOf(false) }
    var showTierGallery by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showSignOutConfirm by remember { mutableStateOf(false) }
    var selectedFriendPopup by remember { mutableStateOf<FriendPopupInfo?>(null) }

    val profile = (profileState as? UiState.Success)?.data ?: UserProfile(displayName = "Petualang")
    val nf = remember { NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID")) }
    val allFriendships = (friendshipsState as? UiState.Success)?.data.orEmpty()
    val friends = allFriendships.filter { it.status == "accepted" }
    val pendingFriendInvites = allFriendships.count { it.status == "pending" && it.targetUid == profile.userId }
    val xpNeededHeader = LevelSystem.xpForNextLevel(playerLevel).coerceAtLeast(1L)
    val xpFracHeader = if (playerLevel >= LevelSystem.MAX_LEVEL) 1f else (playerXp.toFloat() / xpNeededHeader.toFloat()).coerceIn(0f, 1f)
    val xpPctHeader = (xpFracHeader * 100f).roundToInt().coerceIn(0, 100)

    LaunchedEffect(selectedTab) {
        onFriendsTabChanged(selectedTab == 2)
        onRankingTabChanged(selectedTab == 4)
    }

    // Automatically close the LIVE panel once streaming actually begins!
    LaunchedEffect(liveStreamState.status) {
        if (liveStreamState.status == LiveBroadcastStatus.LIVE) {
            showLiveStrip = false
        }
    }

    if (showTierGallery) {
        TierGalleryDialog(
            currentLevel = playerLevel,
            onDismiss = { showTierGallery = false }
        )
    }

    if (showSettings) {
        AudioSettingsDialog(
            sfxVolume = sfxVolume,
            onSfxVolumeChange = onSfxVolumeChange,
            onSignOut = {
                showSettings = false
                showSignOutConfirm = true
            },
            onSwitchAccount = {
                showSettings = false
                onSwitchAccount()
            },
            onDismiss = { showSettings = false }
        )
    }

    if (showSignOutConfirm) {
        Dialog(onDismissRequest = { showSignOutConfirm = false }) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = CardWhite,
                border = BorderStroke(1.4.dp, GameRed.copy(alpha = 0.65f)),
                shadowElevation = 18.dp,
                modifier = Modifier.widthIn(min = 280.dp, max = 380.dp).testTag("sign_out_confirm_dialog")
            ) {
                Column(
                    modifier = Modifier
                        .background(Brush.verticalGradient(listOf(Color(0xFF2B0E12), Color(0xFF160708))))
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(GameRed.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Keluar Akun",
                            tint = GameRed,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Text(
                        text = "Keluar Akun?",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "Apakah kamu yakin ingin keluar dari akun ini?",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary,
                        textAlign = TextAlign.Center
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            onClick = {
                                SoundManager.playTap()
                                showSignOutConfirm = false
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = CardCream,
                            border = BorderStroke(1.dp, CardStroke),
                            modifier = Modifier.weight(1f).height(42.dp).testTag("sign_out_cancel_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("Batal", fontSize = 12.sp, color = InkPrimary, fontWeight = FontWeight.Bold)
                            }
                        }
                        Surface(
                            onClick = {
                                SoundManager.playTap()
                                showSignOutConfirm = false
                                onSignOut()
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = GameRed,
                            modifier = Modifier.weight(1f).height(42.dp).testTag("sign_out_confirm_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("Keluar", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }
            }
        }
    }

    selectedFriendPopup?.let { friendInfo ->
        FriendQuickPopupCard(
            info = friendInfo,
            onOpenFriendsTab = {
                selectedFriendPopup = null
                selectedTab = 2
            },
            onDismiss = { selectedFriendPopup = null }
        )
    }

    BattleArenaBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(start = 10.dp, end = 10.dp, top = 2.dp, bottom = 2.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            // 1. FULL-WIDTH TOP BAR: Left [Avatar + centered Tier Emblem] beside [Right-shifted Nameplate/Name & Lv# + XP Bar] ... [Ranking] [LIVE] [Gold] [Diamond] [Bell]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                // LEFT IDENTITY CLUSTER: Avatar with enlarged Tier Emblem centered straight below it,
                // Name shifted further right so Mythic nameplate never touches the profile photo!
                Column(
                    verticalArrangement = Arrangement.spacedBy(0.dp),
                    modifier = Modifier.widthIn(max = 390.dp)
                ) {
                    // Row 1: Avatar photo + generous right gap + player name centered strictly inline with avatar
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.widthIn(max = 390.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 44.dp, height = 38.dp)
                                .clickable(onClick = {
                                    SoundManager.playTap()
                                    onOpenProfile()
                                })
                                .testTag("top_left_profile_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            AvatarBadge(
                                name = profile.displayName,
                                photoUrl = profile.photoUrl,
                                size = 34.dp,
                                ringColor = GameGoldBright,
                                bgColor = GameOrange,
                                borderStyleId = equippedBorderId
                            )
                        }

                        Spacer(modifier = Modifier.width(if (equippedNameBgId != null) 30.dp else 24.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.widthIn(max = 280.dp)
                        ) {
                            PlayerNameplate(
                                nameBgCosmeticId = equippedNameBgId,
                                bannerHeight = 36.dp,
                                modifier = Modifier
                                    .weight(1f, fill = false)
                                    .clickable {
                                        SoundManager.playTap()
                                        onOpenProfile()
                                    }
                            ) {
                                StyledPlayerName(
                                    text = profile.displayName.ifBlank { "Petualang" },
                                    colorCosmeticId = equippedNameColorId,
                                    style = (if (equippedNameBgId != null) {
                                        MaterialTheme.typography.titleSmall.copy(fontSize = 13.5.sp, lineHeight = 16.sp)
                                    } else {
                                        MaterialTheme.typography.titleMedium.copy(fontSize = 16.5.sp, lineHeight = 19.sp)
                                    }).copy(platformStyle = PlatformTextStyle(includeFontPadding = false)),
                                    fallbackColor = if (equippedNameBgId != null) Color.White else InkPrimary,
                                    fontWeight = FontWeight.Black,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (hasAdventureMedal6 || profile.bestStage >= 7L) {
                                LuxuryAdventureMedal(
                                    size = 24.dp,
                                    modifier = Modifier.testTag("home_adventure_medal_6")
                                )
                            }
                        }
                    }

                    // Row 2: Tier emblem centered directly under avatar + level # badge & XP bar aligned beside it
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .offset(y = (-4).dp)
                            .clickable {
                                SoundManager.playMenuOpen()
                                showTierGallery = true
                            }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("tier_emblem_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            LevelTierEmblem(
                                level = playerLevel,
                                size = 44.dp,
                                animated = true,
                                showLevelTag = false
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val headerTierRim = tierFamilyForLevel(playerLevel).rim
                            Surface(
                                shape = CircleShape,
                                color = Color.Transparent,
                                border = BorderStroke(1.3.dp, headerTierRim.copy(alpha = 0.92f)),
                                modifier = Modifier.size(23.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "$playerLevel",
                                        style = TextStyle(
                                            fontSize = 9.5.sp,
                                            color = headerTierRim,
                                            fontWeight = FontWeight.Black,
                                            textAlign = TextAlign.Center,
                                            platformStyle = PlatformTextStyle(includeFontPadding = false)
                                        ),
                                        maxLines = 1
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .width(144.dp)
                                    .height(6.5.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(CardCream)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(xpFracHeader.coerceAtLeast(0.04f))
                                        .height(6.5.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(Brush.horizontalGradient(listOf(GameOrange, GameGoldBright)))
                                )
                            }
                            Text(
                                text = if (playerLevel >= LevelSystem.MAX_LEVEL) "MAX" else "$xpPctHeader%",
                                fontSize = 9.sp,
                                color = GameGoldBright,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                // Ranking moved to the LEFT of the LIVE pill
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(34.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (selectedTab == 4) GameOrange.copy(alpha = 0.28f) else CardWhite.copy(alpha = 0.9f))
                        .border(1.dp, if (selectedTab == 4) GameGoldBright else CardStroke, RoundedCornerShape(50))
                        .clickable {
                            SoundManager.playMenuOpen()
                            selectedTab = if (selectedTab == 4) 0 else 4
                        }
                        .testTag("nav_rank"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = "Ranking",
                            tint = if (selectedTab == 4) GameGoldBright else GameOrangeBright,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Ranking",
                            fontSize = 10.5.sp,
                            color = if (selectedTab == 4) GameGoldBright else InkPrimary,
                            fontWeight = FontWeight.Black,
                            maxLines = 1
                        )
                    }
                }

                // Compact Elongated Horizontal Header LIVE Control with Record Icon
                HeaderLivePill(
                    liveStatus = liveStreamState.status,
                    isPanelOpen = showLiveStrip,
                    onClick = {
                        SoundManager.playMenuOpen()
                        showLiveStrip = !showLiveStrip
                    }
                )

                // Currency Badges (FPS completely removed)
                CurrencyPill(Icons.Filled.MonetizationOn, compactNumber(profile.gold, nf), GameGoldBright)
                CurrencyPill(Icons.Filled.Diamond, nf.format(profile.diamonds), GameBlue)

                    // Shop & Notification Bell
                    Box(contentAlignment = Alignment.TopEnd) {
                        Surface(
                            onClick = {
                                SoundManager.playMenuOpen()
                                val willOpen = !showNotifications
                                if (willOpen) {
                                    onMarkNotificationsRead()
                                }
                                showNotifications = willOpen
                            },
                            shape = CircleShape,
                            color = CardWhite,
                            border = BorderStroke(1.dp, CardStroke),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(40.dp)
                                .testTag("notifications_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.Notifications, contentDescription = "Notifikasi", tint = InkPrimary, modifier = Modifier.size(18.dp))
                            }
                        }
                        if (hasUnreadNotifications) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 4.dp, end = 4.dp)
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(GameRed)
                            )
                        }
                    }
                }

            // 2. FULL-WIDTH CENTER CONTENT + COMPACT RIGHT FRIENDS RAIL
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    AnimatedContent(
                        targetState = selectedTab,
                        transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(150)) },
                        label = "launcher_tab"
                    ) { tab ->
                        when (tab) {
                            0 -> LauncherMainHub(
                                profile = profile,
                                playerLevel = playerLevel,
                                playerXp = playerXp,
                                isGuest = isGuest,
                                tournamentRoom = tournamentRoom,
                                tournamentParticipants = tournamentParticipants,
                                liveStatus = liveStreamState.status,
                                liveCount = liveSessions.size,
                                equippedBorderId = equippedBorderId,
                                equippedNameColorId = equippedNameColorId,
                                onStartAdventure = onStartAdventure,
                                onOpenMultiplayer = onOpenMultiplayer,
                                onOpenTournament = onOpenTournament,
                                onOpenShop = { selectedTab = 3 },
                                onOpenLiveStrip = { showLiveStrip = true },
                                onOpenTierGallery = { showTierGallery = true }
                            )
                            1 -> MissionsEventTab(
                                missions = dailyMissions,
                                streakDay = streakDay,
                                canClaimStreak = canClaimStreak,
                                onClaimStreak = onClaimDailyStreak,
                                onClaimMission = onClaimMission,
                                onOpenTournament = onOpenTournament
                            )
                            2 -> FriendsTab(
                                profile = profile,
                                friendshipsState = friendshipsState,
                                searchState = friendSearchState,
                                searchPerformed = friendSearchPerformed,
                                onSearchExact = onSearchFriendExact,
                                onSendInvite = onSendFriendInvite,
                                onAcceptInvite = onAcceptFriendInvite,
                                onRemoveFriendship = onRemoveFriendship
                            )
                            3 -> ShopTab(
                                profile = profile,
                                ownedBorders = ownedBorders,
                                equippedBorderId = equippedBorderId,
                                ownedNameColors = ownedNameColors,
                                equippedNameColorId = equippedNameColorId,
                                ownedNameBgs = ownedNameBgs,
                                equippedNameBgId = equippedNameBgId,
                                onBuyItem = onBuyItem,
                                onBuyWinnerEffect = onBuyWinnerEffect,
                                onBuyEntryEffectPermanent = onBuyEntryEffectPermanent,
                                onBuyBorder = onBuyBorder,
                                onEquipBorder = onEquipBorder,
                                onBuyNameColor = onBuyNameColor,
                                onEquipNameColor = onEquipNameColor,
                                onBuyNameBg = onBuyNameBg,
                                onEquipNameBg = onEquipNameBg,
                                onPreviewEffect = onPreviewEffect
                            )
                            else -> LeaderboardTab(
                                currentUid = profile.userId,
                                soloPage = leaderboardSoloPage,
                                mpPage = leaderboardMpPage,
                                onLoadMoreSolo = onLoadMoreSoloLeaderboard,
                                onLoadMoreMp = onLoadMoreMpLeaderboard
                            )
                        }
                    }

                    // Horizontal LIVE Broadcasts Strip (toggled by LIVE button!)
                    androidx.compose.animation.AnimatedVisibility(
                        visible = showLiveStrip,
                        enter = fadeIn(tween(180)),
                        exit = fadeOut(tween(140)),
                        modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth().padding(horizontal = 4.dp)
                    ) {
                        LiveMatchesStrip(
                            liveSessions = liveSessions,
                            liveStreamState = liveStreamState,
                            onStartLive = onStartLive,
                            onPauseLive = onPauseLive,
                            onResumeLive = onResumeLive,
                            onStopLive = onStopLive,
                            onJoinArena = {
                                showLiveStrip = false
                                onOpenMultiplayer()
                            },
                            onClose = { showLiveStrip = false }
                        )
                    }

                    // Notifications Drawer Card
                    androidx.compose.animation.AnimatedVisibility(
                        visible = showNotifications,
                        enter = fadeIn(tween(160)),
                        exit = fadeOut(tween(120)),
                        modifier = Modifier.align(Alignment.TopEnd).padding(end = 4.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = CardWhite.copy(alpha = 0.98f),
                            border = BorderStroke(1.dp, GameOrange.copy(alpha = 0.55f)),
                            shadowElevation = 14.dp,
                            modifier = Modifier.width(300.dp).height(250.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("Aktivitas Terbaru", style = MaterialTheme.typography.titleSmall, color = InkPrimary, fontWeight = FontWeight.Black)
                                    IconButton(onClick = { showNotifications = false }, modifier = Modifier.size(32.dp)) {
                                        Icon(Icons.Filled.Close, contentDescription = "Tutup", tint = InkSecondary, modifier = Modifier.size(16.dp))
                                    }
                                }
                                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    itemsIndexed(notifications) { _, n ->
                                        Surface(shape = RoundedCornerShape(10.dp), color = CardCream, modifier = Modifier.fillMaxWidth()) {
                                            Column(modifier = Modifier.padding(8.dp)) {
                                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                    Text(n.title, style = MaterialTheme.typography.labelSmall, color = InkPrimary, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                                    Text(n.timeLabel, style = MaterialTheme.typography.labelSmall, color = InkMuted)
                                                }
                                                Text(n.detail, style = MaterialTheme.typography.labelSmall, color = InkSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // FAR-RIGHT VERTICAL UTILITY & FRIENDS RAIL (inside middle Row!)
                // Only ONE Add Friend button at the very bottom! Above shows friends avatars.
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = RailBg.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, CardStroke.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .width(58.dp)
                        .fillMaxHeight()
                        .testTag("friends_right_rail")
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Top/Middle: Friends avatars list (scrollable so bottom button never clips)
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Teman",
                                fontSize = 8.5.sp,
                                color = InkMuted,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1
                            )
                            if (friends.isNotEmpty()) {
                                friends.forEach { f ->
                                    val isRequester = f.requesterUid == profile.userId
                                    val otherUid = if (isRequester) f.targetUid else f.requesterUid
                                    val otherName = if (isRequester) f.targetName else f.requesterName
                                    val otherPhoto = if (isRequester) f.targetPhotoUrl else f.requesterPhotoUrl
                                    val otherId = if (isRequester) f.targetPlayerId else f.requesterPlayerId
                                    val matchedLb = (leaderboardSoloPage.items + leaderboardMpPage.items)
                                        .firstOrNull { it.userId == otherUid }
                                    val estimatedLevel = matchedLb?.let {
                                        ((it.bestStage / 4L).toInt() + 1).coerceIn(1, LevelSystem.MAX_LEVEL)
                                    } ?: 1
                                    Box(
                                        contentAlignment = Alignment.BottomEnd,
                                        modifier = Modifier.clickable {
                                            SoundManager.playTap()
                                            selectedFriendPopup = FriendPopupInfo(
                                                name = otherName.ifBlank { "Teman" },
                                                photoUrl = otherPhoto,
                                                playerId = otherId,
                                                level = estimatedLevel,
                                                tierName = LevelSystem.nameForLevel(estimatedLevel),
                                                soloPoints = matchedLb?.soloPoints ?: 0L,
                                                mpWins = matchedLb?.mpWins ?: 0L
                                            )
                                        }
                                    ) {
                                        AvatarBadge(name = otherName, photoUrl = otherPhoto, size = 38.dp, ringColor = GameGoldBright.copy(alpha = 0.55f))
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(StatusOnline)
                                                .border(1.5.dp, RailBg, CircleShape)
                                        )
                                    }
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .padding(top = 6.dp)
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(CardCream.copy(alpha = 0.6f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Filled.Groups,
                                        contentDescription = "Daftar Teman",
                                        tint = InkMuted,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }
                        }

                        // Bottom: SINGLE Dedicated Add Friend Toggle Button! (Tap again to close)
                        Box(contentAlignment = Alignment.TopEnd) {
                            Surface(
                                onClick = {
                                    SoundManager.playMenuOpen()
                                    if (selectedTab == 2) {
                                        selectedTab = if (previousTabBeforeFriends == 2) 0 else previousTabBeforeFriends
                                    } else {
                                        previousTabBeforeFriends = selectedTab
                                        selectedTab = 2
                                    }
                                },
                                shape = CircleShape,
                                color = if (selectedTab == 2) GameOrange else GameOrange.copy(alpha = 0.22f),
                                border = BorderStroke(1.dp, GameOrangeBright.copy(alpha = 0.8f)),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(42.dp)
                                    .testTag("rail_add_friend_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Filled.GroupAdd,
                                        contentDescription = "Tambah Teman",
                                        tint = if (selectedTab == 2) Color.White else GameOrangeBright,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                            if (pendingFriendInvites > 0) {
                                Box(
                                    modifier = Modifier
                                        .size(9.dp)
                                        .clip(CircleShape)
                                        .background(GameGoldBright)
                                )
                            }
                        }
                    }
                }
            }

            // 3. SLIM FULL-WIDTH BOTTOM MENUBAR (Thinner to prevent clipping across screens!)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = RailBg.copy(alpha = 0.96f),
                border = BorderStroke(1.dp, CardStroke.copy(alpha = 0.85f)),
                shadowElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BottomNavPill(
                        icon = Icons.Filled.Home,
                        label = "Beranda",
                        selected = selectedTab == 0,
                        testTag = "nav_home",
                        modifier = Modifier.weight(1f)
                    ) { selectedTab = 0 }
                    BottomNavPill(
                        icon = Icons.Filled.LocalFireDepartment,
                        label = "Misi",
                        selected = selectedTab == 1,
                        badge = canClaimStreak || dailyMissions.any { !it.claimed && it.progress >= it.target },
                        testTag = "nav_missions",
                        modifier = Modifier.weight(1f)
                    ) { selectedTab = 1 }
                    BottomNavPill(
                        icon = Icons.Filled.ShoppingBag,
                        label = "Shop",
                        selected = selectedTab == 3,
                        testTag = "nav_shop",
                        modifier = Modifier.weight(1f)
                    ) { selectedTab = 3 }
                    BottomNavPill(
                        icon = Icons.Filled.Settings,
                        label = "Pengaturan",
                        selected = showSettings,
                        testTag = "rail_settings_button",
                        modifier = Modifier.weight(1f)
                    ) { showSettings = true }
                }
            }
        }
    }
}

@Composable
private fun BottomNavPill(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    badge: Boolean = false,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = {
            SoundManager.playMenuOpen()
            onClick()
        },
        shape = RoundedCornerShape(10.dp),
        color = if (selected) GameOrange.copy(alpha = 0.25f) else Color.Transparent,
        border = if (selected) BorderStroke(1.dp, GameOrangeBright.copy(alpha = 0.7f)) else null,
        modifier = modifier
            .height(32.dp)
            .padding(horizontal = 3.dp)
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (selected) GameGoldBright else InkSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = label,
                    fontSize = 11.sp,
                    color = if (selected) InkPrimary else InkSecondary,
                    fontWeight = if (selected) FontWeight.Black else FontWeight.Bold,
                    maxLines = 1
                )
            }
            if (badge) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 5.dp, end = 8.dp)
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(GameRed)
                )
            }
        }
    }
}

@Composable
private fun LauncherMainHub(
    profile: UserProfile,
    playerLevel: Int,
    playerXp: Long,
    isGuest: Boolean,
    tournamentRoom: TournamentRoom?,
    tournamentParticipants: List<TournamentParticipant>,
    liveStatus: LiveBroadcastStatus,
    liveCount: Int,
    equippedBorderId: String?,
    equippedNameColorId: String?,
    onStartAdventure: () -> Unit,
    onOpenMultiplayer: () -> Unit,
    onOpenTournament: () -> Unit,
    onOpenShop: () -> Unit,
    onOpenLiveStrip: () -> Unit,
    onOpenTierGallery: () -> Unit
) {
    val info = WibSchedule.currentInfo()
    val participantCount = tournamentParticipants.size.coerceAtLeast(tournamentRoom?.participantCount?.toInt() ?: 0)
    val isRegistered = tournamentParticipants.any { it.userId == profile.userId }
    val adventurWinRate = LevelSystem.adventurWinRatePercent(
        bestStage = profile.bestStage,
        totalCorrect = profile.totalQuizCorrect,
        totalAnswered = profile.totalQuizAnswered
    )
    val totalMatches = profile.soloWins + profile.soloLosses + profile.mpWins + profile.mpLosses
    val accuracyPct = if (profile.totalQuizAnswered > 0) {
        ((profile.totalQuizCorrect * 100L) / profile.totalQuizAnswered).toInt().coerceIn(0, 100)
    } else 0
    val xpNeeded = LevelSystem.xpForNextLevel(playerLevel).coerceAtLeast(1L)
    val xpFrac = if (playerLevel >= LevelSystem.MAX_LEVEL) 1f else (playerXp.toFloat() / xpNeeded.toFloat()).coerceIn(0.05f, 1f)
    val nf = remember { NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID")) }

    val inf = rememberInfiniteTransition(label = "hub_glow")
    val heroGlow by inf.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(1900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "hero_glow"
    )

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 0.dp, end = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // LEFT-CENTER COLUMN: Widened Turnamen Banner (same height) + Adventur & Multi Player cards
        Column(
            modifier = Modifier
                .weight(1.92f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // 1. SINGLE Entry for Turnamen Mingguan (Hero Banner)
            val isTournamentLive = info.phase == TournamentPhase.LIVE_WEDNESDAY
            val isTournamentRegOpen = info.phase == TournamentPhase.REGISTRATION_OPEN
            val bannerBorderBrush = if (isTournamentLive) {
                Brush.linearGradient(
                    listOf(
                        GameGreen.copy(alpha = 0.9f),
                        Color(0xFF6EE7B7).copy(alpha = 0.65f + 0.3f * heroGlow),
                        GameGreen.copy(alpha = 0.85f)
                    )
                )
            } else {
                Brush.linearGradient(
                    listOf(
                        GameGoldBright.copy(alpha = 0.55f + 0.35f * heroGlow),
                        GameOrangeBright.copy(alpha = 0.55f),
                        Color(0xFFFDE68A).copy(alpha = 0.45f + 0.35f * heroGlow)
                    )
                )
            }
            val bannerInf = rememberInfiniteTransition(label = "tournament_luxury_bg")
            val orbDrift by bannerInf.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(tween(4200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
                label = "banner_orb_drift"
            )
            val sparklePulse by bannerInf.animateFloat(
                initialValue = 0.25f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
                label = "banner_sparkle"
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1.10f)
                    .shadow(10.dp, RoundedCornerShape(20.dp), ambientColor = GameGoldBright.copy(alpha = 0.28f), spotColor = GameOrangeBright.copy(alpha = 0.32f))
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.5.dp, bannerBorderBrush, RoundedCornerShape(20.dp))
                    .clickable {
                        SoundManager.playMenuOpen()
                        onOpenTournament()
                    }
                    .testTag("tournament_event_banner")
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_arena_banner),
                    contentDescription = "Event Turnamen Mingguan",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            if (isTournamentLive) {
                                Brush.linearGradient(
                                    colorStops = arrayOf(
                                        0.0f to Color(0xF0082B1A),
                                        0.48f to Color(0xD80D3E25),
                                        1.0f to Color(0xD4072416)
                                    )
                                )
                            } else {
                                Brush.linearGradient(
                                    colorStops = arrayOf(
                                        0.0f to Color(0xF01C0708),
                                        0.42f to Color(0xDB2E0D0D),
                                        0.76f to Color(0xD6260B11),
                                        1.0f to Color(0xE8160506)
                                    )
                                )
                            }
                        )
                )
                // Luxury ambient glowing orbs & delicate gold sparkle particles (NO sweep/kibasan!)
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val warmOrb = if (isTournamentLive) Color(0xFF34D399) else GameGoldBright
                    val crimsonOrb = if (isTournamentLive) Color(0xFF10B981) else Color(0xFFE11D48)

                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(warmOrb.copy(alpha = 0.24f), Color.Transparent),
                            center = Offset(w * (0.22f + 0.14f * orbDrift), h * 0.18f),
                            radius = w * 0.34f
                        ),
                        center = Offset(w * (0.22f + 0.14f * orbDrift), h * 0.18f),
                        radius = w * 0.34f
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(crimsonOrb.copy(alpha = 0.20f), Color.Transparent),
                            center = Offset(w * (0.58f - 0.12f * orbDrift), h * 0.88f),
                            radius = w * 0.32f
                        ),
                        center = Offset(w * (0.58f - 0.12f * orbDrift), h * 0.88f),
                        radius = w * 0.32f
                    )
                    // Delicate twinkling starlight dots
                    val dots = listOf(
                        Triple(0.14f, 0.22f, 1.8f),
                        Triple(0.36f, 0.78f, 1.5f),
                        Triple(0.49f, 0.20f, 2.1f),
                        Triple(0.62f, 0.62f, 1.4f),
                        Triple(0.28f, 0.48f, 1.2f),
                        Triple(0.70f, 0.24f, 1.6f)
                    )
                    dots.forEachIndexed { idx, (px, py, rDp) ->
                        val a = if (idx % 2 == 0) sparklePulse else (1.15f - sparklePulse).coerceIn(0.2f, 1f)
                        drawCircle(
                            color = Color(0xFFFDE68A).copy(alpha = 0.55f * a),
                            radius = rDp.dp.toPx(),
                            center = Offset(w * px, h * py)
                        )
                    }
                }

                // Left Title + Gold/Diamond Icon Reward + Registered Count + Center CTA + Right Animated Trophy Art
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 12.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // LEFT: Status Badge + TURNAMEN + [500.000 Gold / 1.000 Diamond    ...    Registered Count]
                    Column(
                        modifier = Modifier.weight(1.42f).fillMaxHeight(),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = when {
                                    isTournamentLive -> GameGreen
                                    isTournamentRegOpen -> GameGoldBright
                                    else -> GameOrange
                                }
                            ) {
                                Text(
                                    text = when {
                                        isTournamentLive -> "LIVE"
                                        isTournamentRegOpen -> "PRAREGISTRASI"
                                        else -> "EVENT"
                                    },
                                    fontSize = 8.5.sp,
                                    color = if (isTournamentRegOpen) Color(0xFF1A0909) else Color.White,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.5.dp)
                                )
                            }
                            Text(
                                text = "TURNAMEN",
                                style = MaterialTheme.typography.titleMedium,
                                color = InkPrimary,
                                fontWeight = FontWeight.Black,
                                maxLines = 1
                            )
                            // Grand Prize directly beneath TURNAMEN title (registered players chip removed)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.MonetizationOn,
                                        contentDescription = "Gold",
                                        tint = GameGoldBright,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "500.000",
                                        fontSize = 10.sp,
                                        color = GameGoldBright,
                                        fontWeight = FontWeight.Black,
                                        maxLines = 1
                                    )
                                }
                                Text(
                                    text = "/",
                                    fontSize = 10.sp,
                                    color = InkSecondary,
                                    fontWeight = FontWeight.Black
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Diamond,
                                        contentDescription = "Diamond",
                                        tint = GameBlue,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "1.000",
                                        fontSize = 10.sp,
                                        color = Color(0xFF93C5FD),
                                        fontWeight = FontWeight.Black,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    // CENTER: Praregistrasi (Yellow) when registration open / Masuk Arena (Green) when live
                    Box(
                        modifier = Modifier.weight(0.68f),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isTournamentRegOpen || isTournamentLive) {
                            Surface(
                                onClick = {
                                    SoundManager.playMenuOpen()
                                    onOpenTournament()
                                },
                                shape = RoundedCornerShape(50),
                                color = if (isTournamentRegOpen) GameGoldBright else GameGreen,
                                shadowElevation = 8.dp,
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                                modifier = Modifier.testTag("tournament_banner_cta")
                            ) {
                                Text(
                                    text = if (isTournamentRegOpen) "Praregistrasi" else "Masuk Arena",
                                    fontSize = 9.5.sp,
                                    color = if (isTournamentLive) Color.White else Color(0xFF1A0909),
                                    fontWeight = FontWeight.Black,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }

                    // RIGHT: Elegant Animated Championship Trophy Artwork replacing the old TOP.1-50 list
                    TournamentTrophyAnimatedCard(
                        modifier = Modifier
                            .fillMaxHeight()
                            .aspectRatio(1f)
                    )
                }
            }

            // 2. SINGLE Entry for Adventur & SINGLE Entry for Multi Player (symmetric full-height fit!)
            Row(
                modifier = Modifier.fillMaxWidth().weight(0.92f),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ActivityModeCard(
                    title = "Adventur",
                    subtitle = "Mode Solo • 15d/20d/30d",
                    badgeText = "${adventurWinRate.roundToInt()}%",
                    accent = GameOrangeBright,
                    icon = Icons.Filled.Explore,
                    onClick = onStartAdventure,
                    modifier = Modifier.weight(1f).fillMaxHeight().testTag("start_adventure_button")
                )
                ActivityModeCard(
                    title = "Multi Player",
                    subtitle = if (isGuest) "Khusus akun Email terverifikasi" else "Duel Realtime • 3 Nyawa",
                    badgeText = if (isGuest) "TERKUNCI" else "ONLINE",
                    accent = if (isGuest) GameRed else GameBlue,
                    icon = Icons.Filled.Groups,
                    onClick = onOpenMultiplayer,
                    modifier = Modifier.weight(1f).fillMaxHeight().testTag("open_multiplayer_button")
                )
            }
        }

        // RIGHT COLUMN: Symmetric "Statistik Kamu" Card filling full height cleanly
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = CardWhite,
            border = BorderStroke(1.dp, GameOrange.copy(alpha = 0.42f)),
            modifier = Modifier
                .weight(0.96f)
                .fillMaxHeight()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color(0xFF2B0E0D), Color(0xFF180808))))
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start, verticalAlignment = Alignment.CenterVertically) {
                    Text("Statistik", style = MaterialTheme.typography.titleSmall, color = InkPrimary, fontWeight = FontWeight.ExtraBold)
                }

                // Slightly larger Adventur Win-Rate Ring shifted slightly upward
                Box(
                    modifier = Modifier
                        .offset(y = (-6).dp)
                        .size(94.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stroke = Stroke(width = 8.5.dp.toPx(), cap = StrokeCap.Round)
                        drawArc(
                            color = Color(0xFF3E1816),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = stroke
                        )
                        drawArc(
                            brush = Brush.sweepGradient(listOf(GameOrange, GameOrangeBright, GameGoldBright, GameOrange)),
                            startAngle = -90f,
                            sweepAngle = ((adventurWinRate / 100f) * 360f).coerceAtLeast(if (profile.bestStage > 0) 6f else 0f),
                            useCenter = false,
                            style = stroke
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Win Rate", fontSize = 8.5.sp, color = Color(0xFFE5E7EB), fontWeight = FontWeight.Bold)
                        Text(
                            text = String.format(Locale.US, "%.1f%%", adventurWinRate),
                            style = MaterialTheme.typography.titleMedium,
                            color = InkPrimary,
                            fontWeight = FontWeight.Black
                        )
                        Text("${profile.bestStage}/500", fontSize = 8.5.sp, color = GameGoldBright, fontWeight = FontWeight.Bold)
                    }
                }

                // 3 Mini Stat Badges (Menang renamed to Win, crisp bright readable labels)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Top
                ) {
                    MiniStatBadge("$accuracyPct%", "Akurasi", Icons.Filled.Star, GameGoldBright, Modifier.weight(1f))
                    MiniStatBadge("$totalMatches", "Match", Icons.Filled.Groups, GameBlue, Modifier.weight(1f))
                    MiniStatBadge("${profile.soloWins + profile.mpWins}", "Win", Icons.Filled.EmojiEvents, GameGreen, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun TournamentTrophyAnimatedCard(modifier: Modifier = Modifier) {
    val inf = rememberInfiniteTransition(label = "tournament_trophy_fx")
    val trophyPhase by inf.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2.0).toFloat(),
        animationSpec = infiniteRepeatable(tween(5200, easing = LinearEasing), RepeatMode.Restart),
        label = "trophy_phase"
    )
    val auraPhase by inf.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2.0).toFloat(),
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
        label = "trophy_aura_phase"
    )
    val floatY = kotlin.math.sin(trophyPhase) * 2.5f
    val breathScale = 1.016f + kotlin.math.sin(trophyPhase) * 0.016f
    val auraAlpha = 0.42f + 0.38f * ((kotlin.math.sin(auraPhase) + 1f) * 0.5f)
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_tournament_trophy)
    } else {
        null
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                translationY = floatY
                scaleX = breathScale
                scaleY = breathScale
            },
        contentAlignment = Alignment.Center
    ) {
        // Soft breathing radial golden aura behind the embossed frame
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        GameGoldBright.copy(alpha = 0.62f * auraAlpha),
                        GameOrangeBright.copy(alpha = 0.28f * auraAlpha),
                        Color.Transparent
                    ),
                    center = Offset(size.width / 2f, size.height / 2f),
                    radius = size.minDimension * 0.66f
                ),
                radius = size.minDimension * 0.66f,
                center = Offset(size.width / 2f, size.height / 2f)
            )
        }

        // Embossed / 3D raised "efek sembul" metallic frame with deep layered shadow & beveled rim (NO shimmer sweep!)
        Box(
            modifier = Modifier
                .fillMaxSize(0.92f)
                .shadow(
                    elevation = 14.dp,
                    shape = RoundedCornerShape(16.dp),
                    ambientColor = Color.Black.copy(alpha = 0.85f),
                    spotColor = GameGoldBright.copy(alpha = 0.45f)
                )
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFFFFF3C4),
                            GameGoldBright,
                            Color(0xFF7A4E0B),
                            Color(0xFF2B1205)
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(240f, 240f)
                    )
                )
                .padding(2.5.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(13.5.dp))
                    .border(
                        1.dp,
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.55f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.55f)
                            )
                        ),
                        RoundedCornerShape(13.5.dp)
                    )
            ) {
                AsyncImage(
                    model = R.drawable.img_tournament_trophy,
                    contentDescription = "Hadiah Turnamen",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                // Subtle top-left bevel highlight + bottom-right inner shadow for authentic embossed depth
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                colorStops = arrayOf(
                                    0.0f to Color.White.copy(alpha = 0.14f),
                                    0.28f to Color.Transparent,
                                    0.78f to Color.Transparent,
                                    1.0f to Color.Black.copy(alpha = 0.34f)
                                )
                            )
                        )
                )
            }
        }
    }
}

@Composable
private fun HeaderLivePill(
    liveStatus: LiveBroadcastStatus,
    isPanelOpen: Boolean,
    onClick: () -> Unit
) {
    val isLive = liveStatus == LiveBroadcastStatus.LIVE
    val isPaused = liveStatus == LiveBroadcastStatus.PAUSED

    val pulseTransition = rememberInfiniteTransition(label = "header_live_pulse")
    val dotAlpha by pulseTransition.animateFloat(
        initialValue = if (isLive) 0.55f else 1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(750, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "header_live_dot_alpha"
    )

    val borderTint = when {
        isLive -> StatusOnline
        isPaused -> GameRed
        isPanelOpen -> GameOrangeBright
        else -> CardStroke
    }
    val containerTint = when {
        isLive -> StatusOnline.copy(alpha = 0.16f)
        isPaused -> GameRed.copy(alpha = 0.18f)
        isPanelOpen -> GameOrangeSoft
        else -> RailBg.copy(alpha = 0.85f)
    }
    val iconTint = when {
        isLive -> StatusOnline.copy(alpha = dotAlpha)
        isPaused -> GameRed
        else -> InkSecondary
    }

    // Elongated compact horizontal pill; when LIVE/PAUSED shows ONLY the colored record icon (no "LIVE" text outside match!)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = containerTint,
        border = BorderStroke(if (isLive || isPaused) 1.4.dp else 1.dp, borderTint),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .widthIn(min = 68.dp, max = 92.dp)
            .height(36.dp)
            .testTag("header_live_button")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Filled.FiberManualRecord,
                contentDescription = when {
                    isLive -> "Siaran aktif"
                    isPaused -> "Siaran dijeda"
                    else -> "Buka daftar siaran"
                },
                tint = iconTint,
                modifier = Modifier.size(if (isLive || isPaused) 17.dp else 14.dp)
            )
            if (!isLive && !isPaused) {
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "LIVE",
                    fontSize = 10.sp,
                    color = InkPrimary,
                    fontWeight = FontWeight.Black,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun LiveMatchesStrip(
    liveSessions: List<LiveSessionRecord>,
    liveStreamState: LiveStreamState,
    onStartLive: () -> Unit,
    onPauseLive: () -> Unit,
    onResumeLive: () -> Unit,
    onStopLive: () -> Unit,
    onJoinArena: () -> Unit,
    onClose: () -> Unit
) {
    val isLive = liveStreamState.status == LiveBroadcastStatus.LIVE
    val isPaused = liveStreamState.status == LiveBroadcastStatus.PAUSED
    val accentColor = when {
        isLive -> StatusOnline
        isPaused -> GameRed
        else -> CardStroke
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CardWhite.copy(alpha = 0.98f),
        border = BorderStroke(1.2.dp, accentColor.copy(alpha = 0.85f)),
        shadowElevation = 16.dp,
        modifier = Modifier.fillMaxWidth().testTag("live_horizontal_strip")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(
                        imageVector = Icons.Filled.FiberManualRecord,
                        contentDescription = null,
                        tint = when {
                            isLive -> StatusOnline
                            isPaused -> GameRed
                            else -> InkMuted
                        },
                        modifier = Modifier.size(13.dp)
                    )
                    Text("Daftar Siaran", style = MaterialTheme.typography.titleSmall, color = InkPrimary, fontWeight = FontWeight.Black)
                    Text("(${liveSessions.size})", fontSize = 11.sp, color = StatusOnline, fontWeight = FontWeight.Bold)
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = CardCream,
                        border = BorderStroke(0.8.dp, GameGoldBright.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = liveStreamState.qualityLabel,
                            fontSize = 9.sp,
                            color = GameGoldBright,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    when (liveStreamState.status) {
                        LiveBroadcastStatus.STOPPED -> {
                            Surface(
                                onClick = {
                                    SoundManager.playTap()
                                    onStartLive()
                                },
                                shape = RoundedCornerShape(50),
                                color = StatusOnline,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("start_live_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Filled.FiberManualRecord, contentDescription = null, tint = Color.White, modifier = Modifier.size(11.dp))
                                    Text("Mulai LIVE", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Black)
                                }
                            }
                        }
                        LiveBroadcastStatus.LIVE -> {
                            Surface(
                                onClick = {
                                    SoundManager.playTap()
                                    onPauseLive()
                                },
                                shape = RoundedCornerShape(50),
                                color = GameRed.copy(alpha = 0.18f),
                                border = BorderStroke(1.dp, GameRed),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("pause_live_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Filled.Pause, contentDescription = "Jeda", tint = GameRed, modifier = Modifier.size(13.dp))
                                    Text("Jeda", fontSize = 10.sp, color = GameRed, fontWeight = FontWeight.Black)
                                }
                            }
                            Surface(
                                onClick = {
                                    SoundManager.playTap()
                                    onStopLive()
                                },
                                shape = RoundedCornerShape(50),
                                color = GameRed,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("stop_live_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Filled.Stop, contentDescription = "Stop", tint = Color.White, modifier = Modifier.size(13.dp))
                                    Text("Stop", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Black)
                                }
                            }
                        }
                        LiveBroadcastStatus.PAUSED -> {
                            Surface(
                                onClick = {
                                    SoundManager.playTap()
                                    onResumeLive()
                                },
                                shape = RoundedCornerShape(50),
                                color = StatusOnline,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("resume_live_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Filled.PlayArrow, contentDescription = "Lanjut", tint = Color.White, modifier = Modifier.size(13.dp))
                                    Text("Lanjut", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Black)
                                }
                            }
                            Surface(
                                onClick = {
                                    SoundManager.playTap()
                                    onStopLive()
                                },
                                shape = RoundedCornerShape(50),
                                color = GameRed,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("stop_live_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Filled.Stop, contentDescription = "Stop", tint = Color.White, modifier = Modifier.size(13.dp))
                                    Text("Stop", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Black)
                                }
                            }
                        }
                    }
                    IconButton(onClick = onClose, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Icon(Icons.Filled.Close, contentDescription = "Tutup", tint = InkSecondary, modifier = Modifier.size(16.dp))
                    }
                }
            }

            if (liveSessions.isEmpty()) {
                Text(
                    text = "Belum ada pemain yang sedang siaran. Klik \"Mulai LIVE\" untuk merekam & tampil 1080p 60fps secara mulus!",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkSecondary,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(end = 4.dp)
                ) {
                    items(liveSessions, key = { it.id.ifBlank { it.userId } }) { session ->
                        val sessionPaused = session.modeLabel.startsWith("JEDA", ignoreCase = true)
                        val dotColor = if (sessionPaused) GameRed else StatusOnline
                        Surface(
                            onClick = onJoinArena,
                            shape = RoundedCornerShape(14.dp),
                            color = CardCream,
                            border = BorderStroke(1.dp, dotColor.copy(alpha = 0.7f)),
                            modifier = Modifier.width(168.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(contentAlignment = Alignment.BottomEnd) {
                                    AvatarBadge(
                                        name = session.displayName,
                                        photoUrl = session.photoUrl,
                                        size = 38.dp,
                                        ringColor = dotColor
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(11.dp)
                                            .clip(CircleShape)
                                            .background(dotColor)
                                            .border(1.5.dp, CardCream, CircleShape)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(session.displayName, fontSize = 11.sp, color = InkPrimary, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("Lv.${session.level} • ${session.modeLabel}", fontSize = 9.sp, color = GameGoldBright, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InventoryMiniPill(
    label: String,
    count: Long,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = {
            SoundManager.playTap()
            onClick()
        },
        shape = RoundedCornerShape(8.dp),
        color = tint.copy(alpha = 0.16f),
        border = BorderStroke(0.8.dp, tint.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(11.dp))
            Text("$label:$count", fontSize = 9.sp, color = InkPrimary, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun EffectMiniPill(label: String, active: Boolean, tint: Color) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (active) tint.copy(alpha = 0.22f) else CardCream,
        border = BorderStroke(0.8.dp, if (active) tint else CardStroke)
    ) {
        Text(
            text = if (active) "$label ON" else label,
            fontSize = 8.5.sp,
            color = if (active) tint else InkMuted,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun ActivityModeCard(
    title: String,
    subtitle: String,
    badgeText: String,
    accent: Color,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val inf = rememberInfiniteTransition(label = "mode_card_fx_$title")
    val glowPhase by inf.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2.0).toFloat(),
        animationSpec = infiniteRepeatable(tween(3400, easing = LinearEasing), RepeatMode.Restart),
        label = "mode_glow_phase"
    )
    val glowPulse = 0.55f + 0.45f * ((kotlin.math.sin(glowPhase) + 1f) * 0.5f)

    Surface(
        onClick = {
            SoundManager.playTap()
            onClick()
        },
        shape = RoundedCornerShape(18.dp),
        color = CardWhite,
        border = BorderStroke(1.3.dp, accent.copy(alpha = 0.52f + 0.35f * glowPulse)),
        shadowElevation = 6.dp,
        modifier = modifier.height(126.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(accent.copy(alpha = 0.30f), Color(0xFF1A0909))))
        ) {
            // Subtle ambient radial orbs (diagonal glint/kibasan sweep removed)
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(accent.copy(alpha = 0.32f * glowPulse), Color.Transparent),
                        center = Offset(w * 0.85f, h * 0.18f),
                        radius = w * 0.65f
                    ),
                    center = Offset(w * 0.85f, h * 0.18f),
                    radius = w * 0.65f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(accent.copy(alpha = 0.16f * glowPulse), Color.Transparent),
                        center = Offset(w * 0.15f, h * 0.92f),
                        radius = w * 0.45f
                    ),
                    center = Offset(w * 0.15f, h * 0.92f),
                    radius = w * 0.45f
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Brush.radialGradient(listOf(accent.copy(alpha = 0.55f), accent.copy(alpha = 0.2f))))
                            .border(1.dp, accent.copy(alpha = 0.7f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(icon, contentDescription = title, tint = Color.White, modifier = Modifier.size(19.dp))
                    }
                    Surface(shape = RoundedCornerShape(50), color = accent) {
                        Text(badgeText, fontSize = 9.sp, color = Color.White, fontWeight = FontWeight.Black, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.5.dp))
                    }
                }

                Column(modifier = Modifier.align(Alignment.BottomStart), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, color = InkPrimary, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(subtitle, style = MaterialTheme.typography.labelSmall, color = InkSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun AudioSettingsDialog(
    sfxVolume: Float,
    onSfxVolumeChange: (Float) -> Unit,
    onSignOut: () -> Unit,
    onSwitchAccount: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = CardWhite,
            border = BorderStroke(1.2.dp, GameOrange.copy(alpha = 0.65f)),
            shadowElevation = 18.dp,
            modifier = Modifier.widthIn(min = 340.dp, max = 440.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.Settings, contentDescription = null, tint = GameGoldBright, modifier = Modifier.size(19.dp))
                        Text(
                            text = "Pengaturan",
                            style = MaterialTheme.typography.titleMedium,
                            color = InkPrimary,
                            fontWeight = FontWeight.Black
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("settings_close_button")) {
                        Icon(Icons.Filled.Close, contentDescription = "Tutup", tint = InkSecondary, modifier = Modifier.size(18.dp))
                    }
                }

                // Compact SFX Volume Only (background music removed)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, null, tint = GameOrangeBright, modifier = Modifier.size(16.dp))
                    Text("Efek", fontSize = 11.sp, color = InkPrimary, fontWeight = FontWeight.Bold, modifier = Modifier.width(34.dp))
                    Slider(
                        value = sfxVolume,
                        onValueChange = onSfxVolumeChange,
                        onValueChangeFinished = { SoundManager.playTap() },
                        colors = SliderDefaults.colors(
                            thumbColor = GameOrangeBright,
                            activeTrackColor = GameOrangeBright,
                            inactiveTrackColor = GameOrangeSoft
                        ),
                        modifier = Modifier.weight(1f).height(26.dp).testTag("settings_sfx_slider")
                    )
                    Text("${(sfxVolume * 100).roundToInt()}%", fontSize = 10.5.sp, color = GameOrangeBright, fontWeight = FontWeight.Black, modifier = Modifier.width(34.dp), textAlign = TextAlign.End)
                }

                // Account Actions: Switch Account & Sign Out
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        onClick = {
                            SoundManager.playTap()
                            onSwitchAccount()
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = GameBlueSoft,
                        border = BorderStroke(1.dp, GameBlue.copy(alpha = 0.65f)),
                        modifier = Modifier.weight(1f).height(38.dp).testTag("settings_switch_account_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Icon(Icons.Filled.SwapHoriz, null, tint = GameBlue, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Ganti Akun", fontSize = 11.5.sp, color = InkPrimary, fontWeight = FontWeight.Black)
                        }
                    }
                    Surface(
                        onClick = {
                            SoundManager.playTap()
                            onSignOut()
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = GameRed.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, GameRed.copy(alpha = 0.7f)),
                        modifier = Modifier.weight(1f).height(38.dp).testTag("sign_out_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Logout, null, tint = GameRed, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Keluar Akun", fontSize = 11.5.sp, color = GameRed, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickModeListRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = {
            SoundManager.playTap()
            onClick()
        },
        shape = RoundedCornerShape(14.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, CardStroke),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(accent.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(18.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.labelLarge, color = InkPrimary, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = InkMuted, maxLines = 1)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = InkMuted, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun MiniStatBadge(
    value: String,
    label: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(tint.copy(alpha = 0.16f))
                .border(1.dp, tint.copy(alpha = 0.45f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(13.dp))
        }
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall,
            color = InkPrimary,
            fontWeight = FontWeight.Black,
            maxLines = 1,
            softWrap = false
        )
        Text(
            text = label,
            fontSize = 9.5.sp,
            color = Color(0xFFF3F4F6),
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun RailIconButton(
    icon: ImageVector,
    contentDescription: String,
    selected: Boolean,
    badge: Boolean = false,
    testTag: String? = null,
    onClick: () -> Unit
) {
    Box(contentAlignment = Alignment.TopEnd) {
        Surface(
            onClick = {
                SoundManager.playTap()
                onClick()
            },
            shape = CircleShape,
            color = if (selected) GameOrange.copy(alpha = 0.28f) else Color.Transparent,
            border = if (selected) BorderStroke(1.dp, GameOrangeBright) else null,
            modifier = Modifier
                .size(40.dp)
                .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = if (selected) GameOrangeBright else InkMuted,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        if (badge) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(GameGoldBright)
            )
        }
    }
}

@Composable
private fun CurrencyPill(icon: ImageVector, text: String, tint: Color) {
    Surface(
        shape = RoundedCornerShape(50),
        color = CardWhite,
        border = BorderStroke(1.dp, CardStroke)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
            Text(text, style = MaterialTheme.typography.labelMedium, color = InkPrimary, fontWeight = FontWeight.ExtraBold)
        }
    }
}

private fun compactNumber(value: Long, nf: NumberFormat): String = when {
    value >= 1_000_000 -> String.format(Locale.US, "%.1fJt", value / 1_000_000.0)
    value >= 10_000 -> String.format(Locale.US, "%.1fK", value / 1_000.0)
    else -> nf.format(value)
}

@Composable
private fun LeaderboardTab(
    currentUid: String,
    soloPage: PaginatedUiState<LeaderboardEntry>,
    mpPage: PaginatedUiState<LeaderboardEntry>,
    onLoadMoreSolo: () -> Unit,
    onLoadMoreMp: () -> Unit
) {
    var modeTab by rememberSaveable { mutableIntStateOf(0) }
    val activePage = if (modeTab == 0) soloPage else mpPage
    val isSolo = modeTab == 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Papan Peringkat", style = MaterialTheme.typography.titleLarge, color = InkPrimary, fontWeight = FontWeight.Black)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OrangeGradientButton(
                    text = "Adventur",
                    onClick = { modeTab = 0 },
                    enabled = true,
                    height = 40.dp,
                    modifier = Modifier.width(118.dp).graphicsLayer { alpha = if (isSolo) 1f else 0.5f }.testTag("lb_tab_solo")
                )
                OrangeGradientButton(
                    text = "Multiplayer",
                    onClick = { modeTab = 1 },
                    enabled = true,
                    height = 40.dp,
                    modifier = Modifier.width(126.dp).graphicsLayer { alpha = if (!isSolo) 1f else 0.5f }.testTag("lb_tab_multiplayer")
                )
            }
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when {
                activePage.isLoading && activePage.items.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = GameOrangeBright)
                    }
                }
                activePage.items.isEmpty() -> {
                    Surface(shape = RoundedCornerShape(18.dp), color = CardWhite, border = BorderStroke(1.dp, CardStroke), modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Belum ada skor tercatat. Tautkan akun Google dan mainkan arena untuk masuk peringkat!",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(24.dp)
                        )
                    }
                }
                else -> {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 12.dp)) {
                        itemsIndexed(activePage.items, key = { _, e -> e.userId }) { idx, entry ->
                            val isMe = entry.userId == currentUid
                            val pts = if (isSolo) entry.soloPoints else entry.multiplayerPoints
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isMe) GameOrangeSoft else CardWhite,
                                border = BorderStroke(1.dp, if (isMe) GameOrangeBright else CardStroke),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text("#${idx + 1}", style = MaterialTheme.typography.titleSmall, color = if (idx < 3) GameGoldBright else InkMuted, fontWeight = FontWeight.Black, modifier = Modifier.width(34.dp))
                                    AvatarBadge(name = entry.displayName, photoUrl = entry.photoUrl, size = 36.dp)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(entry.displayName.ifBlank { "Petualang" }, style = MaterialTheme.typography.bodyMedium, color = InkPrimary, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("Stage ${entry.bestStage}/500 • ID ${entry.playerId}", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                                    }
                                    Text("$pts Point", style = MaterialTheme.typography.titleSmall, color = GameGoldBright, fontWeight = FontWeight.Black)
                                }
                            }
                        }
                        if (activePage.hasMore) {
                            item {
                                OrangeGradientButton(
                                    text = if (activePage.isLoadingMore) "Memuat..." else "Muat Lebih Banyak",
                                    onClick = { if (isSolo) onLoadMoreSolo() else onLoadMoreMp() },
                                    height = 42.dp,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class FriendPopupInfo(
    val name: String,
    val photoUrl: String,
    val playerId: String,
    val level: Int,
    val tierName: String,
    val soloPoints: Long,
    val mpWins: Long
)

@Composable
private fun FriendQuickPopupCard(
    info: FriendPopupInfo,
    onOpenFriendsTab: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = CardWhite.copy(alpha = 0.98f),
            border = BorderStroke(1.2.dp, GameGoldBright.copy(alpha = 0.65f)),
            shadowElevation = 18.dp,
            modifier = Modifier
                .widthIn(min = 240.dp, max = 300.dp)
                .testTag("friend_quick_popup")
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Profil Teman",
                        style = MaterialTheme.typography.labelLarge,
                        color = GameGoldBright,
                        fontWeight = FontWeight.Black
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(30.dp)) {
                        Icon(Icons.Filled.Close, contentDescription = "Tutup", tint = InkSecondary, modifier = Modifier.size(16.dp))
                    }
                }

                AvatarBadge(
                    name = info.name,
                    photoUrl = info.photoUrl,
                    size = 64.dp,
                    ringColor = GameGoldBright
                )

                Text(
                    text = info.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Surface(
                    shape = RoundedCornerShape(50),
                    color = GameGoldSoft,
                    border = BorderStroke(1.dp, GameGoldBright.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        LevelTierEmblem(level = info.level, size = 20.dp, animated = true, showLevelTag = false)
                        Text(
                            text = "Lv.${info.level} • ${info.tierName}",
                            fontSize = 10.5.sp,
                            color = GameGoldBright,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                if (info.playerId.isNotBlank()) {
                    Text(
                        text = "ID: ${info.playerId}",
                        fontSize = 10.sp,
                        color = InkMuted,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (info.soloPoints > 0L || info.mpWins > 0L) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${info.soloPoints}", style = MaterialTheme.typography.labelLarge, color = InkPrimary, fontWeight = FontWeight.Black)
                            Text("Skor Solo", fontSize = 9.sp, color = InkSecondary)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${info.mpWins}", style = MaterialTheme.typography.labelLarge, color = GameBlue, fontWeight = FontWeight.Black)
                            Text("Menang MP", fontSize = 9.sp, color = InkSecondary)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        color = CardCream,
                        border = BorderStroke(1.dp, CardStroke),
                        modifier = Modifier.weight(1f).height(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("Tutup", style = MaterialTheme.typography.labelMedium, color = InkSecondary, fontWeight = FontWeight.Bold)
                        }
                    }
                    Surface(
                        onClick = onOpenFriendsTab,
                        shape = RoundedCornerShape(12.dp),
                        color = GameOrange,
                        modifier = Modifier.weight(1f).height(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("Lihat Teman", style = MaterialTheme.typography.labelMedium, color = Color.White, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
        }
    }
}
