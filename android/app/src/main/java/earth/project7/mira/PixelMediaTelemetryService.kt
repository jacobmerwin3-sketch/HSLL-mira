package earth.project7.mira

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Build
import android.os.IBinder
import android.os.Process
import androidx.core.app.NotificationCompat
import kotlin.math.log10
import kotlin.math.sqrt

/**
 * Explicitly user-started microphone telemetry.
 *
 * Raw PCM is processed in memory only. Only a coarse sound-level scalar and
 * timestamp are written to app-private preferences; no audio is recorded,
 * retained, uploaded, or transcribed.
 */
class PixelMediaTelemetryService : Service() {
    @Volatile private var running = false
    private var recorder: AudioRecord? = null
    private var worker: Thread? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopCapture()
            stopSelf()
            return START_NOT_STICKY
        }
        if (running) return START_NOT_STICKY
        if (checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) !=
            android.content.pm.PackageManager.PERMISSION_GRANTED) {
            stopSelf()
            return START_NOT_STICKY
        }
        createNotificationChannel()
        val notification = buildNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE)
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
        startCapture()
        return START_NOT_STICKY
    }

    private fun startCapture() {
        val sampleRate = 16_000
        val minBytes = AudioRecord.getMinBufferSize(
            sampleRate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT
        )
        if (minBytes <= 0) {
            stopSelf()
            return
        }
        val audio = AudioRecord(
            MediaRecorder.AudioSource.MIC,
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
            maxOf(minBytes, sampleRate)
        )
        if (audio.state != AudioRecord.STATE_INITIALIZED) {
            audio.release()
            stopSelf()
            return
        }
        recorder = audio
        running = true
        audio.startRecording()
        worker = Thread({
            Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO)
            val samples = ShortArray(2_048)
            while (running && !Thread.currentThread().isInterrupted) {
                val count = try { audio.read(samples, 0, samples.size) } catch (_: Exception) { -1 }
                if (count > 0) {
                    var sum = 0.0
                    for (i in 0 until count) {
                        val normalized = samples[i].toDouble() / Short.MAX_VALUE
                        sum += normalized * normalized
                    }
                    val rms = sqrt(sum / count)
                    val dbfs = if (rms <= 0.000001) -120.0 else 20.0 * log10(rms)
                    getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                        .putFloat(KEY_DBFS, dbfs.toFloat())
                        .putLong(KEY_CAPTURED_AT, System.currentTimeMillis())
                        .putString(KEY_STATE, "ACTIVE_LOCAL_ONLY")
                        .apply()
                } else if (count < 0) {
                    getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                        .putString(KEY_STATE, "AUDIO_READ_ERROR")
                        .apply()
                    break
                }
            }
            stopSelf()
        }, "hsll-audio-level")
        worker?.start()
    }

    private fun stopCapture() {
        running = false
        try { recorder?.stop() } catch (_: Exception) { }
        try { recorder?.release() } catch (_: Exception) { }
        recorder = null
        worker?.interrupt()
        worker = null
        getSharedPreferences(PREFS, MODE_PRIVATE).edit()
            .putString(KEY_STATE, "STOPPED")
            .apply()
        stopForeground(STOP_FOREGROUND_REMOVE)
    }

    override fun onDestroy() {
        stopCapture()
        super.onDestroy()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID, "HSLL microphone telemetry", NotificationManager.IMPORTANCE_LOW
            ).apply { description = "Visible indicator while local sound-level telemetry is active." }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val stopIntent = Intent(this, PixelMediaTelemetryService::class.java).setAction(ACTION_STOP)
        val stopPending = PendingIntent.getService(
            this, 2, stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setContentTitle("HSLL local microphone telemetry is active")
            .setContentText("Sound level only · no audio recording · tap Stop to end")
            .setOngoing(true)
            .addAction(android.R.drawable.ic_media_pause, "Stop", stopPending)
            .build()
    }

    companion object {
        const val ACTION_START = "earth.project7.mira.action.START_AUDIO_LEVEL"
        const val ACTION_STOP = "earth.project7.mira.action.STOP_AUDIO_LEVEL"
        const val PREFS = "hsll_media_telemetry"
        const val KEY_DBFS = "audio_dbfs"
        const val KEY_CAPTURED_AT = "audio_captured_at"
        const val KEY_STATE = "audio_state"
        private const val CHANNEL_ID = "hsll_audio_telemetry"
        private const val NOTIFICATION_ID = 7310
    }
}
