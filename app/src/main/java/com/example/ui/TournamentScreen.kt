package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.TileMode
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TournamentParticipant
import com.example.data.TournamentPhase
import com.example.data.TournamentRoom
import com.example.data.UserProfile
import com.example.data.WibSchedule
import com.example.ui.theme.CardCream
import com.example.ui.theme.CardStroke
import com.example.ui.theme.CardWhite
import com.example.ui.theme.GameBlue
import com.example.ui.theme.GameBlueLip
import com.example.ui.theme.GameBlueSoft
import com.example.ui.theme.GameGold
import com.example.ui.theme.GameGoldBright
import com.example.ui.theme.GameGoldLip
import com.example.ui.theme.GameGoldSoft
import com.example.ui.theme.GameGreen
import com.example.ui.theme.GameGreenLip
import com.example.ui.theme.GameGreenSoft
import com.example.ui.theme.GameOrangeBright
import com.example.ui.theme.GameOrangeSoft
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import kotlinx.coroutines.delay

/**
 * Simplified 3-Column Landscape Tournament Screen:
 * - Left: Registered Pre-registration Players (+ compact Registrasi / Gabung Turnamen action)
 * - Center: Klasemen (Standings sorted by score)
 * - Right: Compact simplified Reward list
 *
 * Countdown timers and Winners 1-4 bracket are intentionally omitted for a clean, unclipped layout.
 */
@Composable
fun TournamentScreen(
    profile: UserProfile,
    room: TournamentRoom?,
    participants: List<TournamentParticipant>,
    currentLevel: Int = 1,
    currentBorderId: String? = null,
    isRoomCreated: Boolean = false,
    isLocalReady: Boolean = false,
    onCreateRoom: () -> Unit = {},
    onLeaveRoom: () -> Unit = {},
    onPressStartReady: () -> Unit = {},
    onRegister: () -> Unit,
    onEnterArena: () -> Unit,
    onClaimReward: (Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler {
        if (isRoomCreated) onLeaveRoom() else onBack()
    }

    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val info = remember(nowMs / 60_000L) { WibSchedule.currentInfo(nowMs) }
    val countdown = remember(nowMs / 1000L) { WibSchedule.countdownInfo(nowMs) }
    val isLive = info.phase == TournamentPhase.LIVE_WEDNESDAY
    val isRegOpen = info.phase == TournamentPhase.REGISTRATION_OPEN
    val myParticipant = participants.firstOrNull { it.userId == profile.userId }
    val myRank = participants.indexOfFirst { it.userId == profile.userId } + 1
    val hasMinPlayers = participants.size >= 4
    val readyUidsSet = remember(room?.readyUids, participants, isLocalReady, profile.userId) {
        buildSet {
            addAll(room?.readyUids.orEmpty())
            participants.filter { it.isReady }.forEach { add(it.userId) }
            if (isLocalReady) add(profile.userId)
        }
    }
    val readyCount = participants.count { it.userId in readyUidsSet }
    val standings = remember(participants) {
        participants.sortedWith(compareByDescending<TournamentParticipant> { it.score }.thenBy { it.displayName })
    }

    // Continuous seamless left-to-right ambient sheen (zero blank pause!)
    val inf = rememberInfiniteTransition(label = "tournament_slow_sweep")
    val sweepX by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(4800, easing = LinearEasing), RepeatMode.Restart),
        label = "tournament_sweep_x"
    )

    LobbyArenaBackdrop {
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val offset = w * sweepX
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            GameGoldBright.copy(alpha = 0.085f),
                            Color.White.copy(alpha = 0.065f),
                            Color.Transparent
                        ),
                        start = Offset(offset, 0f),
                        end = Offset(offset + w, 0f),
                        tileMode = TileMode.Repeated
                    )
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 10.dp, vertical = 2.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Compact Top Bar (NO countdown timer!)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(
                        onClick = { if (isRoomCreated) onLeaveRoom() else onBack() },
                        modifier = Modifier.testTag("tournament_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = Color.White)
                    }
                    Text(
                        text = when {
                            isLive -> "Turnamen Dimulai"
                            isRegOpen -> "Praregistrasi"
                            else -> "Turnamen Mingguan"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = when {
                            isLive -> GameGreen
                            isRegOpen -> GameGoldBright
                            else -> Color(0xCC12284E)
                        },
                        border = BorderStroke(1.dp, if (isRegOpen) Color.White.copy(alpha = 0.5f) else GameGoldBright.copy(alpha = 0.65f))
                    ) {
                        Text(
                            text = when {
                                isLive -> "LIVE • Rabu"
                                isRegOpen -> "Tutup: ${countdown.formatted}"
                                else -> "Mulai: ${countdown.formatted}"
                            },
                            fontSize = 10.5.sp,
                            color = if (isRegOpen) Color(0xFF1A0909) else Color.White,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 4.dp)
                        )
                    }
                }

                if (isLive && isRoomCreated) {
                    // Iconic 5-banner vertical gold shield MOBA lobby (NO dividers, NO reward clutter!)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color(0x660B1A36),
                                border = BorderStroke(1.dp, GameGoldBright.copy(alpha = 0.7f))
                            ) {
                                Text(
                                    text = "Pemain: ${participants.size}",
                                    fontSize = 10.sp,
                                    color = Color(0xFFFFE599),
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color(0x660B1A36),
                                border = BorderStroke(1.dp, GameBlue.copy(alpha = 0.75f))
                            ) {
                                Text(
                                    text = "Siap: $readyCount/${participants.size}",
                                    fontSize = 10.sp,
                                    color = Color(0xFFBAE6FD),
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                        }

                        // Up to 5 vertical gold banners side-by-side (scrollable if more join!)
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (participants.isEmpty()) {
                                item {
                                    RoomPlayerCard(
                                        name = profile.displayName.ifBlank { "Kamu" },
                                        photoUrl = profile.photoUrl,
                                        level = currentLevel,
                                        statusBadge = if (isLocalReady) "SIAP" else "MENUNGGU",
                                        accentColor = GameGoldBright,
                                        borderStyleId = currentBorderId
                                    )
                                }
                            } else {
                                items(participants, key = { it.userId }) { p ->
                                    val isMe = p.userId == profile.userId
                                    val isReady = p.userId in readyUidsSet
                                    val estLevel = if (isMe) currentLevel else ((p.score / 100L).toInt() + 1).coerceIn(1, 120)
                                    RoomPlayerCard(
                                        name = if (isMe) "${p.displayName} (Kamu)" else p.displayName,
                                        photoUrl = p.photoUrl,
                                        level = estLevel,
                                        statusBadge = if (isReady) "SIAP" else "MENUNGGU",
                                        accentColor = if (isReady) GameGreen else GameGoldBright,
                                        borderStyleId = if (isMe) currentBorderId else null
                                    )
                                }
                            }
                        }

                        if (!hasMinPlayers) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color(0xAA3B1A08),
                                border = BorderStroke(1.dp, GameGoldBright.copy(alpha = 0.7f))
                            ) {
                                Text(
                                    text = "Menunggu minimal 4 pemain (${participants.size}/4)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFFFFE599),
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                                )
                            }
                        } else {
                            LobbyDiamondStartButton(
                                text = if (isLocalReady) "Siap! Menunggu..." else "Mulai Game",
                                onClick = onPressStartReady,
                                accentReady = isLocalReady,
                                modifier = Modifier.testTag("tournament_room_start_button")
                            )
                        }
                    }
                } else {
                    // SIMPLIFIED 3-COLUMN LAYOUT:
                    // LEFT: Pemain Terdaftar (Praregistrasi) | CENTER: Klasemen | RIGHT: Reward (Compact)
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(bottom = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // LEFT COLUMN: Pemain Terdaftar (Praregistrasi) + Action Button
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = CardWhite,
                            border = BorderStroke(1.dp, GameGold.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(Icons.Filled.Groups, null, tint = GameGoldBright, modifier = Modifier.size(16.dp))
                                        Text(
                                            text = "Praregistrasi",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = InkPrimary,
                                            fontWeight = FontWeight.Black,
                                            maxLines = 1
                                        )
                                    }
                                    Surface(shape = RoundedCornerShape(50), color = GameGoldSoft) {
                                        Text(
                                            text = "${participants.size}",
                                            fontSize = 9.5.sp,
                                            color = GameGoldBright,
                                            fontWeight = FontWeight.Black,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.5.dp)
                                        )
                                    }
                                }

                                // Primary Compact Action Button (Registrasi / Gabung Turnamen)
                                if (isRegOpen) {
                                    Surface(
                                        onClick = onRegister,
                                        shape = RoundedCornerShape(10.dp),
                                        color = GameGoldBright,
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                                        modifier = Modifier
                                            .height(38.dp)
                                            .testTag("register_tournament_button")
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 16.dp)
                                        ) {
                                            Text(
                                                text = "Registrasi",
                                                fontSize = 11.5.sp,
                                                color = Color(0xFF1A0909),
                                                fontWeight = FontWeight.Black,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                } else if (isLive) {
                                    OrangeGradientButton(
                                        text = "Gabung Turnamen",
                                        onClick = onCreateRoom,
                                        icon = Icons.Filled.PlayArrow,
                                        height = 38.dp,
                                        cornerRadius = 10.dp,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("create_tournament_room_button")
                                    )
                                }

                                if (participants.isEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxWidth(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Belum ada pemain terdaftar.",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = InkMuted
                                        )
                                    }
                                } else {
                                    LazyColumn(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        items(participants, key = { "reg_${it.userId}" }) { p ->
                                            val isMe = p.userId == profile.userId
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = if (isMe) GameBlueSoft else CardCream,
                                                border = BorderStroke(1.dp, if (isMe) GameBlue else CardStroke),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 8.dp, vertical = 5.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                                                ) {
                                                    AvatarBadge(p.displayName, p.photoUrl, size = 26.dp)
                                                    Text(
                                                        text = if (isMe) "${p.displayName} (Kamu)" else p.displayName,
                                                        fontSize = 11.sp,
                                                        color = InkPrimary,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // CENTER COLUMN: Klasemen (Standings)
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = CardWhite,
                            border = BorderStroke(1.dp, GameBlue.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .weight(1.12f)
                                .fillMaxHeight()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Filled.Leaderboard, null, tint = GameBlue, modifier = Modifier.size(16.dp))
                                    Text(
                                        text = "Klasemen",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = InkPrimary,
                                        fontWeight = FontWeight.Black,
                                        maxLines = 1
                                    )
                                }

                                if (myParticipant?.finished == true && myRank in 1..10 && !myParticipant.rewardClaimed) {
                                    ArcadeButton(
                                        text = "KLAIM REWARD #$myRank",
                                        onClick = { onClaimReward(myRank) },
                                        containerColor = GameGold,
                                        lipColor = GameGoldLip,
                                        icon = Icons.Filled.EmojiEvents,
                                        height = 38.dp,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                if (standings.isEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxWidth(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Belum ada klasemen.",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = InkMuted
                                        )
                                    }
                                } else {
                                    LazyColumn(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        itemsIndexed(standings, key = { _, p -> "rank_${p.userId}" }) { idx, p ->
                                            val rank = idx + 1
                                            val isMe = p.userId == profile.userId
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = if (isMe) GameBlueSoft else CardCream,
                                                border = BorderStroke(
                                                    1.dp,
                                                    when {
                                                        isMe -> GameBlue
                                                        rank == 1 -> GameGoldBright.copy(alpha = 0.7f)
                                                        else -> CardStroke
                                                    }
                                                ),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 8.dp, vertical = 5.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                                                ) {
                                                    Surface(
                                                        shape = CircleShape,
                                                        color = if (rank <= 3) GameGold else GameBlue,
                                                        modifier = Modifier.size(22.dp)
                                                    ) {
                                                        Box(contentAlignment = Alignment.Center) {
                                                            Text(
                                                                text = "$rank",
                                                                fontSize = 10.sp,
                                                                color = if (rank <= 3) Color(0xFF1A0909) else Color.White,
                                                                fontWeight = FontWeight.Black
                                                            )
                                                        }
                                                    }
                                                    AvatarBadge(p.displayName, p.photoUrl, size = 26.dp)
                                                    Text(
                                                        text = if (isMe) "${p.displayName} (Kamu)" else p.displayName,
                                                        fontSize = 11.sp,
                                                        color = InkPrimary,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    Text(
                                                        text = "${p.score} Point",
                                                        fontSize = 10.sp,
                                                        color = GameGreenLip,
                                                        fontWeight = FontWeight.Black,
                                                        maxLines = 1
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // RIGHT COLUMN: Neatly Aligned & Slightly Larger Reward Table (Gold clearly separated from Diamond!)
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = CardWhite,
                            border = BorderStroke(1.dp, GameGoldBright.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .weight(1.02f)
                                .fillMaxHeight()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(Icons.Filled.EmojiEvents, null, tint = GameGoldBright, modifier = Modifier.size(17.dp))
                                        Text(
                                            text = "Reward",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = InkPrimary,
                                            fontWeight = FontWeight.Black
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Text("Gold", fontSize = 9.sp, color = GameGoldBright, fontWeight = FontWeight.Bold)
                                        Text("Dia", fontSize = 9.sp, color = Color(0xFF93C5FD), fontWeight = FontWeight.Bold)
                                    }
                                }
                                CompactRewardRow("TOP 1", "500.000", "1000", GameGoldSoft, GameGoldBright)
                                CompactRewardRow("TOP 2", "300.000", "500", CardCream, InkPrimary)
                                CompactRewardRow("TOP 3", "250.000", "300", GameOrangeSoft, GameOrangeBright)
                                CompactRewardRow("TOP 4", "150.000", "100", GameBlueSoft, GameBlueLip)
                                CompactRewardRow("5–50", "100.000", "50", CardCream, InkSecondary)
                                CompactRewardRow("51–100", "50.000", "10", GameGreenSoft, GameGreenLip)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactRewardRow(
    label: String,
    goldText: String,
    diamondText: String,
    bg: Color,
    fg: Color
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = bg,
        border = BorderStroke(0.7.dp, CardStroke),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontSize = 10.5.sp,
                color = fg,
                fontWeight = FontWeight.Black,
                maxLines = 1,
                modifier = Modifier.weight(0.8f)
            )
            // Aligned Gold Column (clearly separated from Diamond!)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier.weight(1.1f)
            ) {
                Icon(Icons.Filled.MonetizationOn, contentDescription = "Gold", tint = GameGoldBright, modifier = Modifier.size(13.dp))
                Text(
                    text = goldText,
                    fontSize = 10.5.sp,
                    color = GameGoldBright,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
            }
            // Aligned Diamond Column
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier.weight(0.8f)
            ) {
                Icon(Icons.Filled.Diamond, contentDescription = "Diamond", tint = GameBlue, modifier = Modifier.size(13.dp))
                Text(
                    text = diamondText,
                    fontSize = 10.5.sp,
                    color = Color(0xFF93C5FD),
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
            }
        }
    }
}
