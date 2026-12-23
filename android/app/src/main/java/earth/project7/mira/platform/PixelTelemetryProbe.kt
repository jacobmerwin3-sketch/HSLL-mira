package earth.project7.mira.platform

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.Sensor
import android.hardware.SensorManager
import android.os.BatteryManager
import android.os.Build
import java.time.Instant

/**
 * Permission-free, on-demand inventory of Pixel hardware capabilities.
 *
 * This does not start sensor streams, read body measurements, inspect app usage,
 * or transmit data. Sensor presence is capability metadata, not a measurement.
 */
data class PixelSensorCapability(
    val name: String,
    val type: Int,
    val vendor: String,
    val domain: String,
    val wakeUp: Boolean
)

data class PixelBatterySnapshot(
    val percent: Int?,
    val charging: Boolean?,
    val batteryTemperatureC: Double?,
    val capturedAt: Instant
)

data class PixelCapabilitySnapshot(
    val device: String,
    val battery: PixelBatterySnapshot,
    val sensors: List<PixelSensorCapability>,
    val digitalAccess: String,
    val healthDataAccess: String
)

object PixelTelemetryProbe {
    fun scan(context: Context): PixelCapabilitySnapshot {
        val appContext = context.applicationContext
        val batteryIntent = appContext.registerReceiver(
            null,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )

        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val percent = if (level >= 0 && scale > 0) {
            ((level * 100f) / scale).toInt().coerceIn(0, 100)
        } else null

        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val charging = when (status) {
            BatteryManager.BATTERY_STATUS_CHARGING,
            BatteryManager.BATTERY_STATUS_FULL -> true
            BatteryManager.BATTERY_STATUS_DISCHARGING,
            BatteryManager.BATTERY_STATUS_NOT_CHARGING -> false
            else -> null
        }

        val rawTemperature = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, Int.MIN_VALUE)
            ?: Int.MIN_VALUE
        val batteryTemperatureC = if (rawTemperature != Int.MIN_VALUE) {
            rawTemperature / 10.0
        } else null

        val sensorManager = appContext.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val sensors = sensorManager.getSensorList(Sensor.TYPE_ALL)
            .map { sensor ->
                PixelSensorCapability(
                    name = sensor.name,
                    type = sensor.type,
                    vendor = sensor.vendor,
                    domain = domainFor(sensor.type),
                    wakeUp = sensor.isWakeUpSensor
                )
            }
            .sortedWith(compareBy(PixelSensorCapability::domain, PixelSensorCapability::name))

        return PixelCapabilitySnapshot(
            device = "${Build.MANUFACTURER} ${Build.MODEL}",
            battery = PixelBatterySnapshot(
                percent = percent,
                charging = charging,
                batteryTemperatureC = batteryTemperatureC,
                capturedAt = Instant.now()
            ),
            sensors = sensors,
            digitalAccess = "NOT_ACCESSED — app-usage and account data require separate user-granted access",
            healthDataAccess = "NOT_CONNECTED — Health Connect permission flow is not implemented"
        )
    }

    private fun domainFor(type: Int): String = when (type) {
        Sensor.TYPE_HEART_RATE -> "BIOLOGICAL_CAPABILITY"
        Sensor.TYPE_LIGHT,
        Sensor.TYPE_PRESSURE,
        Sensor.TYPE_AMBIENT_TEMPERATURE,
        Sensor.TYPE_RELATIVE_HUMIDITY -> "ENVIRONMENTAL_CAPABILITY"
        else -> "DEVICE_CAPABILITY"
    }
}
