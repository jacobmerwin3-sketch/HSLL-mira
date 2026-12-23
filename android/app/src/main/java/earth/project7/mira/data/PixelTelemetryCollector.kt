package earth.project7.mira.data

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.os.SystemClock
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateListOf
import androidx.core.content.ContextCompat
import java.time.Instant
import java.util.Locale

/**
 * Foreground-only Pixel telemetry. Reads public Android APIs and sensors
 * actually present on this device. It does not persist or transmit readings.
 */
class PixelTelemetryCollector(private val context: Context) : SensorEventListener {
    val bio = mutableStateMapOf<String, String>()
    val envio = mutableStateMapOf<String, String>()
    val digital = mutableStateMapOf<String, String>()
    val energy = mutableStateMapOf<String, String>()
    val availableSensors = mutableStateListOf<String>()

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
    private var started = false

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            intent ?: return
            val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
            if (level >= 0 && scale > 0) energy["battery_percent"] =
                String.format(Locale.US, "%.1f%%", level * 100f / scale)
            energy["charging_state"] = when (intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)) {
                BatteryManager.BATTERY_STATUS_CHARGING -> "charging"
                BatteryManager.BATTERY_STATUS_FULL -> "full"
                BatteryManager.BATTERY_STATUS_DISCHARGING -> "discharging"
                BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "not_charging"
                else -> "unknown"
            }
            val temp = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, Int.MIN_VALUE)
            if (temp != Int.MIN_VALUE) energy["battery_temperature_c"] =
                String.format(Locale.US, "%.1f °C", temp / 10f)
            val voltage = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, -1)
            if (voltage > 0) energy["battery_voltage_v"] =
                String.format(Locale.US, "%.3f V", voltage / 1000f)
            val currentUa = batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)
            if (currentUa != Int.MIN_VALUE) energy["battery_current_ma"] =
                String.format(Locale.US, "%.0f mA", currentUa / 1000f)
            energy["source"] = "Android BatteryManager"
            energy["observed_at"] = Instant.now().toString()
        }
    }

    fun start() {
        if (started) return
        started = true
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        if (Build.VERSION.SDK_INT >= 33) {
            context.registerReceiver(batteryReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("DEPRECATION")
            context.registerReceiver(batteryReceiver, filter)
        }

        availableSensors.clear()
        sensorManager.getSensorList(Sensor.TYPE_ALL).forEach { sensor ->
            availableSensors.add("${sensor.name} · ${sensor.vendor} · type ${sensor.type}")
            val permission = when (sensor.type) {
                Sensor.TYPE_HEART_RATE -> heartRatePermission()
                Sensor.TYPE_STEP_COUNTER -> if (Build.VERSION.SDK_INT >= 29) {
                    Manifest.permission.ACTIVITY_RECOGNITION
                } else null
                else -> null
            }
            val permissionGranted = permission == null ||
                ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

            if (permissionGranted) {
                try {
                    sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_NORMAL)
                } catch (_: SecurityException) {
                    digital["sensor_permission_${sensor.type}"] = "permission required"
                }
            } else {
                when (sensor.type) {
                    Sensor.TYPE_HEART_RATE -> bio["heart_rate_permission"] = "not granted"
                    Sensor.TYPE_STEP_COUNTER -> bio["activity_recognition_permission"] = "not granted"
                }
            }
        }

        digital["device"] = "${Build.MANUFACTURER} ${Build.MODEL}"
        digital["android_version"] = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"
        digital["uptime"] = "${SystemClock.elapsedRealtime() / 1000} seconds"
        digital["network"] = networkType()
        digital["source"] = "Android system APIs"
        digital["sensor_inventory_observed_at"] = Instant.now().toString()
        if (availableSensors.isEmpty()) envio["sensor_inventory"] = "No sensors reported by Android"
        else envio["sensor_inventory"] = "${availableSensors.size} hardware sensors discovered"
        bio["sensor_inventory"] = availableSensors.count {
            it.contains("Heart", true) || it.contains("Step", true)
        }.toString() + " BIO-capable sensors discovered"
    }

    fun stop() {
        if (!started) return
        started = false
        sensorManager.unregisterListener(this)
        try { context.unregisterReceiver(batteryReceiver) } catch (_: IllegalArgumentException) { }
        // Personal foreground readings are not retained after collection stops.
        bio.clear()
        envio.clear()
        digital.clear()
        energy.clear()
        availableSensors.clear()
    }

    override fun onSensorChanged(event: SensorEvent) {
        val v = event.values
        val value = when (v.size) {
            1 -> String.format(Locale.US, "%.3f", v[0])
            else -> v.joinToString(", ") { String.format(Locale.US, "%.3f", it) }
        }
        val label = event.sensor.name
        val observed = "${value} (SI/native sensor units)"
        // SensorEvent.timestamp is monotonic time since boot. Convert it to a
        // wall-clock estimate while retaining the raw monotonic timestamp.
        val ageNanos = (SystemClock.elapsedRealtimeNanos() - event.timestamp).coerceAtLeast(0L)
        val capturedAt = Instant.ofEpochMilli(
            System.currentTimeMillis() - ageNanos / 1_000_000L
        ).toString()
        digital["last_sensor_event_elapsed_ns"] = event.timestamp.toString()
        when (event.sensor.type) {
            Sensor.TYPE_HEART_RATE -> bio["heart_rate_bpm"] = String.format(Locale.US, "%.1f bpm", v[0])
            Sensor.TYPE_STEP_COUNTER -> bio["steps_since_reboot"] = String.format(Locale.US, "%.0f steps", v[0])
            Sensor.TYPE_LIGHT -> envio["ambient_light_lux"] = String.format(Locale.US, "%.2f lux", v[0])
            Sensor.TYPE_PRESSURE -> envio["air_pressure_hpa"] = String.format(Locale.US, "%.2f hPa", v[0])
            Sensor.TYPE_RELATIVE_HUMIDITY -> envio["relative_humidity_percent"] = String.format(Locale.US, "%.1f%%", v[0])
            Sensor.TYPE_AMBIENT_TEMPERATURE -> envio["ambient_temperature_c"] = String.format(Locale.US, "%.1f °C", v[0])
            Sensor.TYPE_ACCELEROMETER -> digital["accelerometer_m_s2"] = observed
            Sensor.TYPE_GYROSCOPE -> digital["gyroscope_rad_s"] = observed
            Sensor.TYPE_MAGNETIC_FIELD -> digital["magnetic_field_microtesla"] = observed
            else -> digital["sensor_${event.sensor.type}"] = "$label: $observed"
        }
        digital["last_sensor_update"] = capturedAt
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        if (sensor != null) digital["accuracy_sensor_${sensor.type}"] = when (accuracy) {
            SensorManager.SENSOR_STATUS_ACCURACY_HIGH -> "high"
            SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM -> "medium"
            SensorManager.SENSOR_STATUS_ACCURACY_LOW -> "low"
            else -> "unreliable/unknown"
        }
    }

    private fun heartRatePermission(): String =
        if (Build.VERSION.SDK_INT >= 36) HEALTH_READ_HEART_RATE
        else Manifest.permission.BODY_SENSORS

    private fun networkType(): String {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return "offline"
        val caps = cm.getNetworkCapabilities(network) ?: return "unknown"
        return when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "cellular"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
            else -> "other"
        }
    }

    private companion object {
        const val HEALTH_READ_HEART_RATE = "android.permission.health.READ_HEART_RATE"
    }
}
