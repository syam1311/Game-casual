package com.example.live

import androidx.compose.runtime.Immutable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class LiveBroadcastStatus {
    STOPPED,
    LIVE,
    PAUSED
}

@Immutable
data class LiveStreamState(
    val status: LiveBroadcastStatus = LiveBroadcastStatus.STOPPED,
    val width: Int = 1920,
    val height: Int = 1080,
    val fps: Int = 60,
    val elapsedSeconds: Long = 0L,
    val isHardwareCapturing: Boolean = false,
    val lastSavedMessage: String? = null,
    val errorMessage: String? = null
) {
    val qualityLabel: String
        get() = "${height}p ${fps}fps"
}

/**
 * Process-wide state holder bridging LiveStreamService (MediaProjection 1080p 60fps)
 * with Jetpack Compose UI (Home header, Live horizontal list, and Match HUD).
 */
object LiveStreamController {
    private val _state = MutableStateFlow(LiveStreamState())
    val state: StateFlow<LiveStreamState> = _state.asStateFlow()

    fun setLive(width: Int, height: Int, fps: Int, hardwareActive: Boolean) {
        _state.update {
            it.copy(
                status = LiveBroadcastStatus.LIVE,
                width = width,
                height = height,
                fps = fps,
                isHardwareCapturing = hardwareActive,
                errorMessage = null
            )
        }
    }

    fun setPaused() {
        _state.update {
            if (it.status == LiveBroadcastStatus.STOPPED) it
            else it.copy(status = LiveBroadcastStatus.PAUSED)
        }
    }

    fun setResumed() {
        _state.update {
            if (it.status == LiveBroadcastStatus.STOPPED) it
            else it.copy(status = LiveBroadcastStatus.LIVE, errorMessage = null)
        }
    }

    fun setElapsedSeconds(seconds: Long) {
        _state.update { it.copy(elapsedSeconds = seconds) }
    }

    fun setStopped(savedMessage: String? = null, errorMessage: String? = null) {
        _state.value = LiveStreamState(
            status = LiveBroadcastStatus.STOPPED,
            width = 1920,
            height = 1080,
            fps = 60,
            elapsedSeconds = 0L,
            isHardwareCapturing = false,
            lastSavedMessage = savedMessage,
            errorMessage = errorMessage
        )
    }

    fun clearTransientMessages() {
        _state.update { it.copy(lastSavedMessage = null, errorMessage = null) }
    }
}
