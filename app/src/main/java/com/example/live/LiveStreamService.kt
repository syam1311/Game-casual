package com.example.live

import android.app.Activity
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.MediaCodecList
import android.media.MediaFormat
import android.media.MediaRecorder
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.ParcelFileDescriptor
import android.provider.MediaStore
import android.util.DisplayMetrics
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.example.MainActivity
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Play-Policy-compliant Foreground Service for smooth 1080p 60fps landscape screen recording
 * and LIVE status capture using Android MediaProjection + MediaRecorder (zero storage permissions
 * on Android 10+ via MediaStore).
 */
class LiveStreamService : Service() {

    companion object {
        const val ACTION_START = "com.example.live.ACTION_START"
        const val ACTION_PAUSE = "com.example.live.ACTION_PAUSE"
        const val ACTION_RESUME = "com.example.live.ACTION_RESUME"
        const val ACTION_STOP = "com.example.live.ACTION_STOP"

        const val EXTRA_RESULT_CODE = "extra_result_code"
        const val EXTRA_RESULT_DATA = "extra_result_data"

        private const val CHANNEL_ID = "syntak_live_channel"
        private const val NOTIFICATION_ID = 7108
        private const val VIRTUAL_DISPLAY_NAME = "SYNTAK_Live_1080p60"

        fun start(context: Context, resultCode: Int, data: Intent) {
            val intent = Intent(context, LiveStreamService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_RESULT_CODE, resultCode)
                putExtra(EXTRA_RESULT_DATA, data)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun pause(context: Context) {
            val intent = Intent(context, LiveStreamService::class.java).apply {
                action = ACTION_PAUSE
            }
            context.startService(intent)
        }

        fun resume(context: Context) {
            val intent = Intent(context, LiveStreamService::class.java).apply {
                action = ACTION_RESUME
            }
            context.startService(intent)
        }

        fun stop(context: Context) {
            val intent = Intent(context, LiveStreamService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }

    private var mediaProjection: MediaProjection? = null
    private var virtualDisplay: VirtualDisplay? = null
    private var mediaRecorder: MediaRecorder? = null
    private var currentPfd: ParcelFileDescriptor? = null
    private var currentMediaUri: Uri? = null
    private var currentLegacyFile: File? = null

    private var isPaused = false
    private var isRunning = false
    private var activeSeconds = 0L

    private var negotiatedWidth = 1920
    private var negotiatedHeight = 1080
    private var negotiatedFps = 60

    private val handler = Handler(Looper.getMainLooper())
    private val ticker = object : Runnable {
        override fun run() {
            if (isRunning && !isPaused) {
                activeSeconds++
                LiveStreamController.setElapsedSeconds(activeSeconds)
            }
            if (isRunning) {
                handler.postDelayed(this, 1000L)
            }
        }
    }

    private val projectionCallback = object : MediaProjection.Callback() {
        override fun onStop() {
            stopCapture(savedByUser = false)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        ensureNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                val resultCode = intent.getIntExtra(EXTRA_RESULT_CODE, Activity.RESULT_CANCELED)
                val resultData = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableExtra(EXTRA_RESULT_DATA, Intent::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableExtra(EXTRA_RESULT_DATA)
                }
                if (resultCode == Activity.RESULT_OK && resultData != null) {
                    startCapture(resultCode, resultData)
                } else {
                    stopSelf()
                }
            }
            ACTION_PAUSE -> pauseCapture()
            ACTION_RESUME -> resumeCapture()
            ACTION_STOP -> stopCapture(savedByUser = true)
        }
        return START_NOT_STICKY
    }

    private fun startCapture(resultCode: Int, data: Intent) {
        if (isRunning) return

        // Android 14+ REQUIRES startForeground(mediaProjection) BEFORE calling getMediaProjection()
        val notification = buildNotification(isPaused = false)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceCompat.startForeground(
                this,
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }

        val profile = pickBestLandscapeProfile()
        negotiatedWidth = profile.width
        negotiatedHeight = profile.height
        negotiatedFps = profile.fps

        val densityDpi = getScreenDensityDpi()
        val projectionManager = getSystemService(MediaProjectionManager::class.java)
        val projection = try {
            projectionManager?.getMediaProjection(resultCode, data)
        } catch (e: Exception) {
            null
        }

        if (projection == null) {
            LiveStreamController.setStopped(errorMessage = "Gagal mengakses izin layar untuk LIVE.")
            stopForegroundCompat()
            stopSelf()
            return
        }

        mediaProjection = projection
        // Android 14+ REQUIRES registering a callback BEFORE createVirtualDisplay()
        projection.registerCallback(projectionCallback, handler)

        val recorder = try {
            prepareRecorder(profile)
        } catch (e: Exception) {
            cleanupMediaOutput(discard = true)
            projection.unregisterCallback(projectionCallback)
            projection.stop()
            mediaProjection = null
            LiveStreamController.setStopped(errorMessage = "Encoder ${profile.height}p ${profile.fps}fps tidak tersedia di perangkat ini.")
            stopForegroundCompat()
            stopSelf()
            return
        }

        mediaRecorder = recorder

        try {
            virtualDisplay = projection.createVirtualDisplay(
                VIRTUAL_DISPLAY_NAME,
                negotiatedWidth,
                negotiatedHeight,
                densityDpi,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                recorder.surface,
                null,
                handler
            )
            recorder.start()
            isRunning = true
            isPaused = false
            activeSeconds = 0L
            LiveStreamController.setLive(
                width = negotiatedWidth,
                height = negotiatedHeight,
                fps = negotiatedFps,
                hardwareActive = true
            )
            updateNotification(isPaused = false)
            handler.removeCallbacks(ticker)
            handler.postDelayed(ticker, 1000L)
        } catch (e: Exception) {
            stopCapture(savedByUser = false, errorMsg = "Gagal memulai siaran ${negotiatedHeight}p ${negotiatedFps}fps.")
        }
    }

    private fun pauseCapture() {
        if (!isRunning || isPaused) return
        try {
            mediaRecorder?.pause()
            isPaused = true
            LiveStreamController.setPaused()
            updateNotification(isPaused = true)
        } catch (_: Exception) {
            // Even if device encoder ignores pause(), keep UI pause indicator consistent
            isPaused = true
            LiveStreamController.setPaused()
            updateNotification(isPaused = true)
        }
    }

    private fun resumeCapture() {
        if (!isRunning || !isPaused) return
        try {
            mediaRecorder?.resume()
            isPaused = false
            LiveStreamController.setResumed()
            updateNotification(isPaused = false)
        } catch (_: Exception) {
            isPaused = false
            LiveStreamController.setResumed()
            updateNotification(isPaused = false)
        }
    }

    private fun stopCapture(savedByUser: Boolean, errorMsg: String? = null) {
        handler.removeCallbacks(ticker)
        val wasRunning = isRunning
        isRunning = false
        isPaused = false

        var stopSucceeded = false
        try {
            mediaRecorder?.apply {
                if (wasRunning) {
                    stop()
                    stopSucceeded = true
                }
                reset()
                release()
            }
        } catch (_: Exception) {
            stopSucceeded = false
        } finally {
            mediaRecorder = null
        }

        try {
            virtualDisplay?.release()
        } catch (_: Exception) {
        } finally {
            virtualDisplay = null
        }

        try {
            mediaProjection?.unregisterCallback(projectionCallback)
            mediaProjection?.stop()
        } catch (_: Exception) {
        } finally {
            mediaProjection = null
        }

        cleanupMediaOutput(discard = !stopSucceeded)

        val savedText = if (stopSucceeded && savedByUser) {
            "Rekaman LIVE ${negotiatedHeight}p ${negotiatedFps}fps disimpan ke Movies/SYNTAK."
        } else null

        LiveStreamController.setStopped(
            savedMessage = savedText,
            errorMessage = errorMsg
        )

        stopForegroundCompat()
        stopSelf()
    }

    private data class CaptureProfile(
        val width: Int,
        val height: Int,
        val fps: Int,
        val bitrateBps: Int
    )

    private fun pickBestLandscapeProfile(): CaptureProfile {
        val candidates = listOf(
            CaptureProfile(1920, 1080, 60, 12_000_000),
            CaptureProfile(1920, 1080, 30, 8_000_000),
            CaptureProfile(1280, 720, 60, 8_000_000),
            CaptureProfile(1280, 720, 30, 5_000_000)
        )
        return try {
            val codecList = MediaCodecList(MediaCodecList.REGULAR_CODECS)
            val avcEncoders = codecList.codecInfos.filter { info ->
                info.isEncoder && info.supportedTypes.any { it.equals(MediaFormat.MIMETYPE_VIDEO_AVC, ignoreCase = true) }
            }
            candidates.firstOrNull { cand ->
                avcEncoders.any { encoder ->
                    runCatching {
                        val caps = encoder.getCapabilitiesForType(MediaFormat.MIMETYPE_VIDEO_AVC)
                        caps.videoCapabilities?.areSizeAndRateSupported(cand.width, cand.height, cand.fps.toDouble()) == true
                    }.getOrDefault(false)
                }
            } ?: candidates.first()
        } catch (_: Exception) {
            candidates.first()
        }
    }

    private fun prepareRecorder(profile: CaptureProfile): MediaRecorder {
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val fileName = "SYNTAK_LIVE_${profile.height}p${profile.fps}_$timestamp.mp4"

        val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(this)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }

        recorder.setVideoSource(MediaRecorder.VideoSource.SURFACE)
        recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Video.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                put(MediaStore.Video.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/SYNTAK")
                put(MediaStore.Video.Media.IS_PENDING, 1)
            }
            val uri = contentResolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
                ?: throw IllegalStateException("Tidak dapat membuat file video.")
            val pfd = contentResolver.openFileDescriptor(uri, "rw")
                ?: throw IllegalStateException("Tidak dapat membuka file output video.")
            currentMediaUri = uri
            currentPfd = pfd
            recorder.setOutputFile(pfd.fileDescriptor)
        } else {
            val dir = File(getExternalFilesDir(Environment.DIRECTORY_MOVIES) ?: filesDir, "SYNTAK")
            if (!dir.exists()) dir.mkdirs()
            val outFile = File(dir, fileName)
            currentLegacyFile = outFile
            recorder.setOutputFile(outFile.absolutePath)
        }

        recorder.setVideoEncoder(MediaRecorder.VideoEncoder.H264)
        recorder.setVideoSize(profile.width, profile.height)
        recorder.setVideoFrameRate(profile.fps)
        recorder.setVideoEncodingBitRate(profile.bitrateBps)
        recorder.prepare()
        return recorder
    }

    private fun cleanupMediaOutput(discard: Boolean) {
        try {
            currentPfd?.close()
        } catch (_: Exception) {
        } finally {
            currentPfd = null
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            currentMediaUri?.let { uri ->
                runCatching {
                    if (discard) {
                        contentResolver.delete(uri, null, null)
                    } else {
                        val values = ContentValues().apply {
                            put(MediaStore.Video.Media.IS_PENDING, 0)
                        }
                        contentResolver.update(uri, values, null, null)
                    }
                }
            }
            currentMediaUri = null
        } else {
            currentLegacyFile?.let { f ->
                if (discard && f.exists()) f.delete()
            }
            currentLegacyFile = null
        }
    }

    private fun getScreenDensityDpi(): Int {
        val dm: DisplayMetrics = resources.displayMetrics
        return dm.densityDpi.coerceAtLeast(DisplayMetrics.DENSITY_MEDIUM)
    }

    private fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(NotificationManager::class.java) ?: return
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Siaran LIVE SYNTAK",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Kontrol rekaman & siaran LIVE 1080p 60fps"
                setShowBadge(false)
            }
            nm.createNotificationChannel(channel)
        }
    }

    private fun updateNotification(isPaused: Boolean) {
        val nm = getSystemService(NotificationManager::class.java) ?: return
        nm.notify(NOTIFICATION_ID, buildNotification(isPaused))
    }

    private fun buildNotification(isPaused: Boolean): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPi = PendingIntent.getActivity(
            this,
            0,
            openIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val toggleIntent = Intent(this, LiveStreamService::class.java).apply {
            action = if (isPaused) ACTION_RESUME else ACTION_PAUSE
        }
        val togglePi = PendingIntent.getService(
            this,
            1,
            toggleIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val stopIntent = Intent(this, LiveStreamService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPi = PendingIntent.getService(
            this,
            2,
            stopIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val title = if (isPaused) "SYNTAK • LIVE Dijeda" else "SYNTAK • LIVE Aktif (${negotiatedHeight}p ${negotiatedFps}fps)"
        val body = if (isPaused) "Ketuk Lanjut untuk meneruskan siaran." else "Menangkap layar secara mulus."

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.presence_video_online)
            .setContentTitle(title)
            .setContentText(body)
            .setContentIntent(openPi)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .addAction(0, if (isPaused) "Lanjut" else "Jeda", togglePi)
            .addAction(0, "Stop", stopPi)
            .build()
    }

    private fun stopForegroundCompat() {
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
    }

    override fun onDestroy() {
        if (isRunning) {
            stopCapture(savedByUser = false)
        }
        super.onDestroy()
    }
}
