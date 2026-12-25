package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundManager
import com.example.data.GlobalBroadcast
import com.example.ui.theme.GameGoldBright
import com.example.ui.theme.GameOrangeBright
import com.example.ui.theme.InkPrimary
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Transparent, BACKGROUND-FREE running marquee ticker text that glides smoothly
 * from the right edge to the left edge across the top of the screen when:
 * - A player purchases an item priced >= 500 Diamond, or
 * - A player reaches a Level milestone between 20 and 100.
 *
 * ZERO background fill, pill, card, or border — pure glowing floating text only.
 */
@Composable
fun TransparentMarqueeTicker(
    broadcast: GlobalBroadcast?,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (broadcast == null) return

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(top = 6.dp)
            .height(26.dp)
    ) {
        val density = LocalDensity.current
        val containerWidthPx = with(density) { maxWidth.toPx() }
        // Estimate text width generously so long messages always clear the left edge smoothly
        val estTextWidthPx = with(density) { (broadcast.message.length * 8.2f + 160f).dp.toPx() }
        val progress = remember(broadcast.id, broadcast.message) { Animatable(0f) }

        LaunchedEffect(broadcast.id, broadcast.message) {
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 8200, easing = LinearEasing)
            )
            onFinished()
        }

        val currentX = containerWidthPx - progress.value * (containerWidthPx + estTextWidthPx)
        val isPurchase = broadcast.type == "purchase"
        val primaryTint = if (isPurchase) Color(0xFFFFD84D) else Color(0xFF5CE1FF)
        val secondaryTint = if (isPurchase) Color(0xFFFF6B35) else Color(0xFFA78BFA)

        Text(
            text = broadcast.message,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Visible,
            style = TextStyle(
                brush = Brush.horizontalGradient(listOf(primaryTint, Color.White, secondaryTint)),
                fontSize = 14.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.4.sp,
                shadow = Shadow(
                    color = Color.Black.copy(alpha = 0.92f),
                    offset = Offset(1.5f, 2f),
                    blurRadius = 6f
                )
            ),
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset { IntOffset(currentX.roundToInt(), 0) }
                .testTag("global_marquee_ticker")
        )
    }
}

/**
 * Ultra-luxurious FULL-SCREEN celestial celebration broadcast to ALL players
 * (including the player who reached Level 120!) whenever someone attains
 * Level 120 — TRANSENDEN.
 */
@Composable
fun Level120TransendenOverlay(
    broadcast: GlobalBroadcast?,
    onDismiss: () -> Unit
) {
    LaunchedEffect(broadcast?.id) {
        if (broadcast != null) {
            SoundManager.playWinner()
            delay(6500L)
            onDismiss()
        }
    }

    AnimatedVisibility(
        visible = broadcast != null,
        enter = fadeIn(tween(380)) + scaleIn(initialScale = 0.88f, animationSpec = tween(420, easing = FastOutSlowInEasing)),
        exit = fadeOut(tween(420)) + scaleOut(targetScale = 1.06f, animationSpec = tween(380))
    ) {
        if (broadcast != null) {
            val inf = rememberInfiniteTransition(label = "lv120_celestial")
            val spin by inf.animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
                label = "mandala_spin"
            )
            val counterSpin by inf.animateFloat(
                initialValue = 360f,
                targetValue = 0f,
                animationSpec = infiniteRepeatable(tween(12000, easing = LinearEasing), RepeatMode.Restart),
                label = "mandala_counter"
            )
            val pulse by inf.animateFloat(
                initialValue = 0.9f,
                targetValue = 1.12f,
                animationSpec = infiniteRepeatable(tween(1300, easing = FastOutSlowInEasing), RepeatMode.Reverse),
                label = "crest_pulse"
            )
            val shimmer by inf.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Restart),
                label = "star_shimmer"
            )

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color(0xF53B1C06),
                                Color(0xFA1B0814),
                                Color(0xFC08020A)
                            )
                        )
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss
                    )
                    .testTag("level_120_fullscreen_overlay"),
                contentAlignment = Alignment.Center
            ) {
                val compact = maxHeight < 420.dp

                // Celestial Rotating Mandala, Rays & Golden Fireworks Canvas
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val maxR = size.minDimension * 0.62f

                    // Radiant central aura
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0x88FFD700),
                                Color(0x44FF6B35),
                                Color(0x22A855F7),
                                Color.Transparent
                            ),
                            center = Offset(cx, cy),
                            radius = maxR * 1.25f * pulse
                        ),
                        radius = maxR * 1.25f * pulse,
                        center = Offset(cx, cy)
                    )

                    // 24 Rotating Royal Sunburst Rays
                    for (i in 0 until 24) {
                        val deg = spin + i * 15f
                        val rad = deg * PI / 180.0
                        val len = if (i % 2 == 0) size.maxDimension * 0.65f else maxR * 1.15f
                        val endX = cx + (cos(rad) * len).toFloat()
                        val endY = cy + (sin(rad) * len).toFloat()
                        drawLine(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color(0x66FFE066),
                                    Color(0x22FF4D6D),
                                    Color.Transparent
                                ),
                                start = Offset(cx, cy),
                                end = Offset(endX, endY)
                            ),
                            start = Offset(cx, cy),
                            end = Offset(endX, endY),
                            strokeWidth = if (i % 2 == 0) 6f else 2.5f,
                            cap = StrokeCap.Round
                        )
                    }

                    // Concentric Sacred Geometry Rings
                    drawCircle(
                        brush = Brush.sweepGradient(
                            listOf(Color(0xFFFFD700), Color(0xFFFF4D6D), Color(0xFF00E5FF), Color(0xFFFFD700)),
                            center = Offset(cx, cy)
                        ),
                        radius = maxR * 0.72f,
                        center = Offset(cx, cy),
                        style = Stroke(width = 3.dp.toPx())
                    )
                    drawCircle(
                        color = Color(0x99FFE066),
                        radius = maxR * 0.86f,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.4.dp.toPx())
                    )

                    // Rotating 12-point outer celestial stars
                    for (i in 0 until 12) {
                        val a = (counterSpin + i * 30f) * PI / 180.0
                        val px = cx + (cos(a) * maxR * 0.86f).toFloat()
                        val py = cy + (sin(a) * maxR * 0.86f).toFloat()
                        drawStarBurst(
                            center = Offset(px, py),
                            radius = (if (i % 2 == 0) 11f else 7f) * pulse,
                            color = if (i % 2 == 0) Color(0xFFFFE066) else Color.White
                        )
                    }

                    // Floating Golden & Rose Firework Particles across the entire landscape screen
                    for (i in 0 until 34) {
                        val seedX = ((i * 37) % 100) / 100f
                        val seedY = ((i * 59) % 100) / 100f
                        val t = (shimmer + i * 0.13f) % 1f
                        val px = size.width * seedX + sin(t * 2f * PI.toFloat() + i) * 18f
                        val py = size.height * ((seedY + (1f - t) * 0.28f) % 1f)
                        val alpha = (sin(t * PI.toFloat()) * 0.95f).coerceIn(0f, 1f)
                        val col = when (i % 3) {
                            0 -> Color(0xFFFFD700)
                            1 -> Color(0xFFFF80AB)
                            else -> Color(0xFF7CE8FF)
                        }.copy(alpha = alpha)
                        drawStarBurst(
                            center = Offset(px, py),
                            radius = (5f + (i % 4) * 3f),
                            color = col
                        )
                    }
                }

                // Royal Center Showcase Crest (compact & fit-to-screen in landscape!)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 10.dp),
                    modifier = Modifier
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(horizontal = 24.dp, vertical = 10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0x552E1010),
                        border = BorderStroke(1.5.dp, GameGoldBright)
                    ) {
                        Text(
                            text = "✦ PENGUMUMAN GLOBAL • LEGENDA LAHIR ✦",
                            fontSize = if (compact) 10.sp else 11.5.sp,
                            color = Color(0xFFFFF099),
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.6.sp,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        // Exclusive Level 120 Tier Emblem
                        Box(
                            modifier = Modifier.graphicsLayer {
                                scaleX = pulse
                                scaleY = pulse
                            }
                        ) {
                            LevelTierEmblem(
                                level = 120,
                                size = if (compact) 74.dp else 94.dp,
                                animated = true,
                                showLevelTag = true
                            )
                        }

                        // Player Google Photo with Transcendent Dragon Frame
                        AvatarBadge(
                            name = broadcast.senderName.ifBlank { "Legenda" },
                            photoUrl = broadcast.senderPhotoUrl,
                            size = if (compact) 76.dp else 96.dp,
                            borderStyleId = "border_dragon_transcendent"
                        )
                    }

                    Text(
                        text = "TRANSENDEN • LEVEL 120",
                        style = TextStyle(
                            brush = Brush.horizontalGradient(
                                listOf(Color(0xFFFFF3B0), Color(0xFFFFD700), Color(0xFFFF6B81), Color(0xFF7CE8FF), Color(0xFFFFF3B0))
                            ),
                            fontSize = if (compact) 26.sp else 34.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 2.sp,
                            shadow = Shadow(
                                color = Color(0xAAFF9E00),
                                offset = Offset(0f, 0f),
                                blurRadius = 18f
                            )
                        ),
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = broadcast.senderName.ifBlank { "Petualang" },
                        fontSize = if (compact) 19.sp else 23.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = broadcast.message.ifBlank {
                            "${broadcast.senderName} telah mencapai puncak tertinggi SYNTAK — Level 120 TRANSENDEN!"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFFFEAB3),
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        maxLines = 2
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Surface(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(50),
                        color = Color(0x33FFD700),
                        border = BorderStroke(1.5.dp, GameGoldBright.copy(alpha = 0.85f))
                    ) {
                        Text(
                            text = "TUTUP",
                            fontSize = 11.5.sp,
                            color = InkPrimary,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.4.sp,
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawStarBurst(
    center: Offset,
    radius: Float,
    color: Color
) {
    val path = Path()
    for (i in 0 until 8) {
        val r = if (i % 2 == 0) radius else radius * 0.34f
        val angle = (i * 45.0 - 90.0) * PI / 180.0
        val x = center.x + (cos(angle) * r).toFloat()
        val y = center.y + (sin(angle) * r).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path = path, color = color)
}
