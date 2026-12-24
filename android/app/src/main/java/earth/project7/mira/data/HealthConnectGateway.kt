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

/**
 * Read-only, user-authorized Health Connect adapter.
 *
 * Each record family is read only when its own permission is granted. A missing
 * permission for one category never blocks access to another category. No data
 * is uploaded or written by this adapter.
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
            HealthConnectClient.getSdkStatus(context) == HealthConnectClient.SDK_AVAILABLE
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
        if (granted.intersect(PERMISSIONS).isEmpty()) {
            return HealthConnectSnapshot.permissionRequired(PERMISSIONS.size)
        }

        val start = now.minus(Duration.ofDays(lookbackDays))
        val range = TimeRangeFilter.between(start, now)

        // Least privilege: a category is queried only after its own grant exists.
        val heart = if (HealthPermission.getReadPermission(HeartRateRecord::class) in granted) {
            healthClient.readRecords(
                ReadRecordsRequest(
                    recordType = HeartRateRecord::class,
                    timeRangeFilter = range,
                    pageSize = 1000
                )
            ).records
        } else emptyList()

        val steps = if (HealthPermission.getReadPermission(StepsRecord::class) in granted) {
            healthClient.readRecords(
                ReadRecordsRequest(
                    recordType = StepsRecord::class,
                    timeRangeFilter = range,
                    pageSize = 1000
                )
            ).records
        } else emptyList()

        val sleep = if (HealthPermission.getReadPermission(SleepSessionRecord::class) in granted) {
            healthClient.readRecords(
                ReadRecordsRequest(
                    recordType = SleepSessionRecord::class,
                    timeRangeFilter = range,
                    pageSize = 1000
                )
            ).records
        } else emptyList()

        val exercise = if (HealthPermission.getReadPermission(ExerciseSessionRecord::class) in granted) {
            healthClient.readRecords(
                ReadRecordsRequest(
                    recordType = ExerciseSessionRecord::class,
                    timeRangeFilter = range,
                    pageSize = 1000
                )
            ).records
        } else emptyList()

        val message = buildString {
            append("Read locally from Health Connect; nothing was transmitted.")
            if (missing.isNotEmpty()) {
                append(" ")
                append(missing.size)
                append(" categories were skipped because permission was not granted.")
            }
        }

        return HealthConnectSnapshot(
            available = true,
            permissionRequiredCount = missing.size,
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
            message = message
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
            "No Health Connect categories are authorized. No records were read."
        ).copy(permissionRequiredCount = count)
    }
}
