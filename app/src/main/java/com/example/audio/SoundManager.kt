package com.example.audio

import android.content.Context
import android.content.SharedPreferences
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Lightweight procedural SFX engine using Android AudioTrack.
 * Generates distinct game sound effects only (no background music):
 * - playTap(): crisp short UI tap
 * - playMenuOpen(): airy crystalline dual-chime for opening menus/panels/tabs
 * - playMatchStart(): bold arena fanfare when launching Adventur / Multi Player / Turnamen
 * - playCorrect() / playWrong() / playTick() / playWinner() / playDiminator()
 */
object SoundManager {

    private const val PREFS_NAME = "edulegends_audio_prefs"
    private const val KEY_SFX_VOLUME = "sfx_volume"
    private const val SAMPLE_RATE = 22_050

    private var prefs: SharedPreferences? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val _sfxVolume = MutableStateFlow(0.8f)
    val sfxVolume: StateFlow<Float> = _sfxVolume.asStateFlow()

    fun init(context: Context) {
        if (prefs != null) return
        val p = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs = p
        _sfxVolume.value = p.getFloat(KEY_SFX_VOLUME, 0.8f).coerceIn(0f, 1f)
    }

    fun setSfxVolume(value: Float) {
        val clamped = value.coerceIn(0f, 1f)
        _sfxVolume.value = clamped
        prefs?.edit()?.putFloat(KEY_SFX_VOLUME, clamped)?.apply()
    }

    fun playTap() = Unit

    /** Silenced per player preference: only match start emits sound. */
    fun playMenuOpen() = Unit

    private var drumTrack: AudioTrack? = null
    @Volatile
    private var drumsPlaying: Boolean = false
    private val drumLock = Any()

    /** Start continuous looping war-drum cadence while loading any match mode. */
    fun startBattleDrums() {
        val vol = _sfxVolume.value
        if (vol <= 0.01f) return
        synchronized(drumLock) {
            if (drumsPlaying) return
            drumsPlaying = true
        }
        scope.launch {
            try {
                val pcm = synthesizeWarDrumsLoop(vol)
                val byteSize = pcm.size * 2
                val minBuf = AudioTrack.getMinBufferSize(
                    SAMPLE_RATE,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(byteSize)
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(pcm, 0, pcm.size)
                track.setLoopPoints(0, pcm.size, -1)
                val stillActive = synchronized(drumLock) {
                    if (!drumsPlaying) {
                        false
                    } else {
                        drumTrack?.run {
                            try { stop(); release() } catch (_: Throwable) {}
                        }
                        drumTrack = track
                        true
                    }
                }
                if (stillActive) {
                    track.play()
                } else {
                    track.release()
                }
            } catch (_: Throwable) {
                synchronized(drumLock) { drumsPlaying = false }
            }
        }
    }

    /** Stop the looping war-drum cadence once the match screen is opened or canceled. */
    fun stopBattleDrums() {
        val track = synchronized(drumLock) {
            drumsPlaying = false
            val t = drumTrack
            drumTrack = null
            t
        }
        if (track != null) {
            try {
                track.stop()
                track.release()
            } catch (_: Throwable) {
                // Ignore audio cleanup errors on muted/headless environments
            }
        }
    }

    private var resultTrack: AudioTrack? = null
    private val resultLock = Any()

    /** Triggered alongside match entry; delegates to looping war drums so sound matches loading duration. */
    fun playMatchStart() = startBattleDrums()

    fun playCorrect() = Unit

    fun playWrong() = Unit

    fun playTick() = Unit

    fun playWinner() = playVictory()

    /** Stop any active victory/defeat fanfare cleanly. */
    fun stopResultSfx() {
        val track = synchronized(resultLock) {
            val t = resultTrack
            resultTrack = null
            t
        }
        if (track != null) {
            try {
                track.stop()
                track.release()
            } catch (_: Throwable) {
                // Ignore audio cleanup errors
            }
        }
    }

    /** Epic orchestral Victory fanfare inspired by Honor of Kings (brass, timpani, cymbal, harp arpeggio). */
    fun playVictory() {
        val vol = _sfxVolume.value
        if (vol <= 0.01f) return
        stopBattleDrums()
        playOneShotResultTrack { synthesizeVictoryFanfare(vol) }
    }

    /** Dramatic solemn Defeat dirge inspired by Honor of Kings (nexus drop, bronze gong, low minor brass). */
    fun playDefeat() {
        val vol = _sfxVolume.value
        if (vol <= 0.01f) return
        stopBattleDrums()
        playOneShotResultTrack { synthesizeDefeatDirge(vol) }
    }

    fun playDiminator() = Unit

    private fun playOneShotResultTrack(builder: () -> ShortArray) {
        stopResultSfx()
        scope.launch {
            try {
                val pcm = builder()
                val byteSize = pcm.size * 2
                val minBuf = AudioTrack.getMinBufferSize(
                    SAMPLE_RATE,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(byteSize)
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(pcm, 0, pcm.size)
                synchronized(resultLock) {
                    resultTrack?.run {
                        try { stop(); release() } catch (_: Throwable) {}
                    }
                    resultTrack = track
                }
                track.play()
            } catch (_: Throwable) {
                // Ignore audio errors on muted/headless devices
            }
        }
    }

    private data class DrumHit(val offsetMs: Int, val startFreq: Double, val endFreq: Double, val decayMs: Int, val amp: Double, val grit: Double)
    private data class ToneNote(val offsetMs: Int, val durationMs: Int, val freq: Double, val amp: Double, val attackMs: Int = 35, val releaseMs: Int = 220)

    /** Adds a warm orchestral brass horn tone (detuned harmonic saw-like stack with smooth brass envelope). */
    private fun addBrassNote(mix: DoubleArray, note: ToneNote) {
        val startIdx = (note.offsetMs * SAMPLE_RATE) / 1000
        val len = (note.durationMs * SAMPLE_RATE) / 1000
        val att = ((note.attackMs * SAMPLE_RATE) / 1000).coerceAtLeast(1)
        val rel = ((note.releaseMs * SAMPLE_RATE) / 1000).coerceAtLeast(1)
        val f1 = note.freq * 0.997
        val f2 = note.freq * 1.003
        var p1 = 0.0
        var p2 = 0.0
        for (i in 0 until len) {
            val idx = startIdx + i
            if (idx >= mix.size) break
            p1 += 2.0 * PI * f1 / SAMPLE_RATE
            p2 += 2.0 * PI * f2 / SAMPLE_RATE
            val aEnv = if (i < att) (i.toDouble() / att) else 1.0
            val rEnv = if (i > len - rel) ((len - i).toDouble() / rel).coerceIn(0.0, 1.0) else 1.0
            val env = aEnv * rEnv * rEnv
            val brass1 = sin(p1) * 0.56 + sin(p1 * 2.0) * 0.28 + sin(p1 * 3.0) * 0.14 + sin(p1 * 4.0) * 0.06
            val brass2 = sin(p2) * 0.56 + sin(p2 * 2.0) * 0.28 + sin(p2 * 3.0) * 0.14 + sin(p2 * 4.0) * 0.06
            mix[idx] += (brass1 + brass2) * 0.5 * env * note.amp
        }
    }

    /** Adds a deep booming timpani/taiko strike. */
    private fun addTimpaniHit(mix: DoubleArray, offsetMs: Int, startFreq: Double, endFreq: Double, decayMs: Int, amp: Double) {
        val startIdx = (offsetMs * SAMPLE_RATE) / 1000
        val len = (decayMs * SAMPLE_RATE) / 1000
        var phase = 0.0
        for (i in 0 until len) {
            val idx = startIdx + i
            if (idx >= mix.size) break
            val p = i.toDouble() / len
            val freq = endFreq + (startFreq - endFreq) * exp(-p * 7.5)
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val env = (1.0 - exp(-p * 55.0)) * exp(-p * 3.4)
            mix[idx] += (sin(phase) * 0.82 + sin(phase * 1.98) * 0.18) * env * amp
        }
    }

    /** Adds a shimmering crystalline chime / harp sparkle note. */
    private fun addChimeNote(mix: DoubleArray, offsetMs: Int, decayMs: Int, freq: Double, amp: Double) {
        val startIdx = (offsetMs * SAMPLE_RATE) / 1000
        val len = (decayMs * SAMPLE_RATE) / 1000
        for (i in 0 until len) {
            val idx = startIdx + i
            if (idx >= mix.size) break
            val t = i.toDouble() / SAMPLE_RATE
            val p = i.toDouble() / len
            val env = (1.0 - exp(-p * 95.0)) * exp(-p * 4.2)
            val s = sin(2.0 * PI * freq * t) * 0.72 +
                sin(2.0 * PI * freq * 2.0 * t) * 0.20 +
                sin(2.0 * PI * freq * 3.01 * t) * 0.08
            mix[idx] += s * env * amp
        }
    }

    /** Adds a warm metallic cymbal/gong swell or crash. */
    private fun addCymbalShimmer(mix: DoubleArray, offsetMs: Int, decayMs: Int, amp: Double, seedInit: Long) {
        val startIdx = (offsetMs * SAMPLE_RATE) / 1000
        val len = (decayMs * SAMPLE_RATE) / 1000
        var seed = seedInit
        var lp = 0.0
        for (i in 0 until len) {
            val idx = startIdx + i
            if (idx >= mix.size) break
            val p = i.toDouble() / len
            seed = (seed * 1103515245L + 12345L) and 0x7fffffffL
            val white = (seed.toDouble() / 0x3fffffffL) - 1.0
            lp = lp * 0.45 + white * 0.55
            val hp = white - lp * 0.35
            val env = (1.0 - exp(-p * 60.0)) * exp(-p * 3.6)
            mix[idx] += hp * env * amp
        }
    }

    private fun synthesizeVictoryFanfare(volume: Float): ShortArray {
        val totalMs = 3_400
        val count = (SAMPLE_RATE * totalMs) / 1000
        val mix = DoubleArray(count)

        // 1. Opening timpani strike & heroic golden cymbal crash
        addTimpaniHit(mix, 0, 140.0, 65.41, 560, 0.78)     // C2 thunder
        addTimpaniHit(mix, 200, 165.0, 98.00, 420, 0.48)   // G2 build
        addCymbalShimmer(mix, 0, 1_100, 0.22, 987654321L)

        // 2. Heroic rising MOBA brass call (G4 -> C5 -> D5 -> E5 -> G5)
        addBrassNote(mix, ToneNote(80, 260, 392.00, 0.34, attackMs = 28, releaseMs = 110))   // G4
        addBrassNote(mix, ToneNote(290, 250, 523.25, 0.38, attackMs = 24, releaseMs = 110))  // C5
        addBrassNote(mix, ToneNote(500, 220, 587.33, 0.36, attackMs = 24, releaseMs = 100))  // D5
        addBrassNote(mix, ToneNote(690, 300, 659.25, 0.42, attackMs = 24, releaseMs = 120))  // E5
        addBrassNote(mix, ToneNote(950, 1_900, 783.99, 0.36, attackMs = 45, releaseMs = 820)) // G5 soaring peak

        // 3. Full orchestral C Major 9 victory chord & final timpani boom at peak
        addTimpaniHit(mix, 950, 150.0, 65.41, 880, 0.85)
        addCymbalShimmer(mix, 950, 1_800, 0.28, 192837465L)

        addBrassNote(mix, ToneNote(950, 2_250, 130.81, 0.28, attackMs = 90, releaseMs = 950)) // C3 bass
        addBrassNote(mix, ToneNote(950, 2_250, 196.00, 0.22, attackMs = 95, releaseMs = 950)) // G3
        addBrassNote(mix, ToneNote(950, 2_200, 261.63, 0.24, attackMs = 80, releaseMs = 920)) // C4
        addBrassNote(mix, ToneNote(950, 2_180, 329.63, 0.24, attackMs = 80, releaseMs = 920)) // E4
        addBrassNote(mix, ToneNote(950, 2_150, 523.25, 0.22, attackMs = 85, releaseMs = 900)) // C5
        addBrassNote(mix, ToneNote(1_020, 2_050, 587.33, 0.14, attackMs = 110, releaseMs = 900)) // D5 sparkle 9th

        // 4. Shimmering harp/celesta victory arpeggio
        val harpNotes = listOf(523.25, 659.25, 783.99, 987.77, 1046.50, 1318.51, 1567.98)
        harpNotes.forEachIndexed { idx, freq ->
            addChimeNote(mix, 1_020 + idx * 105, 1_150, freq, 0.14)
        }

        val scale = (volume * 0.62).coerceIn(0.0, 0.90)
        return ShortArray(count) { i ->
            val v = (mix[i] * scale).coerceIn(-0.98, 0.98)
            (v * Short.MAX_VALUE).toInt().toShort()
        }
    }

    private fun synthesizeDefeatDirge(volume: Float): ShortArray {
        val totalMs = 3_200
        val count = (SAMPLE_RATE * totalMs) / 1000
        val mix = DoubleArray(count)

        // 1. Fallen crystal deep sub-bass drop + dark bronze gong
        addTimpaniHit(mix, 0, 122.0, 36.0, 950, 0.88)
        addCymbalShimmer(mix, 0, 1_300, 0.14, 556677889L)
        // Inharmonic low gong bell partials
        val gongPartials = listOf(110.0 to 0.24, 155.56 to 0.16, 224.0 to 0.10, 289.0 to 0.06)
        gongPartials.forEach { (freq, amp) ->
            addChimeNote(mix, 0, 1_900, freq, amp)
        }

        // 2. Ominous descending low brass progression (Eb4 -> D4 -> C4 -> B3)
        addBrassNote(mix, ToneNote(140, 620, 311.13, 0.30, attackMs = 70, releaseMs = 240))   // Eb4
        addBrassNote(mix, ToneNote(620, 620, 293.66, 0.28, attackMs = 60, releaseMs = 240))   // D4
        addBrassNote(mix, ToneNote(1_120, 740, 261.63, 0.30, attackMs = 65, releaseMs = 320)) // C4
        addBrassNote(mix, ToneNote(1_720, 1_350, 246.94, 0.26, attackMs = 80, releaseMs = 760)) // B3 unresolved tension

        // 3. Heavy brooding bass horn drones (C2 -> Ab1 -> G1/C2)
        addBrassNote(mix, ToneNote(80, 1_050, 65.41, 0.36, attackMs = 110, releaseMs = 380))    // C2
        addBrassNote(mix, ToneNote(80, 1_050, 130.81, 0.22, attackMs = 110, releaseMs = 380))   // C3
        addBrassNote(mix, ToneNote(980, 900, 103.83, 0.24, attackMs = 100, releaseMs = 380))    // Ab2
        addBrassNote(mix, ToneNote(1_720, 1_400, 65.41, 0.34, attackMs = 120, releaseMs = 820)) // C2 low toll
        addBrassNote(mix, ToneNote(1_720, 1_400, 155.56, 0.20, attackMs = 120, releaseMs = 820)) // Eb3 minor third
        addBrassNote(mix, ToneNote(1_720, 1_400, 98.00, 0.22, attackMs = 120, releaseMs = 820)) // G2

        // Distant heavy final timpani thud
        addTimpaniHit(mix, 1_720, 98.0, 38.0, 920, 0.72)

        val scale = (volume * 0.62).coerceIn(0.0, 0.90)
        return ShortArray(count) { i ->
            val v = (mix[i] * scale).coerceIn(-0.98, 0.98)
            (v * Short.MAX_VALUE).toInt().toShort()
        }
    }

    /** Synthesizes a seamless 2.0-second deep epic battle-drum bar (taiko booms + rhythmic war toms). */
    private fun synthesizeWarDrumsLoop(volume: Float): ShortArray {
        val loopMs = 2_000
        val count = (SAMPLE_RATE * loopMs) / 1000
        val mix = DoubleArray(count)

        val pattern = listOf(
            // Heavy opening war boom + answering marching pulse
            DrumHit(0, 118.0, 44.0, 420, 0.92, 0.22),
            DrumHit(260, 165.0, 78.0, 190, 0.50, 0.16),
            DrumHit(500, 108.0, 42.0, 360, 0.78, 0.18),
            DrumHit(760, 152.0, 72.0, 180, 0.48, 0.15),
            DrumHit(940, 182.0, 86.0, 150, 0.42, 0.14),
            DrumHit(1_120, 124.0, 46.0, 400, 0.88, 0.24),
            DrumHit(1_400, 160.0, 74.0, 175, 0.52, 0.17),
            DrumHit(1_600, 175.0, 82.0, 155, 0.55, 0.18),
            DrumHit(1_760, 198.0, 92.0, 140, 0.46, 0.15),
            DrumHit(1_880, 138.0, 56.0, 190, 0.62, 0.20)
        )

        var noiseSeed = 123456789L
        for (hit in pattern) {
            val startIdx = (hit.offsetMs * SAMPLE_RATE) / 1000
            val len = (hit.decayMs * SAMPLE_RATE) / 1000
            var phase = 0.0
            for (i in 0 until len) {
                val p = i.toDouble() / len
                val freq = hit.endFreq + (hit.startFreq - hit.endFreq) * exp(-p * 6.5)
                phase += 2.0 * PI * freq / SAMPLE_RATE
                val env = (1.0 - exp(-p * 48.0)) * exp(-p * 3.8)
                // Deterministic subtle skin slap transient
                noiseSeed = (noiseSeed * 1103515245L + 12345L) and 0x7fffffffL
                val noise = ((noiseSeed.toDouble() / 0x3fffffffL) - 1.0) * exp(-p * 26.0) * hit.grit
                val body = sin(phase) * 0.78 + sin(phase * 1.98) * 0.22
                val idx = (startIdx + i) % count
                mix[idx] += (body + noise) * env * hit.amp
            }
        }

        val scale = (volume * 0.72).coerceIn(0.0, 0.92)
        return ShortArray(count) { i ->
            val v = (mix[i] * scale).coerceIn(-0.98, 0.98)
            (v * Short.MAX_VALUE).toInt().toShort()
        }
    }
}
