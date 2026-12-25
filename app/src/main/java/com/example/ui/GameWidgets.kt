package com.example.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.audio.SoundManager
import com.example.ui.theme.CardLip
import com.example.ui.theme.CardStroke
import com.example.ui.theme.CardWhite
import com.example.ui.theme.GameGoldBright
import com.example.ui.theme.GameOrange
import com.example.ui.theme.GameOrangeBright
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.SkyBottom
import com.example.ui.theme.SkyMid
import com.example.ui.theme.SkyTop
import kotlin.math.cos
import kotlin.math.sin

/**
 * Atmospheric dark crimson-obsidian gaming launcher backdrop with subtle
 * animated ember glows and floating golden-crimson particles so every menu feels alive.
 */
@Composable
fun GameBackdrop(
    modifier: Modifier = Modifier,
    showEmbers: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val quality by com.example.data.GameSettings.graphicsQuality.collectAsState()
    val inf = rememberInfiniteTransition(label = "bg_ambient")
    val drift by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(12_000, easing = LinearEasing), RepeatMode.Restart),
        label = "ember_drift"
    )
    val glowPulse by inf.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(tween(4_200, easing = LinearEasing), RepeatMode.Reverse),
        label = "glow_pulse"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(SkyTop, SkyMid, SkyBottom),
                    start = Offset.Zero,
                    end = Offset(1200f, 900f)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val gScale = quality.glowScale

            // Soft crimson ambient spotlight top-left & warm gold rim bottom-right
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(GameOrange.copy(alpha = (0.19f * gScale).coerceAtMost(0.38f)), Color.Transparent),
                    center = Offset(w * 0.22f, h * 0.14f),
                    radius = w * 0.42f * glowPulse * gScale
                ),
                radius = w * 0.42f * glowPulse * gScale,
                center = Offset(w * 0.22f, h * 0.14f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(GameGoldBright.copy(alpha = (0.11f * gScale).coerceAtMost(0.24f)), Color.Transparent),
                    center = Offset(w * 0.84f, h * 0.78f),
                    radius = w * 0.36f * glowPulse * gScale
                ),
                radius = w * 0.36f * glowPulse * gScale,
                center = Offset(w * 0.84f, h * 0.78f)
            )

            // Diagonal volumetric light rays for High & Ultra graphics quality
            if (quality.ambientRays) {
                val rayAlpha = if (quality.bokehHalos) 0.085f else 0.045f
                val rayWidth = w * (if (quality.bokehHalos) 0.16f else 0.12f)
                val rayPositions = if (quality.bokehHalos) listOf(0.18f, 0.50f, 0.80f) else listOf(0.26f, 0.74f)
                rayPositions.forEachIndexed { idx, frac ->
                    val sway = sin((drift * 6.283f) + idx * 2.1f) * w * 0.03f
                    val topX = w * frac + sway
                    val rayBrush = Brush.linearGradient(
                        colors = listOf(
                            GameGoldBright.copy(alpha = rayAlpha * glowPulse),
                            GameOrangeBright.copy(alpha = rayAlpha * 0.35f),
                            Color.Transparent
                        ),
                        start = Offset(topX, 0f),
                        end = Offset(topX + w * 0.08f, h * 0.9f)
                    )
                    val path = androidx.compose.ui.graphics.Path().apply {
                        moveTo(topX - rayWidth * 0.3f, 0f)
                        lineTo(topX + rayWidth * 0.3f, 0f)
                        lineTo(topX + rayWidth * 1.1f, h)
                        lineTo(topX - rayWidth * 0.5f, h)
                        close()
                    }
                    drawPath(path, brush = rayBrush)
                }
            }

            if (showEmbers) {
                for (i in 0 until quality.emberCount) {
                    val baseX = ((i * 73) % 100) / 100f * w
                    val speed = 0.6f + (i % 4) * 0.25f
                    val yNorm = (1f - ((drift * speed + i * 0.17f) % 1f))
                    val x = baseX + sin((drift * 6.283f) + i) * (if (quality.bokehHalos) 28f else 20f)
                    val y = yNorm * h
                    val r = (1.5f + (i % 3) * (if (quality.bokehHalos) 1.35f else 1.0f)).dp.toPx()
                    val alpha = (sin(yNorm * Math.PI).toFloat() * (if (quality.bokehHalos) 0.64f else 0.42f)).coerceIn(0f, 0.72f)
                    val color = if (i % 2 == 0) GameOrangeBright else GameGoldBright
                    if (quality.bokehHalos) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(color.copy(alpha = alpha * 0.45f), Color.Transparent),
                                center = Offset(x, y),
                                radius = r * 3.6f
                            ),
                            radius = r * 3.6f,
                            center = Offset(x, y)
                        )
                    }
                    drawCircle(color = color.copy(alpha = alpha), radius = r, center = Offset(x, y))
                }

                // Crisp micro starlight sparkles (High & Ultra)
                for (s in 0 until quality.sparkleCount) {
                    val sx = ((s * 97 + 19) % 100) / 100f * w
                    val sy = ((s * 61 + 11) % 100) / 100f * h
                    val twinkle = (sin((drift * 6.283f * (1.2f + (s % 3) * 0.6f)) + s * 1.3f) * 0.5f + 0.5f).coerceIn(0f, 1f)
                    val spR = (1.0f + (s % 2) * 0.8f).dp.toPx() * (0.6f + twinkle * 0.6f)
                    val spAlpha = twinkle * (if (quality.bokehHalos) 0.75f else 0.45f)
                    drawCircle(color = Color.White.copy(alpha = spAlpha), radius = spR, center = Offset(sx, sy))
                    if (quality.bokehHalos && s % 3 == 0) {
                        drawLine(
                            color = GameGoldBright.copy(alpha = spAlpha * 0.8f),
                            start = Offset(sx - spR * 2.6f, sy),
                            end = Offset(sx + spR * 2.6f, sy),
                            strokeWidth = 1.dp.toPx()
                        )
                        drawLine(
                            color = GameGoldBright.copy(alpha = spAlpha * 0.8f),
                            start = Offset(sx, sy - spR * 2.6f),
                            end = Offset(sx, sy + spR * 2.6f),
                            strokeWidth = 1.dp.toPx()
                        )
                    }
                }
            }

            // Cinematic depth vignette for High & Ultra
            if (quality.vignetteAlpha > 0.01f) {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = quality.vignetteAlpha)),
                        center = Offset(w * 0.5f, h * 0.48f),
                        radius = maxOf(w, h) * 0.72f
                    ),
                    size = size
                )
            }
        }
        content()
    }
}

/**
 * Dramatic animated battle-arena backdrop for the main Home screen:
 * continuous sweeping war-light shafts, flickering forge glow behind distant jagged ridges,
 * subtle animated blade/energy clash arcs, and rising embers/ash drifting smoothly with zero pause.
 */
@Composable
fun BattleArenaBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val quality by com.example.data.GameSettings.graphicsQuality.collectAsState()
    val inf = rememberInfiniteTransition(label = "battle_arena_bg")
    val drift by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(11_000, easing = LinearEasing), RepeatMode.Restart),
        label = "battle_drift"
    )
    val phase by inf.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2.0).toFloat(),
        animationSpec = infiniteRepeatable(tween(6_200, easing = LinearEasing), RepeatMode.Restart),
        label = "battle_phase"
    )
    val slashPhase by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(4_800, easing = LinearEasing), RepeatMode.Restart),
        label = "battle_slash"
    )
    val pulse = 0.78f + 0.22f * ((sin(phase) + 1f) * 0.5f)
    val sway = sin(phase)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF140508),
                        Color(0xFF28080E),
                        Color(0xFF3A0F12),
                        Color(0xFF1D070A),
                        Color(0xFF0C0305)
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val gScale = quality.glowScale

            // Deep glowing war-horizon inferno behind distant battleground ridges
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFF5A1F).copy(alpha = (0.30f * pulse * gScale).coerceAtMost(0.45f)),
                        Color(0xFFB91C1C).copy(alpha = (0.18f * pulse * gScale).coerceAtMost(0.30f)),
                        Color.Transparent
                    ),
                    center = Offset(w * (0.5f + sway * 0.06f), h * 0.96f),
                    radius = w * 0.62f
                ),
                radius = w * 0.62f,
                center = Offset(w * (0.5f + sway * 0.06f), h * 0.96f)
            )

            // Secondary opposing steel-blue / amber battle clash glow at left & right flanks
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF3B82F6).copy(alpha = 0.14f * pulse), Color.Transparent),
                    center = Offset(w * 0.08f, h * 0.36f),
                    radius = w * 0.34f
                ),
                radius = w * 0.34f,
                center = Offset(w * 0.08f, h * 0.36f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(GameGoldBright.copy(alpha = 0.16f * pulse), Color.Transparent),
                    center = Offset(w * 0.92f, h * 0.28f),
                    radius = w * 0.34f
                ),
                radius = w * 0.34f,
                center = Offset(w * 0.92f, h * 0.28f)
            )

            // Sweeping battlefield spotlight rays (continuous smooth linear sweep)
            val rayX = w * slashPhase
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color(0x18FF8A4C),
                        Color(0x22FFD166),
                        Color.Transparent
                    ),
                    start = Offset(rayX, 0f),
                    end = Offset(rayX + w, 0f),
                    tileMode = TileMode.Repeated
                )
            )

            // Distant jagged fortress/battlefield ridge silhouette
            val ridge = androidx.compose.ui.graphics.Path().apply {
                moveTo(0f, h)
                lineTo(0f, h * 0.80f)
                lineTo(w * 0.08f, h * 0.72f)
                lineTo(w * 0.14f, h * 0.76f)
                lineTo(w * 0.22f, h * 0.66f)
                lineTo(w * 0.29f, h * 0.77f)
                lineTo(w * 0.38f, h * 0.73f)
                lineTo(w * 0.45f, h * 0.82f)
                lineTo(w * 0.56f, h * 0.79f)
                lineTo(w * 0.65f, h * 0.69f)
                lineTo(w * 0.72f, h * 0.75f)
                lineTo(w * 0.80f, h * 0.67f)
                lineTo(w * 0.89f, h * 0.76f)
                lineTo(w * 0.95f, h * 0.71f)
                lineTo(w, h * 0.79f)
                lineTo(w, h)
                close()
            }
            drawPath(
                path = ridge,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF1F090C).copy(alpha = 0.78f), Color(0xFF0A0203)),
                    startY = h * 0.66f,
                    endY = h
                )
            )
            // Subtle molten rim line along ridge crest
            drawPath(
                path = ridge,
                color = Color(0xFFFF7A3D).copy(alpha = 0.16f * pulse),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.4.dp.toPx())
            )

            // Dynamic drifting battle energy slash streaks across sky
            val streakCount = 4
            for (s in 0 until streakCount) {
                val t = (slashPhase + s * 0.25f) % 1f
                val sx = w * (-0.15f + t * 1.35f)
                val sy = h * (0.20f + s * 0.16f)
                val len = w * 0.14f
                val alpha = (sin(t * Math.PI).toFloat() * 0.28f).coerceIn(0f, 0.28f)
                drawLine(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            (if (s % 2 == 0) GameGoldBright else Color(0xFFFF6B4A)).copy(alpha = alpha),
                            Color.Transparent
                        ),
                        start = Offset(sx - len, sy + len * 0.18f),
                        end = Offset(sx, sy)
                    ),
                    start = Offset(sx - len, sy + len * 0.18f),
                    end = Offset(sx, sy),
                    strokeWidth = 1.8.dp.toPx()
                )
            }

            // Rising battlefield embers & sparks
            val emberTotal = maxOf(14, quality.emberCount)
            for (i in 0 until emberTotal) {
                val baseX = ((i * 67 + 13) % 100) / 100f * w
                val speed = 0.7f + (i % 4) * 0.28f
                val yNorm = 1f - ((drift * speed + i * 0.13f) % 1f)
                val x = baseX + sin((drift * Math.PI * 2.0).toFloat() + i * 1.4f) * 24f
                val y = yNorm * h
                val r = (1.3f + (i % 3) * 1.0f).dp.toPx()
                val alpha = (sin(yNorm * Math.PI).toFloat() * 0.78f).coerceIn(0f, 0.78f)
                val emberColor = when (i % 3) {
                    0 -> Color(0xFFFFD166)
                    1 -> Color(0xFFFF6B35)
                    else -> Color(0xFFFFA84D)
                }
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(emberColor.copy(alpha = alpha * 0.45f), Color.Transparent),
                        center = Offset(x, y),
                        radius = r * 3.2f
                    ),
                    radius = r * 3.2f,
                    center = Offset(x, y)
                )
                drawCircle(color = emberColor.copy(alpha = alpha), radius = r, center = Offset(x, y))
            }

            // Drifting smoky battlefield haze bands near bottom
            val hazeX = w * drift
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color(0x20FF6B35),
                        Color(0x16B91C1C),
                        Color.Transparent
                    ),
                    start = Offset(hazeX, h * 0.7f),
                    end = Offset(hazeX + w, h * 0.7f),
                    tileMode = TileMode.Repeated
                ),
                topLeft = Offset(0f, h * 0.68f),
                size = androidx.compose.ui.geometry.Size(w, h * 0.32f)
            )

            // Crisp cinematic frame vignette
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.42f)),
                    center = Offset(w * 0.5f, h * 0.48f),
                    radius = maxOf(w, h) * 0.74f
                ),
                size = size
            )
        }
        content()
    }
}

/**
 * Reusable nameplate banner that places the equipped Mythic Cosmic Planet background
 * BEHIND/UNDER the player's name while keeping text clearly centered past the planet ring.
 */
@Composable
fun PlayerNameplate(
    nameBgCosmeticId: String?,
    bannerHeight: Dp = 40.dp,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val bgSpec = remember(nameBgCosmeticId) { com.example.data.NameBackgroundCosmetic.fromId(nameBgCosmeticId) }
    if (bgSpec == null) {
        Box(modifier = modifier, contentAlignment = Alignment.CenterStart, content = content)
    } else {
        val inf = rememberInfiniteTransition(label = "nameplate_pink_green_sheen")
        val sheenShift by inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(2_800, easing = LinearEasing), RepeatMode.Restart),
            label = "nameplate_sheen_shift"
        )
        Box(
            modifier = modifier.height(bannerHeight),
            contentAlignment = Alignment.CenterStart
        ) {
            androidx.compose.foundation.Image(
                painter = androidx.compose.ui.res.painterResource(id = com.example.R.drawable.name_bg_cosmic_planet),
                contentDescription = bgSpec.title,
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.matchParentSize()
            )
            // Subtle continuous pink-to-green light gradient sweeping seamlessly left to right across the banner strip
            Canvas(
                modifier = Modifier
                    .matchParentSize()
                    .padding(
                        start = bannerHeight * 0.68f,
                        end = bannerHeight * 0.28f,
                        top = bannerHeight * 0.20f,
                        bottom = bannerHeight * 0.20f
                    )
                    .clip(RoundedCornerShape(50))
            ) {
                val w = size.width
                val sx = w * sheenShift
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0x4DF472B6), // soft pink
                            Color(0x454ADE80), // soft green
                            Color.Transparent
                        ),
                        start = Offset(sx, 0f),
                        end = Offset(sx + w, 0f),
                        tileMode = TileMode.Repeated
                    )
                )
            }
            // Keep player name neatly positioned inside the flat cosmic purple-blue strip (past the left planet ring!)
            Box(
                modifier = Modifier
                    .padding(
                        start = bannerHeight * 0.90f,
                        end = bannerHeight * 0.42f,
                        bottom = bannerHeight * 0.04f
                    ),
                contentAlignment = Alignment.CenterStart,
                content = content
            )
        }
    }
}

@Composable
fun OrangeGradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    height: Dp = 50.dp,
    cornerRadius: Dp = 14.dp
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.96f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "orange_btn_scale"
    )
    val shape = RoundedCornerShape(cornerRadius)
    val brush = if (enabled) {
        Brush.horizontalGradient(listOf(GameOrangeBright, GameOrange))
    } else {
        Brush.horizontalGradient(listOf(Color(0xFF473533), Color(0xFF382726)))
    }

    Box(
        modifier = modifier
            .height(height)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (enabled && !pressed) 10.dp else 2.dp,
                shape = shape,
                ambientColor = GameOrange.copy(alpha = 0.55f),
                spotColor = GameOrange.copy(alpha = 0.55f)
            )
            .clip(shape)
            .background(brush)
            .border(1.dp, if (enabled) Color.White.copy(alpha = 0.22f) else CardStroke, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = Color.White),
                enabled = enabled,
                onClick = {
                    SoundManager.playTap()
                    onClick()
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(7.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.titleSmall,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ArcadeButton(
    text: String,
    onClick: () -> Unit,
    containerColor: Color,
    lipColor: Color,
    modifier: Modifier = Modifier,
    contentColor: Color = Color.White,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    height: Dp = 50.dp
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val lipHeight by animateDpAsState(
        targetValue = if (pressed || !enabled) 1.dp else 3.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "arcade_lip"
    )
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.97f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "arcade_scale"
    )
    val shape = RoundedCornerShape(14.dp)
    val effectiveColor = if (enabled) containerColor else Color(0xFF3E2D2C)
    val effectiveLip = if (enabled) lipColor else Color(0xFF281C1B)

    Box(
        modifier = modifier
            .height(height + 3.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = Color.White),
                enabled = enabled,
                onClick = {
                    SoundManager.playTap()
                    onClick()
                }
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .align(Alignment.BottomCenter)
                .clip(shape)
                .background(effectiveLip)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .offset(y = (3.dp - lipHeight))
                .clip(shape)
                .background(effectiveColor)
                .border(1.dp, Color.White.copy(alpha = 0.16f), shape),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 14.dp)
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(7.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleSmall,
                    color = contentColor,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun GameCard(
    modifier: Modifier = Modifier,
    containerColor: Color = CardWhite,
    borderColor: Color = CardStroke,
    lipColor: Color = CardLip,
    cornerRadius: Dp = 20.dp,
    contentPadding: Dp = 14.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        shape = shape,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 6.dp,
        modifier = modifier
            .shadow(
                elevation = 8.dp,
                shape = shape,
                ambientColor = lipColor.copy(alpha = 0.55f),
                spotColor = GameOrange.copy(alpha = 0.12f)
            )
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content
        )
    }
}

@Composable
fun AvatarBadge(
    name: String,
    photoUrl: String?,
    size: Dp = 44.dp,
    ringColor: Color = GameOrangeBright,
    bgColor: Color = GameOrange,
    borderStyleId: String? = null
) {
    val initial = name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "P"
    val borderSpec = remember(borderStyleId) { com.example.data.BorderCosmetic.fromId(borderStyleId) }
    val spinAngle = if (borderSpec != null) {
        val inf = rememberInfiniteTransition(label = "border_spin_${borderSpec.id}")
        val a by inf.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                tween(if (borderSpec.priceDiamond >= 500L) 2600 else 4200, easing = LinearEasing),
                RepeatMode.Restart
            ),
            label = "border_angle"
        )
        a
    } else 0f

    val ringPad = if (borderSpec != null) 3.dp else 2.dp
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (borderSpec != null) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = ringPad.toPx() * 1.15f
                drawCircle(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            borderSpec.primaryColor,
                            borderSpec.secondaryColor,
                            Color.White.copy(alpha = 0.85f),
                            borderSpec.primaryColor
                        ),
                        center = center
                    ),
                    radius = (this.size.minDimension / 2f) - stroke / 2f,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke)
                )
                // Rotating orbital sparkles on mythic / legend borders
                val pips = if (borderSpec.priceDiamond >= 500L) 6 else if (borderSpec.priceDiamond >= 200L) 4 else 2
                val rad = (this.size.minDimension / 2f) - stroke * 0.45f
                for (i in 0 until pips) {
                    val deg = spinAngle + (360f / pips) * i
                    val r = Math.toRadians(deg.toDouble())
                    val px = center.x + (cos(r) * rad).toFloat()
                    val py = center.y + (sin(r) * rad).toFloat()
                    drawCircle(
                        color = if (i % 2 == 0) Color.White else borderSpec.secondaryColor,
                        radius = (stroke * 0.42f).coerceAtLeast(2f),
                        center = Offset(px, py)
                    )
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(ringColor)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(ringPad)
                .clip(CircleShape)
                .background(bgColor),
            contentAlignment = Alignment.Center
        ) {
            // Fallback initial always sits behind the Google photo while loading or if offline
            Text(
                text = initial,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold
            )
            if (!photoUrl.isNullOrBlank()) {
                val context = LocalContext.current
                val request = remember(photoUrl) {
                    ImageRequest.Builder(context)
                        .data(photoUrl)
                        .crossfade(true)
                        .build()
                }
                AsyncImage(
                    model = request,
                    contentDescription = "Foto profil $name",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                )
            }
        }
    }
}

@Composable
fun StyledPlayerName(
    text: String,
    colorCosmeticId: String?,
    style: androidx.compose.ui.text.TextStyle,
    modifier: Modifier = Modifier,
    fallbackColor: Color = InkPrimary,
    fontWeight: FontWeight = FontWeight.Black,
    maxLines: Int = 1,
    overflow: TextOverflow = TextOverflow.Ellipsis
) {
    val spec = remember(colorCosmeticId) { com.example.data.NameColorCosmetic.fromId(colorCosmeticId) }
    if (spec == null) {
        Text(
            text = text,
            style = style,
            color = fallbackColor,
            fontWeight = fontWeight,
            maxLines = maxLines,
            overflow = overflow,
            modifier = modifier
        )
    } else {
        val isMythic = spec.rarityLabel == "MYTHIC"
        val isLegend = spec.rarityLabel == "LEGEND"
        val isEpic = spec.rarityLabel == "EPIC"
        val isRare = spec.rarityLabel == "RARE"

        if (isRare) {
            // RARE: strictly static solid red with ZERO animation or glow
            Box(modifier = modifier, contentAlignment = Alignment.CenterStart) {
                Text(
                    text = text,
                    style = style,
                    color = Color(0xFFEF4444),
                    fontWeight = fontWeight,
                    maxLines = maxLines,
                    overflow = overflow
                )
            }
            return
        }

        // EPIC / LEGEND / MYTHIC animated glowing light (MYTHIC adds delicate drifting snow sparkles!)
        val speedMs = when {
            isMythic -> 1_350
            isLegend -> 2_100
            else -> 2_900 // EPIC
        }
        val glowBlur = when {
            isMythic -> 20f
            isLegend -> 14f
            else -> 9f // EPIC
        }
        val glowAlpha = when {
            isMythic -> 0.85f
            isLegend -> 0.62f
            else -> 0.45f // EPIC
        }

        val tileW = if (isMythic) 360f else 320f
        val inf = rememberInfiniteTransition(label = "name_glow_${spec.id}")
        val shift by inf.animateFloat(
            initialValue = 0f,
            targetValue = tileW,
            animationSpec = infiniteRepeatable(tween(speedMs, easing = LinearEasing), RepeatMode.Restart),
            label = "name_shift"
        )
        val pulsePhase by inf.animateFloat(
            initialValue = 0f,
            targetValue = (Math.PI * 2.0).toFloat(),
            animationSpec = infiniteRepeatable(
                tween(if (isMythic) 1_600 else 2_400, easing = LinearEasing),
                RepeatMode.Restart
            ),
            label = "name_pulse_phase"
        )
        val minPulse = if (isMythic) 0.78f else 0.86f
        val pulse = minPulse + (1f - minPulse) * ((sin(pulsePhase) + 1f) * 0.5f)

        val snowDrift = if (isMythic) {
            inf.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(tween(3_200, easing = LinearEasing), RepeatMode.Restart),
                label = "mythic_snow_drift"
            ).value
        } else 0f

        val mythicColors = remember {
            listOf(
                Color(0xFFFFE082),
                Color(0xFFFFB7C5),
                Color(0xFFFFFFFF),
                Color(0xFF9BE7FF),
                Color(0xFFE1BEE7),
                Color(0xFFFFF8E1),
                Color(0xFFFFE082)
            )
        }
        val animatedColors = remember(spec.colors) { spec.colors + spec.colors.first() }

        Box(modifier = modifier, contentAlignment = Alignment.CenterStart) {
            Text(
                text = text,
                style = if (isMythic) {
                    // Seamless continuous left-to-right light shimmer wave
                    style.copy(
                        brush = Brush.linearGradient(
                            colors = mythicColors,
                            start = Offset(shift, 0f),
                            end = Offset(shift + tileW, 0f),
                            tileMode = TileMode.Repeated
                        ),
                        shadow = androidx.compose.ui.graphics.Shadow(
                            color = Color(0xFFFFD54F).copy(alpha = (glowAlpha * pulse).coerceIn(0f, 1f)),
                            offset = Offset.Zero,
                            blurRadius = glowBlur * pulse
                        )
                    )
                } else {
                    style.copy(
                        brush = Brush.linearGradient(
                            colors = animatedColors,
                            start = Offset(shift, 0f),
                            end = Offset(shift + tileW, 0f),
                            tileMode = TileMode.Repeated
                        ),
                        shadow = androidx.compose.ui.graphics.Shadow(
                            color = spec.colors.first().copy(alpha = (glowAlpha * pulse).coerceIn(0f, 1f)),
                            offset = Offset.Zero,
                            blurRadius = glowBlur * pulse
                        )
                    )
                },
                fontWeight = fontWeight,
                maxLines = maxLines,
                overflow = overflow
            )

            // Luxury delicate drifting snow sparkles strictly for MYTHIC names
            if (isMythic) {
                val flakes = remember {
                    listOf(
                        Triple(0.06f, 0.08f, 1.35f),
                        Triple(0.14f, 0.56f, 0.90f),
                        Triple(0.24f, 0.24f, 1.25f),
                        Triple(0.35f, 0.72f, 1.00f),
                        Triple(0.46f, 0.16f, 1.45f),
                        Triple(0.56f, 0.62f, 0.85f),
                        Triple(0.67f, 0.30f, 1.30f),
                        Triple(0.77f, 0.80f, 0.95f),
                        Triple(0.86f, 0.14f, 1.20f),
                        Triple(0.94f, 0.52f, 1.10f),
                        Triple(0.30f, 0.42f, 0.80f),
                        Triple(0.61f, 0.06f, 1.15f),
                        Triple(0.81f, 0.40f, 0.88f),
                        Triple(0.19f, 0.88f, 1.05f)
                    )
                }
                Canvas(modifier = Modifier.matchParentSize()) {
                    val w = size.width
                    val h = size.height
                    flakes.forEachIndexed { idx, (fx, fy, radDp) ->
                        val t = (snowDrift + idx * 0.19f) % 1f
                        val x = ((fx + t * 0.18f + sin((t * Math.PI * 2.0 + idx).toFloat()) * 0.03f) % 1f) * w
                        val y = ((fy + t * 1.0f) % 1f) * h
                        val edgeFade = sin(t * Math.PI).toFloat().coerceIn(0f, 1f)
                        val twinkle = (0.5f + 0.5f * sin(pulsePhase + idx * 1.7f)).coerceIn(0f, 1f)
                        val alpha = (0.28f + twinkle * 0.72f) * edgeFade
                        val r = radDp.dp.toPx() * (0.72f + 0.36f * twinkle)
                        val tint = when (idx % 3) {
                            0 -> Color.White
                            1 -> Color(0xFFE0F2FE)
                            else -> Color(0xFFFFF8E1)
                        }
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(tint.copy(alpha = alpha * 0.65f), Color.Transparent),
                                center = Offset(x, y),
                                radius = r * 2.6f
                            ),
                            radius = r * 2.6f,
                            center = Offset(x, y)
                        )
                        drawCircle(
                            color = tint.copy(alpha = alpha),
                            radius = r * 0.72f,
                            center = Offset(x, y)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GameStatChip(
    icon: ImageVector,
    label: String,
    value: String,
    tint: Color,
    bgColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        border = BorderStroke(1.dp, tint.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(16.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = InkPrimary,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = tint,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}
