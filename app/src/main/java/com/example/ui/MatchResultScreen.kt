package com.example.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import kotlin.math.sin
import com.example.R
import com.example.audio.SoundManager
import com.example.data.GameSettings
import com.example.data.LevelSystem
import com.example.data.MatchSummary
import com.example.ui.theme.CardCream
import com.example.ui.theme.CardStroke
import com.example.ui.theme.CardWhite
import com.example.ui.theme.GameBlue
import com.example.ui.theme.GameBlueSoft
import com.example.ui.theme.GameGoldBright
import com.example.ui.theme.GameGoldSoft
import com.example.ui.theme.GameGreen
import com.example.ui.theme.GameGreenSoft
import com.example.ui.theme.GameOrange
import com.example.ui.theme.GameOrangeBright
import com.example.ui.theme.GameRed
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary

/**
 * Zero-scroll Landscape Victory / Defeat / Eliminated Result Screen.
 * - Top-left "Jawaban Benar X/Y" removed per user brief.
 * - Dynamic level-based banner silhouette & shimmering luxury glow (especially majestic at Lv 100-120!).
 * - Zero score penalty on wrong answer / defeat.
 */
@Composable
fun MatchResultScreen(
    summary: MatchSummary,
    isSaving: Boolean,
    saveError: String?,
    onPlayAgain: () -> Unit,
    onBackHome: () -> Unit,
    playerName: String = "Petualang",
    playerPhotoUrl: String = "",
    playerLevel: Int = 1,
    equippedBorderId: String? = null,
    equippedNameColorId: String? = null
) {
    BackHandler { onBackHome() }

    val quality by GameSettings.graphicsQuality.collectAsState()
    var appeared by remember { mutableStateOf(false) }
    LaunchedEffect(summary) {
        appeared = true
        SoundManager.stopBattleDrums()
        when {
            summary.isVictory && !summary.isDraw -> SoundManager.playVictory()
            !summary.isVictory && !summary.isDraw -> SoundManager.playDefeat()
        }
    }
    val popScale by animateFloatAsState(
        targetValue = if (appeared) 1f else 0.82f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "result_pop"
    )

    val inf = rememberInfiniteTransition(label = "banner_vertical_wind_wave")
    val wavePhase by inf.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2.0).toFloat(),
        animationSpec = infiniteRepeatable(
            tween(2600, easing = LinearEasing),
            RepeatMode.Restart
        ),
        label = "banner_wave_phase"
    )
    val crestPos by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(2600, easing = LinearEasing),
            RepeatMode.Restart
        ),
        label = "banner_crest_pos"
    )
    val isSolo = summary.mode != "multiplayer"
    val isEliminated = isSolo && !summary.isVictory
    val isWinAccent = summary.isVictory && !summary.isDraw

    val tierFamily = remember(playerLevel) { tierFamilyForLevel(playerLevel) }
    val safeLevel = playerLevel.coerceIn(1, LevelSystem.MAX_LEVEL)
    val tierIdx = remember(safeLevel) { tierIndexForLevel(safeLevel) }
    val res = LocalContext.current.resources
    val royalBannerBmp by produceState<Bitmap?>(
        initialValue = synchronized(royalBannerBitmapCache) { royalBannerBitmapCache[tierIdx] },
        key1 = res,
        key2 = tierIdx
    ) {
        val cached = synchronized(royalBannerBitmapCache) { royalBannerBitmapCache[tierIdx] }
        if (cached != null) {
            value = cached
            return@produceState
        }
        value = withContext(Dispatchers.Default) {
            val raw = cachedRawRoyalBanner ?: BitmapFactory.decodeResource(
                res,
                R.drawable.eliminated_royal_banner,
                BitmapFactory.Options().apply { inScaled = false }
            ).also { cachedRawRoyalBanner = it }
            val recolored = recolorBannerVelvetBitmap(
                base = raw,
                tierIndex = tierIdx,
                primary = tierFamily.primary,
                secondary = tierFamily.secondary,
                coreDark = tierFamily.coreDark
            )
            synchronized(royalBannerBitmapCache) { royalBannerBitmapCache[tierIdx] = recolored }
            recolored
        }
    }

    val headingText = when {
        isEliminated -> "Tereliminasi!"
        summary.isDraw -> "Hasil Seri!"
        summary.isVictory -> "Kemenangan!"
        else -> "Tetap Semangat!"
    }
    val subtitleText = when {
        isEliminated && summary.eliminatedReason == "timeout" ->
            "Waktu habis — tertahan di nomor ${summary.reachedQuestion}. Skor terbaikmu tetap aman tanpa pengurangan."
        isEliminated ->
            "Jawaban salah — tertahan di nomor ${summary.reachedQuestion}. Skor terbaikmu tetap aman tanpa pengurangan."
        !isSolo && summary.eliminatedReason == "strikes" ->
            "Kamu salah 3 kali melawan ${summary.opponentName.ifBlank { "Lawan" }}. Poin tidak dikurangi."
        summary.mode == "tournament" ->
            "Ronde Turnamen selesai! Cek klasemen untuk hadiah."
        isSolo && summary.isVictory ->
            "Luar biasa! Kamu menaklukkan seluruh 500 soal Adventur!"
        summary.isDraw ->
            "Skor seimbang melawan ${summary.opponentName.ifBlank { "Lawan" }}."
        summary.isVictory ->
            "Kamu mengalahkan ${summary.opponentName.ifBlank { "Lawan" }}!"
        else ->
            "Kalah dari ${summary.opponentName.ifBlank { "Lawan" }}. Poin tidak dikurangi!"
    }
    val earnedPoints = summary.pointsGained.coerceAtLeast(0)
    val netDisplay = "+$earnedPoints"

    val accentTop = when {
        safeLevel >= 100 -> tierFamily.primary
        isEliminated -> Color(0xFFB91C1C)
        summary.isDraw -> Color(0xFF3B82F6)
        isWinAccent -> GameOrangeBright
        else -> tierFamily.primary
    }
    val accentBottom = when {
        safeLevel >= 100 -> tierFamily.coreDark
        isEliminated -> Color(0xFF450A0A)
        summary.isDraw -> Color(0xFF1E3A8A)
        isWinAccent -> Color(0xFF7C1D14)
        else -> tierFamily.secondary
    }
    val accentBright = when {
        safeLevel >= 100 -> tierFamily.rim
        isEliminated -> GameRed
        summary.isDraw -> GameBlue
        isWinAccent -> GameGoldBright
        else -> tierFamily.rim
    }

    GameBackdrop(showEmbers = true) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            val compactH = maxHeight < 420.dp
            val bannerW = if (compactH) 196.dp else 228.dp
            val bannerH = if (compactH) 246.dp else 286.dp

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = CardWhite,
                border = BorderStroke(1.5.dp, accentBright.copy(alpha = 0.7f)),
                shadowElevation = 18.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp)
                    .fillMaxHeight(if (compactH) 0.96f else 0.88f)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Slim Top Accent Strip (NO "Jawaban Benar X/Y" on left edge!)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.horizontalGradient(listOf(accentTop, accentBottom)))
                            .padding(horizontal = 18.dp, vertical = if (compactH) 7.dp else 10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = when (summary.mode) {
                                    "tournament" -> "TURNAMEN MINGGUAN"
                                    "multiplayer" -> "MULTI PLAYER"
                                    else -> "MODE ADVENTUR"
                                },
                                fontSize = 10.sp,
                                color = GameGoldBright,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            )
                        }
                    }

                    // 2-Column Zero-Scroll Landscape Body
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .background(Brush.verticalGradient(listOf(Color(0xFF240D0C), Color(0xFF140707))))
                            .padding(horizontal = 18.dp, vertical = if (compactH) 10.dp else 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // LEFT COLUMN: Royal Crimson Velvet Hanging Banner with Top-to-Bottom Wind Wave (NO left/right swing!)
                        Box(
                            modifier = Modifier
                                .width(bannerW + 8.dp)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(width = bannerW, height = bannerH)
                                    .graphicsLayer {
                                        scaleX = popScale
                                        scaleY = popScale
                                    },
                                contentAlignment = Alignment.TopCenter
                            ) {
                                val meshCols = 12
                                val meshRows = 16
                                val meshVerts = remember { FloatArray((meshCols + 1) * (meshRows + 1) * 2) }
                                val meshPaint = remember {
                                    android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG or android.graphics.Paint.FILTER_BITMAP_FLAG)
                                }
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val w = size.width
                                    val h = size.height
                                    val bmp = royalBannerBmp ?: return@Canvas

                                    // Tear-free full-resolution drawBitmapMesh: gold poles, crown & outer finials stay rigid,
                                    // only the inner velvet cloth breathes gently top-to-bottom with ZERO seams or defects!
                                    var idx = 0
                                    for (r in 0..meshRows) {
                                        val v = r.toFloat() / meshRows
                                        val anchorY = ((v - 0.16f) / 0.84f).coerceIn(0f, 1f)
                                        val bottomFade = (1f - ((v - 0.86f) / 0.14f).coerceIn(0f, 1f))
                                        for (c in 0..meshCols) {
                                            val u = c.toFloat() / meshCols
                                            // Keep side golden poles perfectly straight & rigid (mask=0 near left/right edges)
                                            val edgeMask = when {
                                                u <= 0.24f || u >= 0.76f -> 0f
                                                u < 0.31f -> (u - 0.24f) / 0.07f
                                                u > 0.69f -> (0.76f - u) / 0.07f
                                                else -> 1f
                                            }
                                            val wave = sin(wavePhase - v * 4.8f) * anchorY * (0.45f + 0.55f * bottomFade) * edgeMask * (h * 0.011f)
                                            meshVerts[idx++] = u * w
                                            meshVerts[idx++] = v * h + wave
                                        }
                                    }

                                    drawIntoCanvas { canvas ->
                                        canvas.nativeCanvas.drawBitmapMesh(
                                            bmp,
                                            meshCols,
                                            meshRows,
                                            meshVerts,
                                            0,
                                            null,
                                            0,
                                            meshPaint
                                        )
                                    }

                                    // Smooth traveling velvet highlight/shadow fold flowing from TOP -> BOTTOM inside cloth
                                    val clothLeft = w * 0.255f
                                    val clothTop = h * 0.185f
                                    val clothW = w * 0.49f
                                    val clothH = h * 0.52f
                                    val bandY = clothTop + clothH * crestPos
                                    drawRect(
                                        brush = Brush.verticalGradient(
                                            colors = listOf(
                                                Color.Transparent,
                                                Color(0x2E000000),
                                                tierFamily.rim.copy(alpha = 0.22f),
                                                Color(0x24000000),
                                                Color.Transparent
                                            ),
                                            startY = bandY,
                                            endY = bandY + clothH,
                                            tileMode = TileMode.Repeated
                                        ),
                                        topLeft = Offset(clothLeft, clothTop),
                                        size = Size(clothW, clothH)
                                    )
                                }

                                // Player Info neatly framed inside the tier-colored velvet panel:
                                // Avatar -> Name -> Enlarged Tier Emblem -> Enlarged Level Number -> Tier Name
                                val contentWaveY = sin(wavePhase - 0.44f * 5.2f) * (if (compactH) 2.0f else 2.6f)
                                Column(
                                    modifier = Modifier
                                        .padding(top = bannerH * 0.19f)
                                        .size(width = bannerW * 0.50f, height = bannerH * 0.49f)
                                        .graphicsLayer {
                                            translationY = contentWaveY * density
                                        },
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    AvatarBadge(
                                        name = playerName,
                                        photoUrl = playerPhotoUrl,
                                        size = if (compactH) 30.dp else 38.dp,
                                        ringColor = GameGoldBright,
                                        bgColor = tierFamily.primary,
                                        borderStyleId = equippedBorderId
                                    )
                                    StyledPlayerName(
                                        text = playerName.substringBefore(" ").ifBlank { "Pemain" },
                                        colorCosmeticId = equippedNameColorId,
                                        style = TextStyle(
                                            fontSize = if (compactH) 9.5.sp else 11.sp,
                                            fontWeight = FontWeight.Black,
                                            textAlign = TextAlign.Center,
                                            platformStyle = PlatformTextStyle(includeFontPadding = false)
                                        ),
                                        fallbackColor = Color.White,
                                        fontWeight = FontWeight.Black,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(1.dp)
                                    ) {
                                        LevelTierEmblem(
                                            level = safeLevel,
                                            size = if (compactH) 44.dp else 52.dp,
                                            animated = true,
                                            showLevelTag = false
                                        )
                                        Text(
                                            text = "$safeLevel",
                                            style = TextStyle(
                                                fontSize = if (compactH) 12.5.sp else 14.5.sp,
                                                color = tierFamily.rim,
                                                fontWeight = FontWeight.Black,
                                                textAlign = TextAlign.Center,
                                                platformStyle = PlatformTextStyle(includeFontPadding = false),
                                                shadow = androidx.compose.ui.graphics.Shadow(
                                                    color = Color(0xCC000000),
                                                    offset = Offset(0f, 1.5f),
                                                    blurRadius = 3f
                                                )
                                            ),
                                            maxLines = 1
                                        )
                                        Text(
                                            text = LevelSystem.nameForLevel(safeLevel),
                                            style = TextStyle(
                                                fontSize = if (compactH) 9.sp else 10.sp,
                                                color = GameGoldBright,
                                                fontWeight = FontWeight.Bold,
                                                textAlign = TextAlign.Center,
                                                platformStyle = PlatformTextStyle(includeFontPadding = false)
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (!isEliminated) {
                                        Text(
                                            text = "$netDisplay Point",
                                            style = TextStyle(
                                                fontSize = if (compactH) 10.5.sp else 12.sp,
                                                color = Color.White,
                                                fontWeight = FontWeight.Black,
                                                textAlign = TextAlign.Center,
                                                platformStyle = PlatformTextStyle(includeFontPadding = false)
                                            ),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        // RIGHT COLUMN: Title, VS Score, Breakdown Chips (no penalty!), Cloud Save & Actions
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            verticalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = headingText,
                                    style = if (compactH) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineSmall,
                                    color = InkPrimary,
                                    fontWeight = FontWeight.Black,
                                    maxLines = 1,
                                    modifier = Modifier.testTag("result_title_text")
                                )
                                if (!isEliminated) {
                                    Text(
                                        text = subtitleText,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkSecondary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            if (!isSolo) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = GameBlueSoft,
                                    border = BorderStroke(1.dp, GameBlue.copy(alpha = 0.45f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = if (compactH) 6.dp else 10.dp),
                                        horizontalArrangement = Arrangement.SpaceEvenly,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("Kamu", fontSize = 10.sp, color = InkSecondary)
                                            Text("$earnedPoints", style = MaterialTheme.typography.titleLarge, color = GameGoldBright, fontWeight = FontWeight.Black)
                                        }
                                        Text("VS", style = MaterialTheme.typography.labelLarge, color = InkMuted, fontWeight = FontWeight.Black)
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(summary.opponentName.ifBlank { "Lawan" }, fontSize = 10.sp, color = InkSecondary, maxLines = 1)
                                            Text("${summary.opponentScore}", style = MaterialTheme.typography.titleLarge, color = GameBlue, fontWeight = FontWeight.Black)
                                        }
                                    }
                                }
                            }

                            // Compact Poin Diraih on left + Eliminated status & No. X on right (Total Bersih removed!)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CompactResultChip(
                                    icon = Icons.Filled.Star,
                                    label = "Poin Diraih",
                                    value = "+$earnedPoints",
                                    tint = GameGreen,
                                    bg = GameGreenSoft,
                                    modifier = Modifier.widthIn(min = 104.dp, max = 128.dp)
                                )
                                if (isEliminated) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color(0xFF2B1111),
                                        border = BorderStroke(1.dp, GameGoldBright.copy(alpha = 0.45f)),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 9.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "Sayang sekali kamu tertahan di sini",
                                                fontSize = if (compactH) 10.sp else 11.sp,
                                                color = InkPrimary,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .padding(end = 8.dp)
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = GameGoldSoft,
                                                border = BorderStroke(1.dp, GameGoldBright.copy(alpha = 0.7f))
                                            ) {
                                                Text(
                                                    text = "No. ${summary.reachedQuestion}",
                                                    fontSize = if (compactH) 11.sp else 12.sp,
                                                    color = GameGoldBright,
                                                    fontWeight = FontWeight.Black,
                                                    maxLines = 1,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Centered Save Status + Centered Primary & Exit Buttons directly below it
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (isSaving || saveError != null) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
                                    ) {
                                        if (isSaving) {
                                            CircularProgressIndicator(color = GameGoldBright, modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                                            Text("Menyimpan skor ke Papan Peringkat…", fontSize = 11.sp, color = InkMuted)
                                        } else if (saveError != null) {
                                            Text(saveError, fontSize = 11.sp, color = GameRed, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                }

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OrangeGradientButton(
                                        text = if (isEliminated) stringResource(R.string.label_restart)
                                        else if (isSolo) stringResource(R.string.label_play_again)
                                        else "Main Lagi",
                                        onClick = onPlayAgain,
                                        height = if (compactH) 42.dp else 46.dp,
                                        cornerRadius = 12.dp,
                                        modifier = Modifier
                                            .widthIn(min = 124.dp, max = 160.dp)
                                            .testTag("result_restart_button")
                                    )

                                    Surface(
                                        onClick = onBackHome,
                                        shape = RoundedCornerShape(12.dp),
                                        color = CardCream,
                                        border = BorderStroke(1.dp, CardStroke),
                                        modifier = Modifier
                                            .widthIn(min = 104.dp, max = 136.dp)
                                            .height(if (compactH) 42.dp else 46.dp)
                                            .testTag("result_exit_button")
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 20.dp)
                                        ) {
                                            Text(
                                                text = stringResource(R.string.label_exit),
                                                style = MaterialTheme.typography.titleSmall,
                                                color = InkPrimary,
                                                fontWeight = FontWeight.ExtraBold,
                                                maxLines = 1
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
}

@Composable
private fun CompactResultChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    tint: Color,
    bg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bg,
        border = BorderStroke(1.dp, tint.copy(alpha = 0.45f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(16.dp))
            Column {
                Text(label, fontSize = 9.sp, color = InkSecondary, maxLines = 1)
                Text(value, style = MaterialTheme.typography.labelLarge, color = InkPrimary, fontWeight = FontWeight.Black, maxLines = 1)
            }
        }
    }
}

private val royalBannerBitmapCache = HashMap<Int, Bitmap>()
@Volatile
private var cachedRawRoyalBanner: Bitmap? = null

/**
 * Selectively recolors only the crimson velvet cloth & ruby gems of the uploaded royal banner
 * to match the player's Level Tier palette, while keeping all golden poles, crown, and filigree
 * gleaming pure metallic gold and preserving the exact damask fabric texture.
 */
private fun recolorBannerVelvetBitmap(
    base: Bitmap,
    tierIndex: Int,
    primary: Color,
    secondary: Color,
    coreDark: Color
): Bitmap {
    if (tierIndex == 10) return base // Sovereign keeps original royal crimson-gold

    val w = base.width
    val h = base.height
    val pixels = IntArray(w * h)
    base.getPixels(pixels, 0, w, 0, 0, w, h)

    val pR = primary.red * 255f
    val pG = primary.green * 255f
    val pB = primary.blue * 255f
    val sR = secondary.red * 255f
    val sG = secondary.green * 255f
    val sB = secondary.blue * 255f
    val dR = coreDark.red * 255f
    val dG = coreDark.green * 255f
    val dB = coreDark.blue * 255f

    for (i in pixels.indices) {
        val px = pixels[i]
        val a = (px ushr 24) and 0xFF
        if (a < 10) continue

        val r = (px ushr 16) and 0xFF
        val g = (px ushr 8) and 0xFF
        val b = px and 0xFF

        val maxGB = maxOf(g, b)
        val redExcess = (r - maxGB).toFloat()
        val gRatio = g.toFloat() / r.coerceAtLeast(1).toFloat()
        val maskByRatio = ((0.46f - gRatio) / 0.24f).coerceIn(0f, 1f)
        val maskByExcess = ((redExcess - 18f) / 48f).coerceIn(0f, 1f)
        val mask = (maskByRatio * maskByExcess).coerceIn(0f, 1f)
        if (mask <= 0.01f) continue

        val lum = (0.35f * r + 0.50f * g + 0.15f * b) / 255f
        val shade = (lum * 1.95f).coerceIn(0f, 1.35f)
        val tR: Float
        val tG: Float
        val tB: Float
        if (shade < 0.65f) {
            val t = shade / 0.65f
            tR = dR + (sR - dR) * t
            tG = dG + (sG - dG) * t
            tB = dB + (sB - dB) * t
        } else {
            val t = ((shade - 0.65f) / 0.70f).coerceIn(0f, 1f)
            tR = sR + (pR - sR) * t
            tG = sG + (pG - sG) * t
            tB = sB + (pB - sB) * t
        }

        val outR = (r + (tR - r) * mask).roundToInt().coerceIn(0, 255)
        val outG = (g + (tG - g) * mask).roundToInt().coerceIn(0, 255)
        val outB = (b + (tB - b) * mask).roundToInt().coerceIn(0, 255)
        pixels[i] = (a shl 24) or (outR shl 16) or (outG shl 8) or outB
    }

    val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    out.setPixels(pixels, 0, w, 0, 0, w, h)
    return out
}

