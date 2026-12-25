package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundManager
import com.example.data.RoomEffectEvent
import com.example.ui.theme.CardWhite
import com.example.ui.theme.GameBlue
import com.example.ui.theme.GameGold
import com.example.ui.theme.GameGoldBright
import com.example.ui.theme.GameGoldLip
import com.example.ui.theme.GameGreen
import com.example.ui.theme.GameOrange
import com.example.ui.theme.GameOrangeBright
import com.example.ui.theme.GamePink
import com.example.ui.theme.GamePurple
import com.example.ui.theme.InkPrimary
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

const val WINNER_EFFECT_DURATION_MS = 3000L
const val ENTRY_EFFECT_DURATION_MS = 3200L

/**
 * Animated broadcast overlay for Winner Effect & Room-Entry Effect.
 * - Winner Effect: Center-screen champion info board + long-lasting scattered star shower (3 seconds).
 * - Entry Effect: Full-screen dominating lion-head emblem animation labeled "DIMINATOR".
 */
@Composable
fun RoomEffectOverlay(
    event: RoomEffectEvent?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val burstProgress = remember { Animatable(0f) }

    LaunchedEffect(event?.id, event?.type) {
        if (event != null) {
            if (event.type == "winner") SoundManager.playWinner() else SoundManager.playDiminator()
            burstProgress.snapTo(0f)
            val duration = if (event.type == "winner") WINNER_EFFECT_DURATION_MS else ENTRY_EFFECT_DURATION_MS
            burstProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(duration.toInt(), easing = FastOutSlowInEasing)
            )
            onDismiss()
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        // 1. WINNER EFFECT — Centered Info Board + Long-Lasting Scattered Stars (3 seconds)
        AnimatedVisibility(
            visible = event?.type == "winner",
            enter = fadeIn(tween(180)) + scaleIn(
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                initialScale = 0.72f
            ),
            exit = fadeOut(tween(240)) + scaleOut(targetScale = 0.92f),
            modifier = Modifier.fillMaxSize()
        ) {
            val active = event
            if (active != null && active.type == "winner") {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF1A1038).copy(alpha = 0.42f)),
                    contentAlignment = Alignment.Center
                ) {
                    // Long-lasting scattered 5-point Star Burst across the whole screen
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val p = burstProgress.value
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val maxR = size.maxDimension * 0.68f
                        val palette = listOf(GameGoldBright, GameGold, GameOrangeBright, Color.White, GameGreen, GamePink)
                        val starCount = 42
                        for (i in 0 until starCount) {
                            val angle = (i.toFloat() / starCount) * (Math.PI.toFloat() * 2f) + (i % 3) * 0.14f
                            val delayOffset = (i % 5) * 0.06f
                            val localP = ((p - delayOffset) / (1f - delayOffset)).coerceIn(0f, 1f)
                            val alpha = when {
                                localP < 0.15f -> localP / 0.15f
                                localP > 0.72f -> ((1f - localP) / 0.28f).coerceIn(0f, 1f)
                                else -> 1f
                            }
                            val speed = 0.35f + (i % 7) * 0.13f
                            val dist = (0.08f + localP * speed) * maxR
                            val x = cx + cos(angle) * dist
                            val y = cy + sin(angle) * dist + (localP * localP * 140f)
                            val starSize = (14.dp.toPx() + (i % 4) * 5.dp.toPx()) * (0.75f + 0.35f * sin(localP * Math.PI.toFloat()))
                            val spinDeg = localP * 260f * if (i % 2 == 0) 1f else -1f
                            rotate(degrees = spinDeg, pivot = Offset(x, y)) {
                                drawFivePointStar(
                                    center = Offset(x, y),
                                    outerRadius = starSize,
                                    innerRadius = starSize * 0.44f,
                                    color = palette[i % palette.size].copy(alpha = alpha * 0.95f)
                                )
                            }
                        }
                    }

                    // Center Champion Info Board (responsive landscape fit)
                    BoxWithConstraints(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        val compact = maxHeight < 430.dp
                        Surface(
                            shape = RoundedCornerShape(28.dp),
                            color = CardWhite,
                            border = BorderStroke(3.dp, GameGoldBright),
                            shadowElevation = 18.dp,
                            modifier = Modifier
                                .padding(horizontal = 24.dp)
                                .widthIn(max = 360.dp)
                                .fillMaxWidth()
                                .shadow(22.dp, RoundedCornerShape(28.dp), ambientColor = GameGold, spotColor = GameGold)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(GameBlue, GamePurple, GameOrange)
                                            )
                                        )
                                        .padding(vertical = if (compact) 10.dp else 14.dp, horizontal = 16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.Filled.Star, contentDescription = null, tint = GameGoldBright, modifier = Modifier.size(18.dp))
                                        Text(
                                            text = if (active.roundNumber > 0) "JUARA RONDE ${active.roundNumber}" else "JUARA TERBAIK",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 1.sp
                                        )
                                        Icon(Icons.Filled.Star, contentDescription = null, tint = GameGoldBright, modifier = Modifier.size(18.dp))
                                    }
                                }

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp, vertical = if (compact) 12.dp else 20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(if (compact) 7.dp else 10.dp)
                                ) {
                                    Box(contentAlignment = Alignment.TopEnd) {
                                        AvatarBadge(
                                            name = active.senderName,
                                            photoUrl = active.senderPhotoUrl,
                                            size = if (compact) 68.dp else 86.dp,
                                            ringColor = GameGoldBright,
                                            bgColor = GameOrange
                                        )
                                        Surface(
                                            shape = CircleShape,
                                            color = GameGoldBright,
                                            border = BorderStroke(2.dp, Color.White),
                                            modifier = Modifier.size(26.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = GameGoldLip, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }

                                    Text(
                                        text = active.senderName.ifBlank { "Juara" },
                                        style = if (compact) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineSmall,
                                        color = InkPrimary,
                                        fontWeight = FontWeight.ExtraBold,
                                        textAlign = TextAlign.Center
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = Color(0xFFFFF4D6),
                                        border = BorderStroke(1.dp, GameGold)
                                    ) {
                                        Text(
                                            text = "MENJAWAB BENAR!",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = GameGoldLip,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)
                                        )
                                    }
                                    Text(
                                        text = "Lanjut soal berikutnya...",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = InkPrimary.copy(alpha = 0.65f),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. ROOM ENTRY EFFECT — Full-Screen Dominating "DIMINATOR" Lion Head Animation
        AnimatedVisibility(
            visible = event?.type == "entry",
            enter = fadeIn(tween(180)) + scaleIn(
                animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow),
                initialScale = 1.18f
            ),
            exit = fadeOut(tween(300)),
            modifier = Modifier.fillMaxSize()
        ) {
            val active = event
            if (active != null && active.type == "entry") {
                DiminatorFullScreenOverlay(
                    senderName = active.senderName,
                    progress = burstProgress.value
                )
            }
        }
    }
}

@Composable
private fun DiminatorFullScreenOverlay(
    senderName: String,
    progress: Float
) {
    val inf = rememberInfiniteTransition(label = "diminator_pulse")
    val roarPulse by inf.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(tween(420, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "lion_pulse"
    )
    val spinDeg by inf.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(6000, easing = LinearEasing)),
        label = "aura_spin"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF4C1D95),
                        Color(0xFF1E1030),
                        Color(0xFF09050F)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Shockwave rings + blazing aura rays
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height * 0.44f
            val maxR = size.maxDimension * 0.6f

            // Rotating dramatic golden-crimson aura rays
            rotate(degrees = spinDeg, pivot = Offset(cx, cy)) {
                val rayCount = 16
                for (i in 0 until rayCount) {
                    val a = Math.toRadians(i * (360.0 / rayCount))
                    val end = Offset(cx + (cos(a) * maxR).toFloat(), cy + (sin(a) * maxR).toFloat())
                    drawLine(
                        color = if (i % 2 == 0) GameGoldBright.copy(alpha = 0.22f) else GameOrange.copy(alpha = 0.16f),
                        start = Offset(cx, cy),
                        end = end,
                        strokeWidth = 18f
                    )
                }
            }

            // Expanding shockwave rings
            for (rIdx in 0 until 3) {
                val rp = ((progress * 2.2f) - rIdx * 0.35f).coerceIn(0f, 1f)
                if (rp > 0f && rp < 1f) {
                    drawCircle(
                        color = GameGoldBright.copy(alpha = (1f - rp) * 0.65f),
                        radius = size.minDimension * (0.18f + rp * 0.56f),
                        center = Offset(cx, cy),
                        style = Stroke(width = (10f * (1f - rp)).coerceAtLeast(2f))
                    )
                }
            }

            // Scattered golden embers/stars around edges
            for (i in 0 until 24) {
                val a = (i.toFloat() / 24f) * (Math.PI.toFloat() * 2f) + progress * 1.4f
                val dist = size.minDimension * (0.34f + (i % 3) * 0.14f) * (0.7f + progress * 0.5f)
                val sx = cx + cos(a) * dist
                val sy = cy + sin(a) * dist
                drawFivePointStar(
                    center = Offset(sx, sy),
                    outerRadius = (8.dp.toPx() + (i % 3) * 3.dp.toPx()),
                    innerRadius = (3.5.dp.toPx() + (i % 3) * 1.2.dp.toPx()),
                    color = if (i % 2 == 0) GameGoldBright.copy(alpha = (1f - progress * 0.5f)) else GameOrangeBright.copy(alpha = (1f - progress * 0.5f))
                )
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            val compact = maxHeight < 430.dp
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(if (compact) 152.dp else 210.dp)
                        .graphicsLayer {
                            scaleX = roarPulse
                            scaleY = roarPulse
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawDominatingLionHead()
                    }
                }

                Text(
                    text = "DIMINATOR",
                    fontSize = if (compact) 34.sp else 44.sp,
                    lineHeight = if (compact) 36.sp else 46.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 4.sp,
                    color = GameGoldBright,
                    textAlign = TextAlign.Center
                )

                Surface(
                    shape = RoundedCornerShape(50),
                    color = GameOrange.copy(alpha = 0.92f),
                    border = BorderStroke(2.dp, GameGoldBright)
                ) {
                    Text(
                        text = "${senderName.ifBlank { "PEMAIN" }.uppercase()} MEMASUKI ROOM",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = if (compact) 6.dp else 8.dp)
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawFivePointStar(
    center: Offset,
    outerRadius: Float,
    innerRadius: Float,
    color: Color
) {
    val path = Path()
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) outerRadius else innerRadius
        val angle = Math.toRadians((i * 36.0) - 90.0)
        val x = center.x + (cos(angle) * r).toFloat()
        val y = center.y + (sin(angle) * r).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path = path, color = color)
}

private fun DrawScope.drawDominatingLionHead() {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val unit = size.minDimension / 2f

    // 1. Spiky Radiant Golden Mane (outer crown spikes)
    val manePath = Path()
    val spikes = 16
    for (i in 0 until spikes * 2) {
        val isTip = i % 2 == 0
        val angle = Math.toRadians(i * (360.0 / (spikes * 2)) - 90.0)
        val r = if (isTip) unit * 0.98f else unit * 0.68f
        val x = cx + (cos(angle) * r).toFloat()
        val y = cy + (sin(angle) * r).toFloat()
        if (i == 0) manePath.moveTo(x, y) else manePath.lineTo(x, y)
    }
    manePath.close()
    drawPath(
        path = manePath,
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFD54F), Color(0xFFF59E0B), Color(0xFFB45309)),
            center = Offset(cx, cy),
            radius = unit
        )
    )
    drawPath(
        path = manePath,
        color = Color(0xFFFFF8E1).copy(alpha = 0.7f),
        style = Stroke(width = 3f)
    )

    // 2. Sculpted Lion Head Shield Face
    val facePath = Path().apply {
        moveTo(cx, cy - unit * 0.56f)
        lineTo(cx + unit * 0.44f, cy - unit * 0.36f)
        lineTo(cx + unit * 0.50f, cy + unit * 0.06f)
        lineTo(cx + unit * 0.28f, cy + unit * 0.48f)
        lineTo(cx, cy + unit * 0.62f)
        lineTo(cx - unit * 0.28f, cy + unit * 0.48f)
        lineTo(cx - unit * 0.50f, cy + unit * 0.06f)
        lineTo(cx - unit * 0.44f, cy - unit * 0.36f)
        close()
    }
    drawPath(
        path = facePath,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF2B1740), Color(0xFF140B21)),
            startY = cy - unit * 0.56f,
            endY = cy + unit * 0.62f
        )
    )
    drawPath(path = facePath, color = GameGoldBright, style = Stroke(width = 4.5f))

    // 3. Crown Crest atop forehead
    val crownPath = Path().apply {
        moveTo(cx - unit * 0.26f, cy - unit * 0.42f)
        lineTo(cx - unit * 0.20f, cy - unit * 0.66f)
        lineTo(cx - unit * 0.08f, cy - unit * 0.50f)
        lineTo(cx, cy - unit * 0.74f)
        lineTo(cx + unit * 0.08f, cy - unit * 0.50f)
        lineTo(cx + unit * 0.20f, cy - unit * 0.66f)
        lineTo(cx + unit * 0.26f, cy - unit * 0.42f)
        close()
    }
    drawPath(
        path = crownPath,
        brush = Brush.verticalGradient(listOf(Color(0xFFFFF59D), GameGoldBright, GameOrange))
    )

    // 4. Fierce Glowing Eyes (angled predator geometry)
    val leftEye = Path().apply {
        moveTo(cx - unit * 0.34f, cy - unit * 0.14f)
        lineTo(cx - unit * 0.09f, cy - unit * 0.04f)
        lineTo(cx - unit * 0.18f, cy + unit * 0.07f)
        lineTo(cx - unit * 0.32f, cy + unit * 0.01f)
        close()
    }
    val rightEye = Path().apply {
        moveTo(cx + unit * 0.34f, cy - unit * 0.14f)
        lineTo(cx + unit * 0.09f, cy - unit * 0.04f)
        lineTo(cx + unit * 0.18f, cy + unit * 0.07f)
        lineTo(cx + unit * 0.32f, cy + unit * 0.01f)
        close()
    }
    drawPath(leftEye, color = Color(0xFFFFF59D))
    drawPath(rightEye, color = Color(0xFFFFF59D))

    // 5. Golden Nose Bridge & Muzzle
    val noseBridge = Path().apply {
        moveTo(cx - unit * 0.07f, cy - unit * 0.06f)
        lineTo(cx + unit * 0.07f, cy - unit * 0.06f)
        lineTo(cx + unit * 0.11f, cy + unit * 0.18f)
        lineTo(cx, cy + unit * 0.27f)
        lineTo(cx - unit * 0.11f, cy + unit * 0.18f)
        close()
    }
    drawPath(noseBridge, color = GameGoldBright)

    // 6. Snarl / Roar Jaw Lines
    val jawPath = Path().apply {
        moveTo(cx - unit * 0.24f, cy + unit * 0.36f)
        lineTo(cx, cy + unit * 0.29f)
        lineTo(cx + unit * 0.24f, cy + unit * 0.36f)
        lineTo(cx, cy + unit * 0.49f)
        close()
    }
    drawPath(jawPath, color = GameOrangeBright.copy(alpha = 0.85f))
    drawPath(jawPath, color = Color(0xFFFFF59D), style = Stroke(width = 3f))
}
