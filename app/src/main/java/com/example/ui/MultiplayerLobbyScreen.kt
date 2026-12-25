package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.FriendshipRecord
import com.example.data.GameRoom
import com.example.data.UiState
import com.example.ui.theme.CardBlueTint
import com.example.ui.theme.CardCream
import com.example.ui.theme.CardStroke
import com.example.ui.theme.CardWhite
import com.example.ui.theme.GameBlue
import com.example.ui.theme.GameBlueLip
import com.example.ui.theme.GameGoldBright
import com.example.ui.theme.GameGreen
import com.example.ui.theme.GameGreenLip
import com.example.ui.theme.GameGreenSoft
import com.example.ui.theme.GameOrange
import com.example.ui.theme.GameOrangeBright
import com.example.ui.theme.GameRed
import com.example.ui.theme.GameRedLip
import com.example.ui.theme.GameRedSoft
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import kotlinx.coroutines.delay

/**
 * Atmospheric royal-sapphire / twilight-sky lobby backdrop inspired by classic MOBA squad lobbies
 * so the golden vertical shield banners stand out crisply.
 */
@Composable
fun LobbyArenaBackdrop(content: @Composable BoxScope.() -> Unit) {
    val inf = rememberInfiniteTransition(label = "lobby_bg_motion")
    val drift by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
        label = "lobby_drift"
    )
    val pulsePhase by inf.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2.0).toFloat(),
        animationSpec = infiniteRepeatable(tween(6800, easing = LinearEasing), RepeatMode.Restart),
        label = "lobby_pulse_phase"
    )
    val swayPhase by inf.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2.0).toFloat(),
        animationSpec = infiniteRepeatable(tween(11600, easing = LinearEasing), RepeatMode.Restart),
        label = "lobby_sway_phase"
    )
    val pulse = 0.72f + 0.28f * ((kotlin.math.sin(pulsePhase) + 1f) * 0.5f)
    val sway = kotlin.math.sin(swayPhase)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF153B82),
                        Color(0xFF1E56A8),
                        Color(0xFF2874C8),
                        Color(0xFF3E6799),
                        Color(0xFF243554)
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Shifting overhead aurora spotlight glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x668ED0FF).copy(alpha = 0.42f * pulse), Color.Transparent),
                    center = Offset(w * (0.5f + sway * 0.14f), h * 0.28f),
                    radius = w * 0.62f
                ),
                radius = w * 0.62f,
                center = Offset(w * (0.5f + sway * 0.14f), h * 0.28f)
            )

            // Sweeping diagonal light shafts across the royal sky
            val rayAngle = -18f + sway * 10f
            rotate(rayAngle, pivot = Offset(w * 0.5f, -h * 0.15f)) {
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.Transparent, Color(0x18FFFFFF), Color(0x28FFF3C4), Color.Transparent),
                        startX = w * 0.18f,
                        endX = w * 0.42f
                    ),
                    topLeft = Offset(w * 0.18f, -h * 0.2f),
                    size = Size(w * 0.24f, h * 1.45f)
                )
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.Transparent, Color(0x1593C5FD), Color.Transparent),
                        startX = w * 0.56f,
                        endX = w * 0.78f
                    ),
                    topLeft = Offset(w * 0.56f, -h * 0.2f),
                    size = Size(w * 0.22f, h * 1.45f)
                )
            }

            // Subtle breathing warm golden horizon sheen
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color(0x30FFD87A).copy(alpha = 0.22f * pulse),
                        Color(0x2268B5FF)
                    ),
                    startY = h * 0.58f,
                    endY = h
                )
            )

            // Drifting translucent glowing orbs/bokeh moving gently upward
            val orbs = listOf(
                Triple(0.12f, 0.032f, Color(0x26FFFFFF)),
                Triple(0.28f, 0.020f, Color(0x2AFDE68A)),
                Triple(0.46f, 0.026f, Color(0x2293C5FD)),
                Triple(0.65f, 0.018f, Color(0x2CFFF3C4)),
                Triple(0.82f, 0.036f, Color(0x20B8E2FF)),
                Triple(0.92f, 0.022f, Color(0x26FDE68A)),
                Triple(0.20f, 0.015f, Color(0x24FFFFFF)),
                Triple(0.74f, 0.024f, Color(0x22FFFFFF))
            )
            orbs.forEachIndexed { idx, (bx, radFrac, color) ->
                val phase = (drift + idx * 0.137f) % 1f
                val ox = w * (bx + kotlin.math.sin((phase + idx) * Math.PI * 2.0).toFloat() * 0.035f)
                val oy = h * (1.08f - phase * 1.18f)
                drawCircle(
                    color = color,
                    radius = w * radFrac,
                    center = Offset(ox, oy)
                )
            }
        }
        content()
    }
}

private fun shieldBannerPath(w: Float, h: Float): Path {
    val bevel = minOf(w, h) * 0.06f
    val tipStartY = h * 0.86f
    return Path().apply {
        moveTo(bevel, 0f)
        lineTo(w - bevel, 0f)
        lineTo(w, bevel)
        lineTo(w, tipStartY)
        lineTo(w * 0.5f, h)
        lineTo(0f, tipStartY)
        lineTo(0f, bevel)
        close()
    }
}

private fun diamondButtonPath(w: Float, h: Float): Path {
    val tip = h * 0.48f
    return Path().apply {
        moveTo(tip, 0f)
        lineTo(w - tip, 0f)
        lineTo(w, h * 0.5f)
        lineTo(w - tip, h)
        lineTo(tip, h)
        lineTo(0f, h * 0.5f)
        close()
    }
}

/**
 * MOBA-style Vertical Shield Banner shared across Multi Player Room & Live Tournament Lobby:
 * - Level < 10: Default gold-trimmed metallic shield banner.
 * - Level 10..19: Uploaded purple-pink gradient banner (NO effects).
 * - Level >= 20: Uploaded rainbow crystal shield banner (tasteful luxury aura & gentle shimmer).
 * Layout: Status Pill -> Actual Player Profile Photo -> Clean Borderless Name -> Tier Emblem -> Enlarged Star -> Level Number below star.
 */
@Composable
fun RoomPlayerCard(
    name: String,
    photoUrl: String?,
    level: Int,
    statusBadge: String? = null,
    accentColor: Color = GameGoldBright,
    borderStyleId: String? = null,
    onRemove: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val tierMeta = remember(level) { tierFamilyForLevel(level) }
    val isReady = statusBadge.equals("SIAP", ignoreCase = true)
    val isLv20Plus = level >= 20
    val isLv10To19 = level in 10..19

    // Tasteful subtle luxury animation strictly for Level 20+ Rainbow banner (NO effects on Lv 10–19!)
    val lv20Pulse: Float
    val lv20Sweep: Float
    val lv20Twinkle: Float
    if (isLv20Plus) {
        val inf = rememberInfiniteTransition(label = "lv20_banner_luxury")
        val lv20PulsePhase = inf.animateFloat(
            initialValue = 0f,
            targetValue = (Math.PI * 2.0).toFloat(),
            animationSpec = infiniteRepeatable(tween(4800, easing = LinearEasing), RepeatMode.Restart),
            label = "lv20_pulse_phase"
        ).value
        lv20Pulse = 0.62f + 0.38f * ((kotlin.math.sin(lv20PulsePhase) + 1f) * 0.5f)
        lv20Sweep = inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(3600, easing = LinearEasing), RepeatMode.Restart),
            label = "lv20_sweep"
        ).value
        lv20Twinkle = inf.animateFloat(
            initialValue = 0f,
            targetValue = (Math.PI * 2.0).toFloat(),
            animationSpec = infiniteRepeatable(tween(3000, easing = LinearEasing), RepeatMode.Restart),
            label = "lv20_twinkle"
        ).value
    } else {
        lv20Pulse = 0f
        lv20Sweep = 0f
        lv20Twinkle = 0f
    }

    Box(
        modifier = modifier
            .height(244.dp)
            .widthIn(min = 104.dp, max = 128.dp)
    ) {
        // LEVEL-BASED BANNER BACKGROUND
        when {
            isLv20Plus -> {
                // Soft refined iridescent ambient glow strictly behind edges (luxury, not excessive!)
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width * 0.5f
                    val cy = size.height * 0.48f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF38BDF8).copy(alpha = 0.24f * lv20Pulse),
                                Color(0xFFA855F7).copy(alpha = 0.16f * lv20Pulse),
                                Color.Transparent
                            ),
                            center = Offset(cx, cy),
                            radius = size.maxDimension * 0.56f
                        ),
                        radius = size.maxDimension * 0.56f,
                        center = Offset(cx, cy)
                    )
                }

                Image(
                    painter = painterResource(id = R.drawable.lobby_banner_lv20),
                    contentDescription = null,
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier.fillMaxSize()
                )

                // Delicate gliding pearlescent sheen & subtle corner starlight (clean & classy)
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 6.dp, vertical = 12.dp)
                ) {
                    val w = size.width
                    val h = size.height
                    val sy = h * lv20Sweep
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.085f),
                                Color(0xFFA5F3FC).copy(alpha = 0.06f),
                                Color.Transparent
                            ),
                            startY = sy,
                            endY = sy + h,
                            tileMode = TileMode.Repeated
                        )
                    )
                    val sparks = listOf(
                        Triple(0.18f, 0.14f, 0.0f),
                        Triple(0.84f, 0.24f, 2.1f),
                        Triple(0.20f, 0.72f, 3.8f),
                        Triple(0.80f, 0.78f, 5.2f)
                    )
                    sparks.forEach { (fx, fy, ph) ->
                        val t = ((kotlin.math.sin(lv20Twinkle + ph) + 1f) * 0.5f).coerceIn(0f, 1f)
                        val alpha = 0.15f + t * 0.72f
                        val cx = w * fx
                        val cy = h * fy
                        val arm = 3.2.dp.toPx() * (0.5f + t * 0.6f)
                        drawLine(Color.White.copy(alpha = alpha), Offset(cx - arm, cy), Offset(cx + arm, cy), strokeWidth = 0.9.dp.toPx(), cap = StrokeCap.Round)
                        drawLine(Color.White.copy(alpha = alpha), Offset(cx, cy - arm), Offset(cx, cy + arm), strokeWidth = 0.9.dp.toPx(), cap = StrokeCap.Round)
                    }
                }
            }
            isLv10To19 -> {
                // Uploaded Purple-Pink gradient banner (NO effects as requested!)
                Image(
                    painter = painterResource(id = R.drawable.lobby_banner_lv10),
                    contentDescription = null,
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier.fillMaxSize()
                )
            }
            else -> {
                // Default metallic pennant banner body + multi-layered gold bevel frame
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val path = shieldBannerPath(w, h)

                    drawPath(path = path, color = Color(0x55000000))
                    drawPath(
                        path = path,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF47371D),
                                Color(0xFF1A2A4A),
                                Color(0xFF14213B),
                                Color(0xFF5D4620),
                                Color(0xFF8C6B28)
                            )
                        )
                    )
                    drawPath(
                        path = path,
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0x36FFFFFF), Color.Transparent, Color(0x28FFD54F)),
                            start = Offset(0f, 0f),
                            end = Offset(w, h)
                        )
                    )
                    val inset = 4.dp.toPx()
                    val innerPath = Path().apply {
                        val iw = w - inset * 2
                        val ih = h - inset * 2
                        val bevel = minOf(iw, ih) * 0.05f
                        val tipY = inset + ih * 0.86f
                        moveTo(inset + bevel, inset)
                        lineTo(inset + iw - bevel, inset)
                        lineTo(inset + iw, inset + bevel)
                        lineTo(inset + iw, tipY)
                        lineTo(w * 0.5f, h - inset)
                        lineTo(inset, tipY)
                        lineTo(inset, inset + bevel)
                        close()
                    }
                    drawPath(
                        path = innerPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0x66FFEAA7), Color(0x22FFFFFF), Color(0x88E5B342))
                        ),
                        style = Stroke(width = 1.dp.toPx())
                    )
                    drawPath(
                        path = path,
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFFFFF3C4), Color(0xFFD69F34), Color(0xFF8A5D14), Color(0xFFFFE082))
                        ),
                        style = Stroke(width = 2.4.dp.toPx(), join = StrokeJoin.Miter)
                    )
                    drawLine(
                        brush = Brush.horizontalGradient(
                            listOf(Color.Transparent, Color(0xFFFFF9DB), Color.Transparent)
                        ),
                        start = Offset(w * 0.14f, 1.8.dp.toPx()),
                        end = Offset(w * 0.86f, 1.8.dp.toPx()),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }
        }

        // Optional remove "X" button anchored cleanly at top-right inside banner
        if (onRemove != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 8.dp, end = 8.dp)
                    .minimumInteractiveComponentSize()
                    .size(22.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xFFC62828))
                    .border(1.dp, Color(0xFFFFCDD2), RoundedCornerShape(4.dp))
                    .clickable { onRemove() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Hapus",
                    tint = Color.White,
                    modifier = Modifier.size(13.dp)
                )
            }
        }

        // Banner Content Stack: Status Pill -> Actual Player Profile Photo -> Borderless Name -> Tier Emblem -> Star -> Level Number
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = if (isLv20Plus) 26.dp else if (isLv10To19) 18.dp else 12.dp,
                    bottom = if (isLv20Plus || isLv10To19) 34.dp else 30.dp,
                    start = 8.dp,
                    end = 8.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top slim status pill (shown only when a badge is explicitly provided; PEMAIN 1 removed)
            if (!statusBadge.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = if (isReady) Color(0xFF1F9D55) else Color(0xFF0F2447).copy(alpha = 0.86f),
                    border = BorderStroke(0.7.dp, if (isReady) Color(0xFF86EFAC) else accentColor.copy(alpha = 0.72f))
                ) {
                    Text(
                        text = statusBadge,
                        fontSize = 8.sp,
                        color = if (isReady) Color.White else Color(0xFFFFE599),
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Player's actual profile photo (clean circular badge showing photoUrl + equipped border)
            AvatarBadge(
                name = name,
                photoUrl = photoUrl,
                size = 54.dp,
                ringColor = if (isLv20Plus) Color(0xFF67E8F9) else accentColor,
                bgColor = GameOrange,
                borderStyleId = borderStyleId
            )

            // Clean borderless player name (name column box removed completely!)
            Text(
                text = name.ifBlank { "Pemain" },
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.5.sp,
                    shadow = androidx.compose.ui.graphics.Shadow(
                        color = Color(0xCC000000),
                        offset = Offset(0f, 1.5f),
                        blurRadius = 4f
                    )
                ),
                color = Color.White,
                fontWeight = FontWeight.Black,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            // Uploaded Tier Emblem -> Enlarged Star -> Level Number squarely below star
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                LevelTierEmblem(
                    level = level.coerceIn(1, 120),
                    size = 44.dp,
                    animated = true,
                    showLevelTag = false
                )
                Text(
                    text = "★",
                    style = androidx.compose.ui.text.TextStyle(
                        fontSize = 17.sp,
                        lineHeight = 16.sp,
                        color = tierMeta.rim,
                        fontWeight = FontWeight.Black,
                        platformStyle = androidx.compose.ui.text.PlatformTextStyle(includeFontPadding = false),
                        shadow = androidx.compose.ui.graphics.Shadow(
                            color = Color(0xAA000000),
                            offset = Offset(0f, 1f),
                            blurRadius = 3f
                        )
                    )
                )
                Text(
                    text = "$level",
                    style = androidx.compose.ui.text.TextStyle(
                        fontSize = 12.sp,
                        lineHeight = 13.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        platformStyle = androidx.compose.ui.text.PlatformTextStyle(includeFontPadding = false),
                        shadow = androidx.compose.ui.graphics.Shadow(
                            color = Color(0xCC000000),
                            offset = Offset(0f, 1f),
                            blurRadius = 3f
                        )
                    ),
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Aesthetic empty invite banner slot for Multi Player matching the slightly taller shield shape:
 * pure clean glowing "+" icon ONLY (NO "+1" text, NO divider/border clutter).
 */
@Composable
fun LobbyEmptyPlusBanner(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(244.dp)
            .widthIn(min = 104.dp, max = 128.dp)
            .clickable(onClick = onClick)
            .testTag("mp_invite_plus_slot"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val path = shieldBannerPath(w, h)
            drawPath(
                path = path,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0x66122449),
                        Color(0x4D0D1D3B),
                        Color(0x552E2A1E)
                    )
                )
            )
            drawPath(
                path = path,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xAAFFE599), Color(0x66C7932F), Color(0x99FFE082))
                ),
                style = Stroke(width = 1.6.dp.toPx(), join = StrokeJoin.Miter)
            )
        }
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(Color(0x66FFE082), Color(0x18FFFFFF))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = "Undang Teman",
                tint = Color(0xFFFFF3C4),
                modifier = Modifier.size(34.dp)
            )
        }
    }
}

/**
 * Iconic diamond-pointed golden "Mulai Game" button matching the uploaded MOBA lobby reference.
 */
@Composable
fun LobbyDiamondStartButton(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    accentReady: Boolean = false,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(44.dp)
            .widthIn(min = 196.dp, max = 260.dp)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val path = diamondButtonPath(w, h)
            // Outer luminous rim glow
            drawPath(
                path = path,
                color = if (accentReady) Color(0x664ADE80) else Color(0x667CC4FF),
                style = Stroke(width = 6.dp.toPx(), join = StrokeJoin.Miter)
            )
            // Cream-to-warm-gold gradient body
            drawPath(
                path = path,
                brush = if (accentReady) {
                    Brush.verticalGradient(listOf(Color(0xFFEAFCEB), Color(0xFF9DE6A8), Color(0xFF5DC472)))
                } else {
                    Brush.verticalGradient(listOf(Color(0xFFFFFBE6), Color(0xFFF6D97C), Color(0xFFE5B33C)))
                }
            )
            // Crisp dark-gold outer bevel border
            drawPath(
                path = path,
                brush = Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFD6A030), Color(0xFF8C6214))),
                style = Stroke(width = 2.dp.toPx(), join = StrokeJoin.Miter)
            )
        }
        Text(
            text = text,
            fontSize = 14.sp,
            color = Color(0xFF1F1606),
            fontWeight = FontWeight.Black,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 26.dp)
        )
    }
}

/**
 * Multi Player Lobby:
 * - Player enters the Room DIRECTLY (no "Buat Room" pre-screen).
 * - Displays player cards (Photo -> Name -> Tier emblem -> Level number) + "+1" slot on the right
 *   to invite an accepted friend as teammate (or play solo by pressing "Mulai").
 * - Search/matchmaking mode features an upgraded luxury neon radar with NO descriptive paragraph below.
 * - Match-found dialog runs a 30-second countdown; "Batal" returns directly back to the Room.
 */
@Composable
fun MultiplayerLobbyScreen(
    waitingRoomsState: UiState<List<GameRoom>>,
    activeRoom: GameRoom?,
    currentUid: String,
    currentDisplayName: String,
    currentPhotoUrl: String,
    currentLevel: Int = 1,
    currentBorderId: String? = null,
    friendshipsState: UiState<List<FriendshipRecord>>,
    isRoomCreated: Boolean,
    invitedTeammate: EduViewModel.MpTeammateInvite?,
    roomBusy: Boolean,
    roomError: String?,
    pendingReadyMatch: EduViewModel.PendingMpReadyMatch? = null,
    onCreateRoom: () -> Unit = {},
    onLeaveRoom: () -> Unit = {},
    onInviteFriend: (EduViewModel.MpTeammateInvite) -> Unit,
    onClearTeammate: () -> Unit,
    onAcceptReadyMatch: () -> Unit = {},
    onCancelReadyMatch: () -> Unit = {},
    onFindOnlineMatch: () -> Unit,
    onCancelWaitingRoom: () -> Unit,
    onBack: () -> Unit
) {
    var showInviteDialog by remember { mutableStateOf(false) }

    BackHandler {
        when {
            pendingReadyMatch != null -> onCancelReadyMatch()
            showInviteDialog -> showInviteDialog = false
            activeRoom != null && activeRoom.status == "waiting" -> onCancelWaitingRoom()
            else -> onBack()
        }
    }

    // Match Found Dialog (30-second countdown; Batal returns straight to Room!)
    if (pendingReadyMatch != null) {
        var secondsLeft by remember(pendingReadyMatch.room.roomCode) { mutableIntStateOf(30) }
        LaunchedEffect(pendingReadyMatch.room.roomCode) {
            secondsLeft = 30
            while (secondsLeft > 0) {
                delay(1_000L)
                secondsLeft -= 1
            }
            onCancelReadyMatch()
        }

        Dialog(
            onDismissRequest = onCancelReadyMatch,
            properties = DialogProperties(dismissOnBackPress = true, dismissOnClickOutside = false)
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = CardWhite,
                border = BorderStroke(1.8.dp, GameGoldBright),
                shadowElevation = 20.dp,
                modifier = Modifier.widthIn(min = 320.dp, max = 420.dp)
            ) {
                Column(
                    modifier = Modifier
                        .background(Brush.verticalGradient(listOf(Color(0xFF2B0E0D), Color(0xFF180808))))
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(Brush.verticalGradient(listOf(GameGreen, GameGreenLip))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Groups, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
                    }
                    Text(
                        text = "Lawan Ditemukan!",
                        style = MaterialTheme.typography.titleLarge,
                        color = InkPrimary,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "VS ${pendingReadyMatch.opponentName}",
                        style = MaterialTheme.typography.titleMedium,
                        color = GameGoldBright,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (secondsLeft <= 5) GameRedSoft else CardBlueTint,
                        border = BorderStroke(1.dp, if (secondsLeft <= 5) GameRed else GameBlue)
                    ) {
                        Text(
                            text = "Waktu masuk tersisa ${secondsLeft}d",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (secondsLeft <= 5) GameRedLip else GameBlueLip,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            onClick = onCancelReadyMatch,
                            shape = RoundedCornerShape(14.dp),
                            color = GameRedSoft,
                            border = BorderStroke(1.dp, GameRed.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("mp_ready_cancel_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("Batal", style = MaterialTheme.typography.titleSmall, color = GameRedLip, fontWeight = FontWeight.Black)
                            }
                        }
                        Surface(
                            onClick = onAcceptReadyMatch,
                            shape = RoundedCornerShape(14.dp),
                            color = GameGreen,
                            modifier = Modifier
                                .weight(1.3f)
                                .height(48.dp)
                                .testTag("mp_ready_enter_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("Masuk", style = MaterialTheme.typography.titleSmall, color = Color.White, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }
            }
        }
    }

    // Accepted friends list ONLY (cannot invite non-friends into the room)
    val acceptedFriends = remember(friendshipsState, currentUid) {
        (friendshipsState as? UiState.Success)?.data
            ?.filter { it.status == "accepted" }
            ?.map { rec ->
                if (rec.requesterUid == currentUid) {
                    EduViewModel.MpTeammateInvite(
                        uid = rec.targetUid,
                        name = rec.targetName.ifBlank { "Teman" },
                        playerId = rec.targetPlayerId,
                        photoUrl = rec.targetPhotoUrl
                    )
                } else {
                    EduViewModel.MpTeammateInvite(
                        uid = rec.requesterUid,
                        name = rec.requesterName.ifBlank { "Teman" },
                        playerId = rec.requesterPlayerId,
                        photoUrl = rec.requesterPhotoUrl
                    )
                }
            }
            .orEmpty()
    }

    // Friend Picker Dialog triggered by the "+1" slot on the right
    if (showInviteDialog) {
        Dialog(onDismissRequest = { showInviteDialog = false }) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = CardWhite,
                border = BorderStroke(1.2.dp, GameBlue.copy(alpha = 0.6f)),
                shadowElevation = 18.dp,
                modifier = Modifier.widthIn(min = 320.dp, max = 440.dp)
            ) {
                Column(
                    modifier = Modifier
                        .background(Brush.verticalGradient(listOf(Color(0xFF1F1633), Color(0xFF120B1F))))
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.GroupAdd, contentDescription = null, tint = GameGoldBright, modifier = Modifier.size(20.dp))
                            Text(
                                text = "Undang Teman (${acceptedFriends.size})",
                                style = MaterialTheme.typography.titleMedium,
                                color = InkPrimary,
                                fontWeight = FontWeight.Black
                            )
                        }
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(CardCream)
                                .clickable { showInviteDialog = false },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = "Tutup", tint = InkPrimary, modifier = Modifier.size(16.dp))
                        }
                    }

                    if (acceptedFriends.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = CardCream,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Belum ada teman yang terhubung. Tambahkan teman dulu di menu Teman, atau bermain solo.",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.height(220.dp)
                        ) {
                            items(acceptedFriends, key = { it.uid }) { friend ->
                                val isInvited = invitedTeammate?.uid == friend.uid
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isInvited) GameGreenSoft else CardCream,
                                    border = BorderStroke(1.dp, if (isInvited) GameGreen else CardStroke),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        AvatarBadge(friend.name, friend.photoUrl, size = 36.dp)
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = friend.name,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = InkPrimary,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "ID: ${friend.playerId}",
                                                fontSize = 10.sp,
                                                color = InkMuted
                                            )
                                        }
                                        Surface(
                                            onClick = {
                                                if (isInvited) onClearTeammate() else onInviteFriend(friend)
                                                showInviteDialog = false
                                            },
                                            shape = RoundedCornerShape(50),
                                            color = if (isInvited) GameRedSoft else GameBlue,
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("invite_friend_${friend.uid}")
                                        ) {
                                            Text(
                                                text = if (isInvited) "Batal" else "Undang",
                                                fontSize = 10.sp,
                                                color = if (isInvited) GameRedLip else Color.White,
                                                fontWeight = FontWeight.Black,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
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
    }

    LobbyArenaBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top Bar (Clean MOBA header — no dividers!)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 820.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    onClick = {
                        if (activeRoom != null && activeRoom.status == "waiting") onCancelWaitingRoom() else onBack()
                    },
                    shape = CircleShape,
                    color = Color(0x660B1A36),
                    border = BorderStroke(1.dp, Color(0x88FFE082)),
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("lobby_back_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Text(
                    text = if (activeRoom != null && activeRoom.status == "waiting") "PENCARIAN LAWAN" else "MULTI PLAYER",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp,
                    modifier = Modifier.weight(1f)
                )
            }

            if (activeRoom != null && activeRoom.status == "waiting") {
                MatchmakingRadarPanel(
                    roomCode = activeRoom.roomCode,
                    onCancel = onCancelWaitingRoom,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                )
            } else {
                // OPEN MOBA SQUAD LOBBY: Vertical Gold Shield Banners side-by-side (NO dividers, NO "+1" text!)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RoomPlayerCard(
                            name = currentDisplayName.ifBlank { "Kamu" },
                            photoUrl = currentPhotoUrl,
                            level = currentLevel,
                            statusBadge = null,
                            accentColor = GameGoldBright,
                            borderStyleId = currentBorderId
                        )

                        if (invitedTeammate != null) {
                            RoomPlayerCard(
                                name = invitedTeammate.name,
                                photoUrl = invitedTeammate.photoUrl,
                                level = 1,
                                statusBadge = "SIAP",
                                accentColor = GameBlue,
                                onRemove = onClearTeammate
                            )
                        } else {
                            // Clean aesthetic "+" banner slot (NO "+1", NO text label, NO divider!)
                            LobbyEmptyPlusBanner(
                                onClick = { showInviteDialog = true }
                            )
                        }
                    }

                    if (!roomError.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = GameRedSoft,
                            border = BorderStroke(1.dp, GameRed.copy(alpha = 0.55f))
                        ) {
                            Text(
                                text = roomError,
                                style = MaterialTheme.typography.labelSmall,
                                color = GameRedLip,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    }

                    if (roomBusy) {
                        Box(
                            modifier = Modifier.height(44.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = GameGoldBright)
                        }
                    } else {
                        LobbyDiamondStartButton(
                            text = "Mulai Game",
                            onClick = onFindOnlineMatch,
                            modifier = Modifier.testTag("find_online_match_button")
                        )
                    }
                }
            }
        }
    }
}

/**
 * Upgraded luxury neon-crimson/royal-indigo radar matchmaking panel.
 * Clean minimal copy: NO descriptive text beneath "Mencari lawan...".
 */
@Composable
private fun MatchmakingRadarPanel(
    roomCode: String,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val inf = rememberInfiniteTransition(label = "luxury_radar_match")
    val sweepAngle by inf.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing)),
        label = "radar_sweep"
    )
    val wave1 by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2000, easing = LinearEasing)),
        label = "radar_w1"
    )
    val wave2 by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2000, delayMillis = 1000, easing = LinearEasing)),
        label = "radar_w2"
    )
    val pulse by inf.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(tween(950, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "radar_pulse"
    )
    val dotPulse by inf.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(650, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "dot_pulse"
    )

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = Color.Transparent,
            border = BorderStroke(
                1.6.dp,
                Brush.linearGradient(
                    listOf(GameGoldBright.copy(alpha = 0.8f), GameBlue, Color(0xFFEC4899), GameGoldBright)
                )
            ),
            shadowElevation = 18.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color(0xFF281645), Color(0xFF130B24), Color(0xFF0A0614))
                        )
                    )
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Box(
                        modifier = Modifier.size(182.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val center = Offset(size.width / 2f, size.height / 2f)
                            val maxR = size.minDimension * 0.48f

                            // Outer glowing bezel ring
                            drawCircle(
                                brush = Brush.sweepGradient(
                                    listOf(
                                        GameBlue.copy(alpha = 0.8f),
                                        GameGoldBright.copy(alpha = 0.9f),
                                        Color(0xFFEC4899).copy(alpha = 0.7f),
                                        GameBlue.copy(alpha = 0.8f)
                                    )
                                ),
                                radius = maxR,
                                center = center,
                                style = Stroke(width = 2.5.dp.toPx())
                            )

                            // Rotating radar sweep sector
                            rotate(sweepAngle, pivot = center) {
                                drawArc(
                                    brush = Brush.sweepGradient(
                                        colorStops = arrayOf(
                                            0.0f to Color.Transparent,
                                            0.72f to Color.Transparent,
                                            0.90f to GameBlue.copy(alpha = 0.25f),
                                            1.0f to Color(0xFF60A5FA).copy(alpha = 0.65f)
                                        ),
                                        center = center
                                    ),
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = true,
                                    topLeft = Offset(center.x - maxR, center.y - maxR),
                                    size = Size(maxR * 2f, maxR * 2f)
                                )
                            }

                            // Concentric grid rings
                            listOf(0.45f, 0.72f).forEach { factor ->
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.14f),
                                    radius = maxR * factor,
                                    center = center,
                                    style = Stroke(width = 1.dp.toPx())
                                )
                            }

                            // Expanding sonar pulse rings
                            listOf(wave1, wave2).forEach { w ->
                                drawCircle(
                                    color = GameGoldBright.copy(alpha = (1f - w) * 0.55f),
                                    radius = maxR * (0.28f + w * 0.72f),
                                    center = center,
                                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                                )
                            }

                            // Orbiting blips
                            drawCircle(
                                color = Color(0xFF34D399).copy(alpha = dotPulse),
                                radius = 4.dp.toPx(),
                                center = Offset(center.x + maxR * 0.55f, center.y - maxR * 0.35f)
                            )
                            drawCircle(
                                color = GameGoldBright.copy(alpha = 1.15f - dotPulse),
                                radius = 3.5.dp.toPx(),
                                center = Offset(center.x - maxR * 0.48f, center.y + maxR * 0.42f)
                            )

                            // Core glowing emblem disc
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(GameGoldBright, GameOrangeBright, Color(0xFF7C2D12))
                                ),
                                radius = maxR * 0.28f * pulse,
                                center = center
                            )
                        }
                        Icon(
                            imageVector = Icons.Filled.Radar,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(34.dp)
                        )
                    }

                    Text(
                        text = "Mencari lawan...",
                        style = MaterialTheme.typography.headlineSmall,
                        color = InkPrimary,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center
                    )

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = GameBlue.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, GameBlue.copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = "Sesi #$roomCode",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFBFDBFE),
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }

                    ArcadeButton(
                        text = "BATAL",
                        onClick = onCancel,
                        containerColor = GameRed,
                        lipColor = GameRedLip,
                        height = 50.dp,
                        modifier = Modifier
                            .width(200.dp)
                            .testTag("cancel_matchmaking_button")
                    )
                }
            }
        }
    }
}
