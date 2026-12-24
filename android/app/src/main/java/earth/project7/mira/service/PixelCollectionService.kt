package earth.project7.mira.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import earth.project7.mira.MainActivity
import earth.project7.mira.data.PixelTelemetryRuntime

/**
 * Visible, owner-started foreground collection service.
 *
 * It does not start at boot, record media, bypass permissions, or upload readings.
 * Android may still restrict individual sensors while backgrounded; each source
 * must report unavailable/permission-denied rather than fabricate a live value.
 */
class PixelCollectionService : Service() {
    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }

        val heartPermission = if (Build.VERSION.SDK_INT >= 36) {
            "android.permission.health.READ_HEART_RATE"
        } else {
            Manifest.permission.BODY_SENSORS
        }
        val hasForegroundPrerequisite =
            (Build.VERSION.SDK_INT >= 29 &&
                checkSelfPermission(Manifest.permission.ACTIVITY_RECOGNITION) == PackageManager.PERMISSION_GRANTED) ||
            checkSelfPermission(heartPermission) == PackageManager.PERMISSION_GRANTED
        if (!hasForegroundPrerequisite) {
            running = false
            stopSelf()
            return START_NOT_STICKY
        }

        createNotificationChannel()
        val notification = buildNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_HEALTH
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }

        PixelTelemetryRuntime.collector(this).start()
        running = true
        return START_STICKY
    }

    override fun onDestroy() {
        PixelTelemetryRuntime.collector(this).stop()
        val manager = getSystemService(NotificationManager::class.java)
        manager.cancel(NOTIFICATION_ID)
        running = false
        super.onDestroy()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            "HSLL Pixel data collection",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Visible status for owner-enabled Pixel telemetry."
            setShowBadge(false)
        }
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    private fun buildNotification(): Notification {
        val openApp = PendingIntent.getActivity(
            this,
            1,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val stop = PendingIntent.getService(
            this,
            2,
            Intent(this, PixelCollectionService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }
        return builder
            .setSmallIcon(android.R.drawable.ic_menu_info_details)
            .setContentTitle("HSLL Pixel collection is active")
            .setContentText("Authorized device telemetry · tap Stop to pause")
            .setContentIntent(openApp)
            .setOngoing(true)
            .addAction(android.R.drawable.ic_media_pause, "Stop", stop)
            .build()
    }

    companion object {
        @Volatile var running: Boolean = false
            private set

        const val ACTION_START = "earth.project7.mira.action.START_PIXEL_COLLECTION"
        const val ACTION_STOP = "earth.project7.mira.action.STOP_PIXEL_COLLECTION"
        private const val CHANNEL_ID = "hsll_pixel_collection"
        private const val NOTIFICATION_ID = 7401
    }
}
