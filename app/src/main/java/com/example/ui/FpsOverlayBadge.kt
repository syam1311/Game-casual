package com.example.ui

import android.hardware.display.DisplayManager
import android.os.Build
import android.view.Display
import android.view.View
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

/**
 * Minimal, transparent, background-free green FPS readout placed at the top-right corner.
 * Automatically tracks the device's native refresh rate (60Hz / 90Hz / 120Hz / 144Hz+)
 * and requests high frame rate rendering so capable devices stay smooth at 120 FPS.
 */
@Composable
fun FpsOverlayBadge(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val view = LocalView.current
    val displayManager = remember(context) {
        context.applicationContext.getSystemService(DisplayManager::class.java)
    }

    val initialHz = remember(displayManager) {
        val display = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)
        val bestHz = display?.supportedModes?.maxOfOrNull { it.refreshRate } ?: display?.refreshRate ?: 60f
        (display?.refreshRate ?: bestHz).roundToInt().coerceAtLeast(30)
    }

    var displayHz by remember { mutableIntStateOf(initialHz) }
    var fps by remember { mutableIntStateOf(initialHz) }

    // Keep Compose view explicitly requesting the highest frame rate on API 35+
    DisposableEffect(view, displayManager) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
            view.requestedFrameRate = View.REQUESTED_FRAME_RATE_CATEGORY_HIGH
        }
        if (displayManager == null) return@DisposableEffect onDispose {}
        val listener = object : DisplayManager.DisplayListener {
            override fun onDisplayAdded(displayId: Int) = Unit
            override fun onDisplayRemoved(displayId: Int) = Unit
            override fun onDisplayChanged(displayId: Int) {
                if (displayId == Display.DEFAULT_DISPLAY) {
                    val hz = displayManager.getDisplay(Display.DEFAULT_DISPLAY)?.refreshRate?.roundToInt()
                    if (hz != null && hz > 0) displayHz = hz
                }
            }
        }
        displayManager.registerDisplayListener(listener, null)
        onDispose { displayManager.unregisterDisplayListener(listener) }
    }

    // Measure actual Compose frame rate in 400ms windows capped cleanly to device capability
    LaunchedEffect(Unit) {
        var windowStartNanos = 0L
        var frameCount = 0
        while (true) {
            withFrameNanos { frameTimeNanos ->
                if (windowStartNanos == 0L) {
                    windowStartNanos = frameTimeNanos
                    frameCount = 0
                } else {
                    frameCount++
                    val elapsedNanos = frameTimeNanos - windowStartNanos
                    if (elapsedNanos >= 400_000_000L) {
                        val measured = ((frameCount * 1_000_000_000.0) / elapsedNanos).roundToInt()
                        fps = measured.coerceIn(1, displayHz.coerceAtLeast(60))
                        windowStartNanos = frameTimeNanos
                        frameCount = 0
                    }
                }
            }
        }
    }

    Text(
        text = "FPS $fps",
        style = TextStyle(
            color = Color(0xFF00FF66),
            fontSize = 12.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 0.5.sp,
            shadow = Shadow(
                color = Color.Black.copy(alpha = 0.85f),
                offset = Offset(1f, 1.5f),
                blurRadius = 3f
            )
        ),
        modifier = modifier.testTag("fps_overlay_badge")
    )
}
