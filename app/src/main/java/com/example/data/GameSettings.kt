package com.example.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class GraphicsQuality(
    val id: String,
    val label: String,
    val emberCount: Int,
    val sparkleCount: Int,
    val glowScale: Float,
    val ambientRays: Boolean,
    val bokehHalos: Boolean,
    val vignetteAlpha: Float,
    val shimmerEnabled: Boolean
) {
    MEDIUM(
        id = "medium",
        label = "Medium",
        emberCount = 5,
        sparkleCount = 0,
        glowScale = 0.58f,
        ambientRays = false,
        bokehHalos = false,
        vignetteAlpha = 0.0f,
        shimmerEnabled = false
    ),
    HIGH(
        id = "high",
        label = "High",
        emberCount = 16,
        sparkleCount = 10,
        glowScale = 1.0f,
        ambientRays = true,
        bokehHalos = false,
        vignetteAlpha = 0.28f,
        shimmerEnabled = true
    ),
    ULTRA(
        id = "ultra",
        label = "Ultra",
        emberCount = 34,
        sparkleCount = 24,
        glowScale = 1.38f,
        ambientRays = true,
        bokehHalos = true,
        vignetteAlpha = 0.44f,
        shimmerEnabled = true
    );

    companion object {
        fun fromId(id: String?): GraphicsQuality = ULTRA
    }
}

/**
 * Game graphics are permanently locked to ULTRA HDR10-grade rendering across all devices.
 */
object GameSettings {
    private const val PREFS = "syntak_game_settings"
    private const val KEY_SHOW_FPS = "show_fps"

    private var prefs: SharedPreferences? = null

    private val _graphicsQuality = MutableStateFlow(GraphicsQuality.ULTRA)
    val graphicsQuality: StateFlow<GraphicsQuality> = _graphicsQuality.asStateFlow()

    private val _showFps = MutableStateFlow(false)
    val showFps: StateFlow<Boolean> = _showFps.asStateFlow()

    fun init(context: Context) {
        if (prefs != null) return
        prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        _graphicsQuality.value = GraphicsQuality.ULTRA
        _showFps.value = false
    }

    fun setGraphicsQuality(quality: GraphicsQuality) {
        _graphicsQuality.value = GraphicsQuality.ULTRA
    }

    fun setShowFps(enabled: Boolean) {
        _showFps.value = false
        prefs?.edit()?.putBoolean(KEY_SHOW_FPS, false)?.apply()
    }
}
