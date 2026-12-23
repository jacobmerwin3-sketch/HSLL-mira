package earth.project7.mira.data

import android.content.Context
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.ExerciseSessionRecord
import androidx.health.connect.client.records.HeartRateRecord
import androidx.health.connect.client.records.SleepSessionRecord
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import java.time.Duration
import java.time.Instant
import kotlin.reflect.KClass

/**
 * Read-only, user-authorized Health Connect adapter.
 *
 * No data is uploaded or written. Callers must check permissions before reading.
 * The adapter intentionally reads a bounded recent window to avoid unbounded work.
 */
class HealthConnectGateway(context: Context) {
    private val appContext = context.applicationContext

    companion object {
        val PERMISSIONS: Set<String> = setOf(
            HealthPermission.getReadPermission(HeartRateRecord::class),
            HealthPermission.getReadPermission(StepsRecord::class),
            HealthPermission.getReadPermission(SleepSessionRecord::class),
            HealthPermission.getReadPermission(ExerciseSessionRecord::class)
        )

        fun isAvailable(context: Context): Boolean =
            HealthConnectClient.getSdkStatus(
                context,
                HealthConnectClient.DEFAULT_PROVIDER_PACKAGE_NAME
            ) == HealthConnectClient.SDK_AVAILABLE
    }

    private fun client(): HealthConnectClient? =
        if (isAvailable(appContext)) HealthConnectClient.getOrCreate(appContext) else null

    suspend fun grantedPermissions(): Set<String> =
        client()?.permissionController?.getGrantedPermissions().orEmpty()

    suspend fun readRecentSnapshot(
        now: Instant = Instant.now(),
        lookbackDays: Long = 7
    ): HealthConnectSnapshot {
        require(lookbackDays in 1..30) { "Lookback must be between 1 and 30 days" }
        val healthClient = client()
            ?: return HealthConnectSnapshot.unavailable("Health Connect is unavailable")
        val granted = healthClient.permissionController.getGrantedPermissions()
        val missing = PERMISSIONS - granted
        if (missing.isNotEmpty()) {
            return HealthConnectSnapshot.permissionRequired(missing.size)
        }

        val start = now.minus(Duration.ofDays(lookbackDays))
        val range = TimeRangeFilter.between(start, now)
        val heart = healthClient.readRecords(
            ReadRecordsRequest(
                recordType = HeartRateRecord::class,
                timeRangeFilter = range,
                pageSize = 1000
            )
        ).records
        val steps = healthClient.readRecords(
            ReadRecordsRequest(
                recordType = StepsRecord::class,
                timeRangeFilter = range,
                pageSize = 1000
            )
        ).records
        val sleep = healthClient.readRecords(
            ReadRecordsRequest(
                recordType = SleepSessionRecord::class,
                timeRangeFilter = range,
                pageSize = 1000
            )
        ).records
        val exercise = healthClient.readRecords(
            ReadRecordsRequest(
                recordType = ExerciseSessionRecord::class,
                timeRangeFilter = range,
                pageSize = 1000
            )
        ).records

        return HealthConnectSnapshot(
            available = true,
            permissionRequiredCount = 0,
            lookbackDays = lookbackDays,
            heartRateRecordCount = heart.size,
            heartRateSampleCount = heart.sumOf { it.samples.size },
            latestHeartRateAt = heart.flatMap { it.samples }.maxOfOrNull { it.time },
            stepsRecordCount = steps.size,
            stepsTotal = steps.sumOf { it.count },
            sleepSessionCount = sleep.size,
            sleepMinutes = sleep.sumOf {
                Duration.between(it.startTime, it.endTime).toMinutes().coerceAtLeast(0)
            },
            exerciseSessionCount = exercise.size,
            source = "Android Health Connect",
            observedAt = now,
            message = "Read locally from Health Connect; nothing was transmitted."
        )
    }
}

data class HealthConnectSnapshot(
    val available: Boolean,
    val permissionRequiredCount: Int,
    val lookbackDays: Long,
    val heartRateRecordCount: Int,
    val heartRateSampleCount: Int,
    val latestHeartRateAt: Instant?,
    val stepsRecordCount: Int,
    val stepsTotal: Long,
    val sleepSessionCount: Int,
    val sleepMinutes: Long,
    val exerciseSessionCount: Int,
    val source: String,
    val observedAt: Instant,
    val message: String
) {
    companion object {
        fun unavailable(reason: String) = HealthConnectSnapshot(
            available = false, permissionRequiredCount = 0, lookbackDays = 7,
            heartRateRecordCount = 0, heartRateSampleCount = 0, latestHeartRateAt = null,
            stepsRecordCount = 0, stepsTotal = 0, sleepSessionCount = 0, sleepMinutes = 0,
            exerciseSessionCount = 0, source = "Android Health Connect",
            observedAt = Instant.now(), message = reason
        )

        fun permissionRequired(count: Int) = unavailable(
            "$count Health Connect permissions are not granted. No records were read."
        ).copy(permissionRequiredCount = count)
    }
}
