package com.example.ui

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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.GameSettings
import com.example.data.LevelSystem
import com.example.ui.theme.CardCream
import com.example.ui.theme.CardStroke
import com.example.ui.theme.CardWhite
import com.example.ui.theme.GameGoldBright
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import kotlin.math.cos
import kotlin.math.sin

data class TierFamilyMeta(
    val name: String,
    val primary: Color,
    val secondary: Color,
    val rim: Color,
    val coreDark: Color
)

/**
 * 11 Rank Tier Emblems extracted directly from the user's uploaded tier artwork,
 * ordered from lowest tier (1) to supreme tier (11, Lv 110–120).
 */
private val TIER_FAMILIES = listOf(
    TierFamilyMeta("Perunggu", Color(0xFFD99A44), Color(0xFF7D4B16), Color(0xFFF6C672), Color(0xFF281607)),
    TierFamilyMeta("Perak", Color(0xFFB4C3D4), Color(0xFF5A6B80), Color(0xFFE6EEF7), Color(0xFF131A24)),
    TierFamilyMeta("Emas", Color(0xFFF0B435), Color(0xFF9E620C), Color(0xFFFFDF86), Color(0xFF291704)),
    TierFamilyMeta("Astral", Color(0xFF9FA8C7), Color(0xFF6B2B49), Color(0xFFE1E8FF), Color(0xFF151226)),
    TierFamilyMeta("Baja Es", Color(0xFF9AD4F5), Color(0xFF3A6FA3), Color(0xFFDEF3FF), Color(0xFF0E1D2E)),
    TierFamilyMeta("Kristal", Color(0xFF4FB8FF), Color(0xFF1E5EB8), Color(0xFFBDE5FF), Color(0xFF0A1B33)),
    TierFamilyMeta("Seraph", Color(0xFFF3C65F), Color(0xFF8C661A), Color(0xFFFFF4C9), Color(0xFF211806)),
    TierFamilyMeta("Safir", Color(0xFF38BDF8), Color(0xFFD4A02E), Color(0xFFCFFAFE), Color(0xFF09212E)),
    TierFamilyMeta("Valkyrie", Color(0xFFF6C945), Color(0xFF2B6CB0), Color(0xFFFFFFFF), Color(0xFF102238)),
    TierFamilyMeta("Surya", Color(0xFFFFCA3A), Color(0xFF2E86DE), Color(0xFFFFF0A8), Color(0xFF231604)),
    TierFamilyMeta("Sovereign", Color(0xFFFFCF40), Color(0xFFD92626), Color(0xFFFFF2B2), Color(0xFF2C0909))
)

fun tierIndexForLevel(level: Int): Int {
    val safe = level.coerceIn(1, LevelSystem.MAX_LEVEL)
    return when (safe) {
        in 1..10 -> 0
        in 11..20 -> 1
        in 21..30 -> 2
        in 31..40 -> 3
        in 41..50 -> 4
        in 51..60 -> 5
        in 61..70 -> 6
        in 71..80 -> 7
        in 81..90 -> 8
        in 91..109 -> 9
        else -> 10 // 110–120 Sovereign majestic golden-crimson emblem
    }
}

fun tierEmblemDrawableRes(level: Int): Int = when (tierIndexForLevel(level)) {
    0 -> R.drawable.tier_emblem_1
    1 -> R.drawable.tier_emblem_2
    2 -> R.drawable.tier_emblem_3
    3 -> R.drawable.tier_emblem_4
    4 -> R.drawable.tier_emblem_5
    5 -> R.drawable.tier_emblem_6
    6 -> R.drawable.tier_emblem_7
    7 -> R.drawable.tier_emblem_8
    8 -> R.drawable.tier_emblem_9
    9 -> R.drawable.tier_emblem_10
    else -> R.drawable.tier_emblem_11
}

fun tierFamilyForLevel(level: Int): TierFamilyMeta =
    TIER_FAMILIES[tierIndexForLevel(level).coerceIn(0, TIER_FAMILIES.lastIndex)]

/**
 * Renders the user's uploaded fantasy Tier Emblem for any level 1..120,
 * with optional radiant halo & sunburst animation for high tiers (91–120).
 */
@Composable
fun LevelTierEmblem(
    level: Int,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier,
    animated: Boolean = false,
    showLevelTag: Boolean = false
) {
    val safeLevel = level.coerceIn(1, LevelSystem.MAX_LEVEL)
    val family = remember(safeLevel) { tierFamilyForLevel(safeLevel) }
    val drawableRes = remember(safeLevel) { tierEmblemDrawableRes(safeLevel) }
    val isSupreme120 = safeLevel == 120
    val isLuxury100 = safeLevel in 100..119
    val quality by GameSettings.graphicsQuality.collectAsState()

    val spinDeg: Float
    val pulse: Float
    if (animated && quality.shimmerEnabled && safeLevel >= 71) {
        val inf = rememberInfiniteTransition(label = "tier_img_emblem_$safeLevel")
        spinDeg = inf.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                tween(if (isSupreme120) 5600 else 8600, easing = LinearEasing)
            ),
            label = "tier_spin"
        ).value
        pulse = inf.animateFloat(
            initialValue = 0.78f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                tween(if (isSupreme120) 1150 else 1600, easing = FastOutSlowInEasing),
                RepeatMode.Reverse
            ),
            label = "tier_pulse"
        ).value
    } else {
        spinDeg = 0f
        pulse = 0.92f
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (showLevelTag) 4.dp else 0.dp)
    ) {
        Box(modifier = Modifier.size(size), contentAlignment = Alignment.Center) {
            // Subtle radiant backdrop aura behind high-tier uploaded emblems
            if (safeLevel >= 51) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = this.size.width / 2f
                    val cy = this.size.height / 2f
                    val r = minOf(this.size.width, this.size.height) * 0.50f
                    val auraAlpha = when {
                        isSupreme120 -> 0.55f * pulse
                        isLuxury100 -> 0.42f * pulse
                        else -> 0.28f * pulse
                    }.coerceAtMost(0.75f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                family.rim.copy(alpha = auraAlpha * 0.8f),
                                family.primary.copy(alpha = auraAlpha * 0.45f),
                                Color.Transparent
                            ),
                            center = Offset(cx, cy),
                            radius = r * 1.15f
                        ),
                        radius = r * 1.15f,
                        center = Offset(cx, cy)
                    )
                    if (isSupreme120 && animated && quality.shimmerEnabled) {
                        rotate(spinDeg * 0.45f, pivot = Offset(cx, cy)) {
                            for (i in 0 until 12) {
                                val rad = Math.toRadians(i * 30.0)
                                val rayLen = if (i % 2 == 0) r * 1.05f else r * 0.82f
                                drawLine(
                                    brush = Brush.linearGradient(
                                        colors = listOf(Color(0xFFFFF59D).copy(alpha = 0.7f), Color.Transparent),
                                        start = Offset(cx, cy),
                                        end = Offset(cx + rayLen * cos(rad).toFloat(), cy + rayLen * sin(rad).toFloat())
                                    ),
                                    start = Offset(cx, cy),
                                    end = Offset(cx + rayLen * cos(rad).toFloat(), cy + rayLen * sin(rad).toFloat()),
                                    strokeWidth = maxOf(1f, r * 0.06f),
                                    cap = StrokeCap.Round
                                )
                            }
                        }
                    }
                }
            }

            Image(
                painter = painterResource(id = drawableRes),
                contentDescription = "Tier ${family.name} Level $safeLevel",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }

        if (showLevelTag) {
            Text(
                text = "$safeLevel",
                style = TextStyle(
                    fontSize = (size.value * 0.34f).coerceIn(10f, 18f).sp,
                    color = family.rim,
                    fontWeight = FontWeight.Black,
                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                ),
                maxLines = 1
            )
        }
    }
}

/**
 * Tier Gallery Modal showcasing all 11 uploaded rank emblems mapped across levels 1–120.
 */
@Composable
fun TierGalleryDialog(
    currentLevel: Int,
    onDismiss: () -> Unit
) {
    val tierMilestones = remember {
        listOf(
            Triple(1, "Lv. 1–10", R.drawable.tier_emblem_1),
            Triple(11, "Lv. 11–20", R.drawable.tier_emblem_2),
            Triple(21, "Lv. 21–30", R.drawable.tier_emblem_3),
            Triple(31, "Lv. 31–40", R.drawable.tier_emblem_4),
            Triple(41, "Lv. 41–50", R.drawable.tier_emblem_5),
            Triple(51, "Lv. 51–60", R.drawable.tier_emblem_6),
            Triple(61, "Lv. 61–70", R.drawable.tier_emblem_7),
            Triple(71, "Lv. 71–80", R.drawable.tier_emblem_8),
            Triple(81, "Lv. 81–90", R.drawable.tier_emblem_9),
            Triple(91, "Lv. 91–109", R.drawable.tier_emblem_10),
            Triple(110, "Lv. 110–120", R.drawable.tier_emblem_11)
        )
    }
    val curFamily = tierFamilyForLevel(currentLevel)
    val nextLevel = (currentLevel + 1).coerceAtMost(LevelSystem.MAX_LEVEL)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = CardWhite,
            border = BorderStroke(1.5.dp, curFamily.primary.copy(alpha = 0.7f)),
            modifier = Modifier
                .fillMaxWidth(0.90f)
                .fillMaxHeight(0.86f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color(0xFF1A2238), Color(0xFF0C101C))))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        LevelTierEmblem(level = currentLevel, size = 54.dp, animated = true, showLevelTag = true)
                        Column {
                            Text(
                                text = "Emblem Tier Level 1–120",
                                style = MaterialTheme.typography.titleMedium,
                                color = InkPrimary,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                text = "Saat ini: Lv.$currentLevel • Divisi ${curFamily.name}",
                                style = MaterialTheme.typography.labelSmall,
                                color = curFamily.rim,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (currentLevel < LevelSystem.MAX_LEVEL) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = CardCream,
                                border = BorderStroke(1.dp, CardStroke)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    LevelTierEmblem(level = nextLevel, size = 28.dp, animated = false)
                                    Column {
                                        Text("Berikutnya", fontSize = 8.5.sp, color = InkMuted)
                                        Text("Lv.$nextLevel", style = MaterialTheme.typography.labelSmall, color = GameGoldBright, fontWeight = FontWeight.Black)
                                    }
                                }
                            }
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Filled.Close, contentDescription = "Tutup", tint = InkPrimary)
                        }
                    }
                }

                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 104.dp),
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 6.dp)
                ) {
                    items(tierMilestones, key = { it.first }) { (startLvl, rangeLabel, _) ->
                        val fam = tierFamilyForLevel(startLvl)
                        val unlocked = currentLevel >= startLvl
                        val isCurrent = tierIndexForLevel(currentLevel) == tierIndexForLevel(startLvl)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = when {
                                isCurrent -> fam.primary.copy(alpha = 0.22f)
                                unlocked -> Color(0xFF1F2840)
                                else -> Color(0xFF101521)
                            },
                            border = BorderStroke(
                                width = if (isCurrent) 1.6.dp else 1.dp,
                                color = if (isCurrent) fam.rim else if (unlocked) fam.primary.copy(alpha = 0.45f) else CardStroke.copy(alpha = 0.35f)
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    LevelTierEmblem(
                                        level = startLvl,
                                        size = 56.dp,
                                        animated = isCurrent,
                                        showLevelTag = false,
                                        modifier = Modifier.alpha(if (unlocked) 1f else 0.48f)
                                    )
                                    if (!unlocked) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .size(16.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xD90A0D18)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Filled.Lock, contentDescription = null, tint = InkMuted, modifier = Modifier.size(10.dp))
                                        }
                                    }
                                }
                                Text(
                                    text = fam.name,
                                    fontSize = 10.5.sp,
                                    color = if (isCurrent) fam.rim else if (unlocked) InkPrimary else InkMuted,
                                    fontWeight = FontWeight.Black,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = rangeLabel,
                                    fontSize = 9.sp,
                                    color = if (unlocked) InkSecondary else InkMuted.copy(alpha = 0.7f),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Luxury animated crest awarded when a player completes 6 questions in Adventure Mode.
 * Shown directly to the right of the player's name on both HomeScreen and ProfileScreen.
 */
@Composable
fun LuxuryAdventureMedal(
    size: Dp = 28.dp,
    modifier: Modifier = Modifier
) {
    val inf = rememberInfiniteTransition(label = "adv_medal_luxury")
    val pulse by inf.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            tween(1800, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "adv_medal_pulse"
    )
    val floatY by inf.animateFloat(
        initialValue = -1.5f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(
            tween(2200, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "adv_medal_float"
    )
    val twinkle by inf.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2.0).toFloat(),
        animationSpec = infiniteRepeatable(
            tween(2600, easing = LinearEasing),
            RepeatMode.Restart
        ),
        label = "adv_medal_twinkle"
    )
    val scalePulse = 0.96f + 0.08f * ((pulse - 0.72f) / 0.28f)

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                translationY = floatY * density
                scaleX = scalePulse
                scaleY = scalePulse
            },
        contentAlignment = Alignment.Center
    ) {
        // Soft breathing cyan-violet royal halo behind crest
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val r = minOf(this.size.width, this.size.height) * 0.56f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF38BDF8).copy(alpha = 0.52f * pulse),
                        Color(0xFF8B5CF6).copy(alpha = 0.28f * pulse),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = r * 1.18f
                ),
                radius = r * 1.18f,
                center = Offset(cx, cy)
            )
        }

        Image(
            painter = painterResource(id = R.drawable.adventure_medal_6),
            contentDescription = "Medali Penakluk 6 Soal Adventur",
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )

        // Delicate twinkling crystal starlight sparks around the crest edges
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val sparks = listOf(
                Triple(0.14f, 0.22f, 0.0f),
                Triple(0.86f, 0.26f, 1.9f),
                Triple(0.50f, 0.08f, 3.6f),
                Triple(0.78f, 0.74f, 5.1f)
            )
            sparks.forEach { (fx, fy, phase) ->
                val t = ((sin(twinkle + phase) + 1f) * 0.5f).coerceIn(0f, 1f)
                val alpha = 0.12f + t * 0.88f
                val arm = w * 0.095f * (0.4f + t * 0.65f)
                val cx = w * fx
                val cy = h * fy
                val sparkColor = Color(0xFFE0F2FE).copy(alpha = alpha)
                drawLine(sparkColor, Offset(cx - arm, cy), Offset(cx + arm, cy), strokeWidth = 1.dp.toPx(), cap = StrokeCap.Round)
                drawLine(sparkColor, Offset(cx, cy - arm), Offset(cx, cy + arm), strokeWidth = 1.dp.toPx(), cap = StrokeCap.Round)
                drawCircle(Color.White.copy(alpha = alpha), radius = maxOf(0.8f, arm * 0.28f), center = Offset(cx, cy))
            }
        }
    }
}

