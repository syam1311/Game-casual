package com.example.ui

import android.app.ActivityManager
import android.content.Context
import android.hardware.display.DisplayManager
import android.view.Display
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.InkSecondary
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class DeviceLoadingProfile(
    val durationMs: Long,
    val tierLabel: String
)

private fun measureDeviceLoadingProfile(context: Context): DeviceLoadingProfile {
    val am = context.getSystemService(ActivityManager::class.java)
    val memInfo = ActivityManager.MemoryInfo()
    am?.getMemoryInfo(memInfo)
    val totalRamGb = (memInfo.totalMem.toDouble() / (1024.0 * 1024.0 * 1024.0))
    val isLowRam = am?.isLowRamDevice == true
    val cores = Runtime.getRuntime().availableProcessors()
    val displayManager = context.getSystemService(DisplayManager::class.java)
    val refreshHz = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)?.mode?.refreshRate ?: 60f

    return when {
        !isLowRam && cores >= 8 && totalRamGb >= 5.5 -> DeviceLoadingProfile(
            durationMs = if (refreshHz >= 90f) 1_450L else 1_750L,
            tierLabel = "Performa Tinggi"
        )
        !isLowRam && cores >= 6 && totalRamGb >= 3.5 -> DeviceLoadingProfile(
            durationMs = 2_250L,
            tierLabel = "Performa Seimbang"
        )
        else -> DeviceLoadingProfile(
            durationMs = 3_250L,
            tierLabel = "Optimasi Perangkat"
        )
    }
}

private val PlatinumBright = Color(0xFFF8FAFC)
private val PlatinumLight = Color(0xFFE2E8F0)
private val PlatinumMid = Color(0xFF94A3B8)
private val PlatinumDark = Color(0xFF334155)
private val PlatinumDeep = Color(0xFF0F172A)
private val DiamondIce = Color(0xFFE0F2FE)
private val DiamondSky = Color(0xFFBAE6FD)
private val DiamondAzure = Color(0xFF38BDF8)
private val DiamondPearl = Color(0xFFEDE9FE)
private val DiamondSapphire = Color(0xFF1E3A5F)

private fun regularOctagonPath(cx: Float, cy: Float, radius: Float, rotationDeg: Float = 22.5f): Path {
    val path = Path()
    val rotRad = rotationDeg * PI / 180.0
    for (i in 0 until 8) {
        val ang = rotRad + i * (PI / 4.0)
        val x = cx + (cos(ang) * radius).toFloat()
        val y = cy + (sin(ang) * radius).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}

private fun royalCrestPath(cx: Float, cy: Float, r: Float): Path {
    // Elegant 8-point sculpted platinum diamond-shield silhouette
    val path = Path()
    val points = 16
    for (i in 0 until points) {
        val ang = (-PI / 2.0) + i * (2.0 * PI / points)
        val rad = when {
            i % 4 == 0 -> r * 1.00f      // Cardinal jewel peaks (N, E, S, W)
            i % 2 == 0 -> r * 0.90f      // Diagonal platinum bevel peaks
            else -> r * 0.77f            // Inner scalloped bevel notches
        }
        val x = cx + (cos(ang) * rad).toFloat()
        val y = cy + (sin(ang) * rad).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}

private fun DrawScope.drawStarGlint(center: Offset, radius: Float, alpha: Float, tint: Color = Color.White) {
    if (alpha <= 0.01f) return
    val inner = radius * 0.20f
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        lineTo(center.x + inner, center.y - inner)
        lineTo(center.x + radius, center.y)
        lineTo(center.x + inner, center.y + inner)
        lineTo(center.x, center.y + radius)
        lineTo(center.x - inner, center.y + inner)
        lineTo(center.x - radius, center.y)
        lineTo(center.x - inner, center.y - inner)
        close()
    }
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(tint.copy(alpha = alpha * 0.55f), Color.Transparent),
            center = center,
            radius = radius * 1.4f
        ),
        radius = radius * 1.4f,
        center = center
    )
    drawPath(path = path, color = Color.White.copy(alpha = alpha))
}

private fun DrawScope.drawMiniDiamond(center: Offset, rx: Float, ry: Float, alpha: Float = 1f) {
    val diamond = Path().apply {
        moveTo(center.x, center.y - ry)
        lineTo(center.x + rx, center.y)
        lineTo(center.x, center.y + ry)
        lineTo(center.x - rx, center.y)
        close()
    }
    drawPath(
        path = diamond,
        brush = Brush.linearGradient(
            colors = listOf(Color.White.copy(alpha = alpha), DiamondSky.copy(alpha = alpha), PlatinumMid.copy(alpha = alpha)),
            start = Offset(center.x - rx, center.y - ry),
            end = Offset(center.x + rx, center.y + ry)
        )
    )
    drawPath(
        path = Path().apply {
            moveTo(center.x, center.y - ry)
            lineTo(center.x + rx, center.y)
            lineTo(center.x, center.y)
            close()
        },
        color = Color.White.copy(alpha = 0.85f * alpha)
    )
    drawPath(
        path = Path().apply {
            moveTo(center.x, center.y)
            lineTo(center.x - rx, center.y)
            lineTo(center.x, center.y + ry)
            close()
        },
        color = DiamondSapphire.copy(alpha = 0.38f * alpha)
    )
    drawPath(
        path = diamond,
        color = Color.White.copy(alpha = 0.9f * alpha),
        style = Stroke(width = 0.7.dp.toPx(), join = StrokeJoin.Miter)
    )
}

/**
 * Ultra-luxury Platinum & Diamond Royal Crest with embossed raised 3D pop-out ("efek sembul").
 * Zero lightning bolts and zero orbiting balls — pure haute-jewelry platinum bevels,
 * precision-cut brilliant diamond centerpiece, soft emerging luminous aura, and subtle star glints.
 */
@Composable
fun LuxuryLogoCrest(
    size: Dp = 128.dp,
    modifier: Modifier = Modifier
) {
    val inf = rememberInfiniteTransition(label = "platinum_diamond_crest")

    // Smooth breathing embossed pop-out ("efek sembul")
    val sembulBreath by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(2_400, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "crest_sembul_breath"
    )

    // Continuous smooth emerging aura pulse ring
    val auraPulse by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(3_000, easing = LinearEasing),
            RepeatMode.Restart
        ),
        label = "crest_aura_pulse"
    )

    // Continuous diagonal platinum-diamond sheen sweep
    val sheenPhase by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(3_200, easing = LinearEasing),
            RepeatMode.Restart
        ),
        label = "crest_sheen_sweep"
    )

    // Subtle slow metallic rim light rotation
    val rimAngle by inf.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            tween(14_000, easing = LinearEasing),
            RepeatMode.Restart
        ),
        label = "crest_rim_angle"
    )

    // Gentle star-glint twinkle cycle
    val glintPhase by inf.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            tween(4_200, easing = LinearEasing),
            RepeatMode.Restart
        ),
        label = "crest_glint_phase"
    )

    val scale = 0.985f + sembulBreath * 0.050f

    Box(
        modifier = modifier.size(size + 44.dp),
        contentAlignment = Alignment.Center
    ) {
        // Layer 1: Soft embossed drop shadow + breathing platinum-diamond emerging aura ("efek sembul")
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val baseR = size.toPx() * 0.50f

            // Grounded deep 3D shadow directly beneath the lifted emblem
            val shadowCy = cy + (7.dp.toPx() + sembulBreath * 3.dp.toPx())
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.Black.copy(alpha = 0.56f + sembulBreath * 0.14f),
                        Color(0xFF020617).copy(alpha = 0.30f),
                        Color.Transparent
                    ),
                    center = Offset(cx, shadowCy),
                    radius = baseR * (1.16f + sembulBreath * 0.08f)
                ),
                radius = baseR * (1.16f + sembulBreath * 0.08f),
                center = Offset(cx, shadowCy)
            )

            // Soft luminous platinum-diamond bloom emerging from behind the crest
            val bloomR = baseR * (1.28f + sembulBreath * 0.14f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.24f + sembulBreath * 0.12f),
                        DiamondSky.copy(alpha = 0.20f + sembulBreath * 0.10f),
                        PlatinumMid.copy(alpha = 0.14f + sembulBreath * 0.06f),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = bloomR
                ),
                radius = bloomR,
                center = Offset(cx, cy)
            )

            // Two smooth expanding "sembul" aura rings gently emerging and dissipating
            listOf(0f, 0.5f).forEach { offset ->
                val t = (auraPulse + offset) % 1f
                val ringR = baseR * (0.94f + t * 0.44f)
                val ringAlpha = ((1f - t) * (1f - t)) * 0.42f * sin(t * PI).toFloat().coerceAtLeast(0f)
                if (ringAlpha > 0.005f) {
                    drawCircle(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                Color.White.copy(alpha = ringAlpha),
                                DiamondSky.copy(alpha = ringAlpha * 0.6f),
                                PlatinumLight.copy(alpha = ringAlpha),
                                DiamondPearl.copy(alpha = ringAlpha * 0.5f),
                                Color.White.copy(alpha = ringAlpha)
                            ),
                            center = Offset(cx, cy)
                        ),
                        radius = ringR,
                        center = Offset(cx, cy),
                        style = Stroke(width = (1.6f * (1f - t * 0.5f)).dp.toPx())
                    )
                }
            }
        }

        // Layer 2–5: Embossed 3D Platinum & Diamond Crest Body (breathing scale & subtle lift)
        Canvas(
            modifier = Modifier
                .size(size)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    translationY = -sembulBreath * 4.dp.toPx()
                    cameraDistance = 12f * density
                }
        ) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f
            val r = minOf(w, h) * 0.49f

            val outerShield = royalCrestPath(cx, cy, r)
            val bevelRim = royalCrestPath(cx, cy, r * 0.93f)
            val innerChamber = regularOctagonPath(cx, cy, r * 0.75f)
            val filigreeRingR = r * 0.64f

            // Thick dark sculpted under-bevel for embossed 3D thickness
            drawPath(
                path = royalCrestPath(cx, cy + 2.6.dp.toPx(), r * 1.005f),
                brush = Brush.verticalGradient(
                    colors = listOf(PlatinumDark, Color(0xFF0A0F1A), Color.Black)
                )
            )

            // Outer sculpted Platinum metallic frame
            drawPath(
                path = outerShield,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White,
                        PlatinumLight,
                        PlatinumMid,
                        PlatinumDark,
                        PlatinumLight,
                        PlatinumBright,
                        PlatinumMid,
                        PlatinumDark
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(w, h)
                )
            )

            // Rotating specular sheen around the platinum bevel edge
            rotate(degrees = rimAngle, pivot = Offset(cx, cy)) {
                drawPath(
                    path = outerShield,
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.75f),
                            DiamondSky.copy(alpha = 0.40f),
                            Color.Transparent,
                            Color.White.copy(alpha = 0.60f),
                            Color.Transparent
                        ),
                        center = Offset(cx, cy)
                    ),
                    style = Stroke(width = 2.6.dp.toPx(), join = StrokeJoin.Miter)
                )
            }

            // Inner stepped platinum bevel ring
            drawPath(
                path = bevelRim,
                brush = Brush.linearGradient(
                    colors = listOf(PlatinumDark, PlatinumLight, PlatinumDeep, PlatinumBright, PlatinumDark),
                    start = Offset(cx, cy - r),
                    end = Offset(cx, cy + r)
                )
            )

            // Fine dark channel framing the jewel chamber
            drawPath(
                path = regularOctagonPath(cx, cy, r * 0.80f),
                color = Color(0xFF060B14)
            )

            // Midnight Sapphire-Obsidian inner chamber so the diamond & platinum shine richly
            drawPath(
                path = innerChamber,
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF233554),
                        Color(0xFF101A2C),
                        Color(0xFF050A14)
                    ),
                    center = Offset(cx, cy - r * 0.08f),
                    radius = r * 0.82f
                )
            )

            // Engraved guilloché sunburst rays inside the chamber
            clipPath(innerChamber) {
                val rayCount = 24
                for (i in 0 until rayCount) {
                    val ang = i * (2.0 * PI / rayCount)
                    val endX = cx + (cos(ang) * r * 0.80f).toFloat()
                    val endY = cy + (sin(ang) * r * 0.80f).toFloat()
                    drawLine(
                        color = PlatinumLight.copy(alpha = if (i % 2 == 0) 0.14f else 0.06f),
                        start = Offset(cx, cy),
                        end = Offset(endX, endY),
                        strokeWidth = 0.8.dp.toPx()
                    )
                }
            }

            // Crisp double platinum filigree rim around the octagonal chamber
            drawPath(
                path = innerChamber,
                brush = Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.92f), PlatinumMid, Color.White.copy(alpha = 0.65f))
                ),
                style = Stroke(width = 1.6.dp.toPx(), join = StrokeJoin.Miter)
            )

            // Fine circular platinum dial ring & diamond-cut tick marks
            drawCircle(
                color = PlatinumLight.copy(alpha = 0.34f),
                radius = filigreeRingR,
                center = Offset(cx, cy),
                style = Stroke(width = 0.9.dp.toPx())
            )
            for (i in 0 until 8) {
                val ang = i * (PI / 4.0)
                val innerTick = filigreeRingR - 2.6.dp.toPx()
                val outerTick = filigreeRingR + 2.6.dp.toPx()
                drawLine(
                    color = Color.White.copy(alpha = 0.60f),
                    start = Offset(cx + (cos(ang) * innerTick).toFloat(), cy + (sin(ang) * innerTick).toFloat()),
                    end = Offset(cx + (cos(ang) * outerTick).toFloat(), cy + (sin(ang) * outerTick).toFloat()),
                    strokeWidth = 1.2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // Sculpted delicate platinum wings cradling the central diamond
            val wingColorBrush = Brush.linearGradient(
                colors = listOf(Color.White, PlatinumLight, PlatinumMid, PlatinumDark),
                start = Offset(cx - r * 0.56f, cy),
                end = Offset(cx + r * 0.56f, cy + r * 0.35f)
            )
            listOf(-1f, 1f).forEach { dir ->
                val wing = Path().apply {
                    moveTo(cx + dir * r * 0.22f, cy + r * 0.28f)
                    lineTo(cx + dir * r * 0.56f, cy + r * 0.04f)
                    lineTo(cx + dir * r * 0.50f, cy - r * 0.04f)
                    lineTo(cx + dir * r * 0.30f, cy + r * 0.14f)
                    close()
                }
                drawPath(path = wing, brush = wingColorBrush)
                drawPath(
                    path = wing,
                    color = Color.White.copy(alpha = 0.72f),
                    style = Stroke(width = 0.7.dp.toPx(), join = StrokeJoin.Miter)
                )

                val wingLower = Path().apply {
                    moveTo(cx + dir * r * 0.16f, cy + r * 0.38f)
                    lineTo(cx + dir * r * 0.46f, cy + r * 0.20f)
                    lineTo(cx + dir * r * 0.41f, cy + r * 0.13f)
                    lineTo(cx + dir * r * 0.21f, cy + r * 0.28f)
                    close()
                }
                drawPath(path = wingLower, brush = wingColorBrush)
            }

            // CENTERPIECE: Precision-cut Royal Brilliant Diamond
            val dw = r * 0.46f   // Half-width at girdle
            val dTop = cy - r * 0.34f
            val dGirdle = cy - r * 0.07f
            val dBottom = cy + r * 0.40f
            val tableHalfW = dw * 0.56f

            val topLeft = Offset(cx - tableHalfW, dTop)
            val topRight = Offset(cx + tableHalfW, dTop)
            val girdleL = Offset(cx - dw, dGirdle)
            val girdleML = Offset(cx - dw * 0.38f, dGirdle + r * 0.03f)
            val girdleMR = Offset(cx + dw * 0.38f, dGirdle + r * 0.03f)
            val girdleR = Offset(cx + dw, dGirdle)
            val culet = Offset(cx, dBottom)

            val diamondOutline = Path().apply {
                moveTo(topLeft.x, topLeft.y)
                lineTo(topRight.x, topRight.y)
                lineTo(girdleR.x, girdleR.y)
                lineTo(culet.x, culet.y)
                lineTo(girdleL.x, girdleL.y)
                close()
            }

            // Soft back glow right behind the diamond jewel
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        DiamondSky.copy(alpha = 0.42f + sembulBreath * 0.16f),
                        Color.White.copy(alpha = 0.16f),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = r * 0.56f
                ),
                radius = r * 0.56f,
                center = Offset(cx, cy)
            )

            // Crown table facet (brightest pure pearl-diamond surface)
            drawPath(
                path = Path().apply {
                    moveTo(topLeft.x, topLeft.y)
                    lineTo(topRight.x, topRight.y)
                    lineTo(girdleMR.x, girdleMR.y)
                    lineTo(girdleML.x, girdleML.y)
                    close()
                },
                brush = Brush.linearGradient(
                    colors = listOf(Color.White, DiamondIce, DiamondPearl, PlatinumLight),
                    start = topLeft,
                    end = girdleMR
                )
            )

            // Crown left bezel facet
            drawPath(
                path = Path().apply {
                    moveTo(topLeft.x, topLeft.y)
                    lineTo(girdleML.x, girdleML.y)
                    lineTo(girdleL.x, girdleL.y)
                    close()
                },
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFFFFFF), DiamondSky, PlatinumLight),
                    start = topLeft,
                    end = girdleL
                )
            )

            // Crown right bezel facet
            drawPath(
                path = Path().apply {
                    moveTo(topRight.x, topRight.y)
                    lineTo(girdleR.x, girdleR.y)
                    lineTo(girdleMR.x, girdleMR.y)
                    close()
                },
                brush = Brush.linearGradient(
                    colors = listOf(DiamondIce, PlatinumMid, DiamondAzure.copy(alpha = 0.72f)),
                    start = topRight,
                    end = girdleR
                )
            )

            // Pavilion far-left facet
            drawPath(
                path = Path().apply {
                    moveTo(girdleL.x, girdleL.y)
                    lineTo(girdleML.x, girdleML.y)
                    lineTo(culet.x, culet.y)
                    close()
                },
                brush = Brush.linearGradient(
                    colors = listOf(PlatinumLight, Color(0xFF93C5FD), DiamondSapphire),
                    start = girdleL,
                    end = culet
                )
            )

            // Pavilion center facet (crisp luminous core reflection)
            drawPath(
                path = Path().apply {
                    moveTo(girdleML.x, girdleML.y)
                    lineTo(girdleMR.x, girdleMR.y)
                    lineTo(culet.x, culet.y)
                    close()
                },
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White, DiamondSky, PlatinumLight, Color(0xFF60A5FA)),
                    startY = dGirdle,
                    endY = dBottom
                )
            )

            // Pavilion far-right facet (deep sapphire-platinum contrast for 3D cut depth)
            drawPath(
                path = Path().apply {
                    moveTo(girdleMR.x, girdleMR.y)
                    lineTo(girdleR.x, girdleR.y)
                    lineTo(culet.x, culet.y)
                    close()
                },
                brush = Brush.linearGradient(
                    colors = listOf(DiamondAzure.copy(alpha = 0.68f), PlatinumDark, DiamondSapphire),
                    start = girdleR,
                    end = culet
                )
            )

            // Crisp specular facet ridge lines inside the diamond
            val facetStroke = Color.White.copy(alpha = 0.88f)
            val facetW = 0.85.dp.toPx()
            drawLine(facetStroke, topLeft, girdleML, strokeWidth = facetW)
            drawLine(facetStroke, topRight, girdleMR, strokeWidth = facetW)
            drawLine(facetStroke, girdleL, girdleR, strokeWidth = facetW * 0.9f)
            drawLine(facetStroke, girdleML, culet, strokeWidth = facetW)
            drawLine(facetStroke, girdleMR, culet, strokeWidth = facetW)
            drawPath(
                path = diamondOutline,
                color = Color.White.copy(alpha = 0.95f),
                style = Stroke(width = 1.25.dp.toPx(), join = StrokeJoin.Miter)
            )

            // Crown top floating platinum micro-diamond crest peak
            val crownPeak = r * 0.89f
            drawMiniDiamond(Offset(cx, cy - crownPeak), rx = r * 0.085f, ry = r * 0.11f)
            drawMiniDiamond(Offset(cx, cy + crownPeak), rx = r * 0.070f, ry = r * 0.095f)
            drawMiniDiamond(Offset(cx - crownPeak, cy), rx = r * 0.095f, ry = r * 0.070f)
            drawMiniDiamond(Offset(cx + crownPeak, cy), rx = r * 0.095f, ry = r * 0.070f)

            // Glossy dome highlight + continuous diagonal platinum sheen sweep clipped inside shield
            clipPath(outerShield) {
                drawOval(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.White.copy(alpha = 0.22f), Color.Transparent),
                        startY = 0f,
                        endY = h * 0.44f
                    ),
                    topLeft = Offset(w * 0.14f, h * 0.06f),
                    size = Size(w * 0.72f, h * 0.34f)
                )

                // Smooth sheen passing diagonally across platinum & diamond with seamless offscreen buffer
                val sweepX = (-0.6f + sheenPhase * 2.2f) * w
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.18f),
                            DiamondIce.copy(alpha = 0.42f),
                            Color.White.copy(alpha = 0.22f),
                            Color.Transparent
                        ),
                        start = Offset(sweepX - w * 0.26f, 0f),
                        end = Offset(sweepX + w * 0.26f, h)
                    )
                )
            }

            // Delicate breathing 4-point star glints on diamond vertices (subtle jewelry sparkle)
            val g1 = ((sin(glintPhase) + 1f) * 0.5f).let { it * it }
            val g2 = ((sin(glintPhase + 2.1f) + 1f) * 0.5f).let { it * it }
            val g3 = ((sin(glintPhase + 4.2f) + 1f) * 0.5f).let { it * it }
            val g4 = ((sin(glintPhase + 1.0f) + 1f) * 0.5f).let { it * it }
            drawStarGlint(topLeft, radius = r * (0.09f + g1 * 0.08f), alpha = 0.35f + g1 * 0.65f, tint = DiamondIce)
            drawStarGlint(girdleR, radius = r * (0.07f + g2 * 0.07f), alpha = 0.25f + g2 * 0.65f, tint = Color.White)
            drawStarGlint(Offset(cx, cy - crownPeak), radius = r * (0.08f + g3 * 0.08f), alpha = 0.30f + g3 * 0.65f, tint = DiamondSky)
            drawStarGlint(culet, radius = r * (0.06f + g4 * 0.07f), alpha = 0.22f + g4 * 0.60f, tint = DiamondIce)
        }
    }
}

/**
 * Reusable luxury platinum-shimmer SYNTAK wordmark used across the intro splash,
 * all transition loading screens, and the sign-in screen.
 */
@Composable
fun SyntakWordmark(
    fontSize: androidx.compose.ui.unit.TextUnit = 54.sp,
    letterSpacing: androidx.compose.ui.unit.TextUnit = 12.sp,
    hairlineWidth: Dp = 190.dp,
    modifier: Modifier = Modifier
) {
    val inf = rememberInfiniteTransition(label = "syntak_wordmark_fx")
    val gradientSpan = 560f
    val sheenShift by inf.animateFloat(
        initialValue = 0f,
        targetValue = gradientSpan,
        animationSpec = infiniteRepeatable(tween(4_200, easing = LinearEasing), RepeatMode.Restart),
        label = "syntak_wordmark_sheen"
    )

    // Seamless luxury jewel-metallic gradient gliding continuously left to right
    val luxuryGradientBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFFCBD5E1), // Platinum Silver
            Color(0xFFFDE68A), // Champagne Gold
            Color(0xFFF5C2E7), // Rose Pearl
            Color.White,       // Pure Diamond White
            Color(0xFF7DD3FC), // Glacier Diamond Cyan
            Color(0xFFC4B5FD), // Royal Amethyst Pearl
            Color(0xFFCBD5E1)  // Platinum Silver (seamless wrap)
        ),
        start = Offset(sheenShift, 0f),
        end = Offset(sheenShift + gradientSpan, 0f),
        tileMode = TileMode.Repeated
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
    ) {
        Text(
            text = "SYNTAK",
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = fontSize,
                letterSpacing = letterSpacing,
                brush = luxuryGradientBrush,
                shadow = Shadow(
                    color = DiamondSky.copy(alpha = 0.42f),
                    offset = Offset(0f, 4f),
                    blurRadius = 26f
                )
            ),
            fontWeight = FontWeight.Black,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.testTag("loading_brand_title")
        )
    }
}

/**
 * Adaptive Loading Screen whose loading speed automatically scales with actual
 * hardware specs (RAM, CPU cores, low-RAM flag, and display refresh rate).
 */
@Composable
fun LoadingScreen(
    statusText: String? = null,
    isQuickTransition: Boolean = false,
    isIntroSplash: Boolean = false,
    minDurationMs: Long? = null,
    onLoadingFinished: () -> Unit
) {
    val context = LocalContext.current
    val deviceProfile = remember(context) { measureDeviceLoadingProfile(context) }
    val effectiveDurationMs = remember(deviceProfile.durationMs, isQuickTransition, isIntroSplash, minDurationMs) {
        when {
            minDurationMs != null -> minDurationMs
            isIntroSplash -> maxOf(deviceProfile.durationMs, 2_400L)
            isQuickTransition -> (deviceProfile.durationMs * 0.72f).toLong().coerceIn(1_200L, 1_900L)
            else -> deviceProfile.durationMs
        }
    }

    val revealAlpha = remember { Animatable(0f) }
    val revealScale = remember { Animatable(if (isIntroSplash) 0.90f else 0.86f) }
    var progress by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        revealAlpha.animateTo(1f, tween(if (isIntroSplash) 520 else 300, easing = FastOutSlowInEasing))
    }
    LaunchedEffect(Unit) {
        revealScale.animateTo(1f, tween(if (isIntroSplash) 700 else 380, easing = FastOutSlowInEasing))
    }
    LaunchedEffect(effectiveDurationMs) {
        val totalMs = effectiveDurationMs
        val tickMs = 24L
        var elapsed = 0L
        while (elapsed < totalMs) {
            delay(tickMs)
            elapsed += tickMs
            val linear = (elapsed.toFloat() / totalMs.toFloat()).coerceIn(0f, 1f)
            progress = 1f - (1f - linear) * (1f - linear)
        }
        progress = 1f
        delay(100L)
        onLoadingFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF06080F))
            .graphicsLayer { alpha = revealAlpha.value },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .graphicsLayer {
                    scaleX = revealScale.value
                    scaleY = revealScale.value
                }
                .padding(horizontal = 32.dp)
        ) {
            SyntakWordmark(
                fontSize = 54.sp,
                letterSpacing = 12.sp,
                hairlineWidth = 190.dp
            )

            // Slim refined platinum loading progress bar
            Box(
                modifier = Modifier
                    .padding(top = 6.dp)
                    .width(220.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFF1A2233))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.coerceIn(0.03f, 1f))
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.horizontalGradient(
                                listOf(PlatinumMid, PlatinumBright, DiamondSky, Color.White)
                            )
                        )
                )
            }

            if (!isIntroSplash) {
                Text(
                    text = "${statusText ?: "Menyiapkan Arena"} • ${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                    color = InkSecondary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
