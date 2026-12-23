package earth.project7.mira.data

import android.content.Context
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.aggregate.AggregateRequest
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.HeartRateRecord
import androidx.health.connect.client.records.SleepSessionRecord
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import java.time.Duration
import java.time.Instant
import java.time.temporal.ChronoUnit

/** Foreground, read-only Health Connect adapter. Results remain in memory. */
class HealthConnectReader(context: Context) {
    private val appContext = context.applicationContext
    val available: Boolean
        get() = HealthConnectClient.getSdkStatus(appContext) == HealthConnectClient.SDK_AVAILABLE

    private val client: HealthConnectClient by lazy {
        HealthConnectClient.getOrCreate(appContext)
    }

    val requestedPermissions: Set<String> = setOf(
        HealthPermission.getReadPermission(StepsRecord::class),
        HealthPermission.getReadPermission(HeartRateRecord::class),
        HealthPermission.getReadPermission(SleepSessionRecord::class)
    )

    suspend fun grantedPermissions(): Set<String> =
        if (available) client.permissionController.getGrantedPermissions() else emptySet()

    suspend fun readLastSevenDays(): Map<String, String> {
        check(available) { "Health Connect is unavailable or needs an update." }
        val granted = grantedPermissions()
        val now = Instant.now()
        val start = now.minus(7, ChronoUnit.DAYS)
        val range = TimeRangeFilter.between(start, now)
        val result = linkedMapOf<String, String>()
        result["source"] = "Health Connect · last 7 days · user-granted read access"

        val stepsPermission = HealthPermission.getReadPermission(StepsRecord::class)
        if (stepsPermission in granted) {
            val response = client.aggregate(
                AggregateRequest(
                    metrics = setOf(StepsRecord.COUNT_TOTAL),
                    timeRangeFilter = range
                )
            )
            result["steps_7d"] = "${response[StepsRecord.COUNT_TOTAL] ?: 0L} steps"
        } else {
            result["steps_7d"] = "permission not granted"
        }

        val heartPermission = HealthPermission.getReadPermission(HeartRateRecord::class)
        if (heartPermission in granted) {
            val response = client.readRecords(
                ReadRecordsRequest(
                    recordType = HeartRateRecord::class,
                    timeRangeFilter = range,
                    pageSize = 1000
                )
            )
            val latest = response.records
                .flatMap { it.samples }
                .maxByOrNull { it.time }
            result["latest_heart_rate"] = latest?.let { "${it.beatsPerMinute} bpm" }
                ?: "no heart-rate samples in the last 7 days"
        } else {
            result["latest_heart_rate"] = "permission not granted"
        }

        val sleepPermission = HealthPermission.getReadPermission(SleepSessionRecord::class)
        if (sleepPermission in granted) {
            val response = client.readRecords(
                ReadRecordsRequest(
                    recordType = SleepSessionRecord::class,
                    timeRangeFilter = range,
                    pageSize = 1000
                )
            )
            val latest = response.records.maxByOrNull { it.endTime }
            result["latest_sleep_session"] = latest?.let {
                "${Duration.between(it.startTime, it.endTime).toMinutes()} minutes"
            } ?: "no sleep sessions in the last 7 days"
            result["sleep_sessions_7d"] = response.records.size.toString()
        } else {
            result["latest_sleep_session"] = "permission not granted"
        }
        return result
    }
}
