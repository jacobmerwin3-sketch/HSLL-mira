package earth.project7.mira.data

import android.content.Context
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.HeartRateRecord
import androidx.health.connect.client.records.SleepSessionRecord
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.records.TotalCaloriesBurnedRecord
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import java.time.Instant
import kotlin.reflect.KClass

/**
 * Read-only Health Connect adapter.
 *
 * Health Connect is a data exchange/store, not a sensor. This adapter never
 * fabricates readings and only reads records after the owner grants each
 * requested permission in Android's Health Connect permission UI.
 */
object HealthConnectReader {
    enum class Availability { AVAILABLE, UPDATE_REQUIRED, UNAVAILABLE }

    data class HeartRatePoint(val time: Instant, val beatsPerMinute: Long)
    data class StepsTotal(val startTime: Instant, val endTime: Instant, val count: Long)
    data class CaloriesTotal(val startTime: Instant, val endTime: Instant, val kilocalories: Double)
    data class SleepWindow(val startTime: Instant, val endTime: Instant)

    val requiredReadPermissions: Set<String> = setOf(
        HealthPermission.getReadPermission(HeartRateRecord::class),
        HealthPermission.getReadPermission(StepsRecord::class),
        HealthPermission.getReadPermission(SleepSessionRecord::class),
        HealthPermission.getReadPermission(TotalCaloriesBurnedRecord::class)
    )

    fun availability(context: Context): Availability =
        when (HealthConnectClient.getSdkStatus(context)) {
            HealthConnectClient.SDK_AVAILABLE -> Availability.AVAILABLE
            HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED -> Availability.UPDATE_REQUIRED
            else -> Availability.UNAVAILABLE
        }

    private fun client(context: Context): HealthConnectClient {
        check(availability(context) == Availability.AVAILABLE) {
            "Health Connect is not available or needs an update."
        }
        return HealthConnectClient.getOrCreate(context)
    }

    suspend fun grantedReadPermissions(context: Context): Set<String> =
        client(context).permissionController.getGrantedPermissions()
            .intersect(requiredReadPermissions)

    suspend fun readHeartRate(
        context: Context,
        start: Instant,
        end: Instant
    ): List<HeartRatePoint> {
        val healthClient = client(context)
        requirePermission(healthClient, HealthPermission.getReadPermission(HeartRateRecord::class))
        return healthClient.readRecords(
            ReadRecordsRequest(
                recordType = HeartRateRecord::class,
                timeRangeFilter = TimeRangeFilter.between(start, end)
            )
        ).records.flatMap { record ->
            record.samples.map { sample -> HeartRatePoint(sample.time, sample.beatsPerMinute) }
        }.sortedBy { it.time }
    }

    suspend fun readSteps(
        context: Context,
        start: Instant,
        end: Instant
    ): List<StepsTotal> {
        val healthClient = client(context)
        requirePermission(healthClient, HealthPermission.getReadPermission(StepsRecord::class))
        return healthClient.readRecords(
            ReadRecordsRequest(
                recordType = StepsRecord::class,
                timeRangeFilter = TimeRangeFilter.between(start, end)
            )
        ).records.map { StepsTotal(it.startTime, it.endTime, it.count) }
    }

    suspend fun readCalories(
        context: Context,
        start: Instant,
        end: Instant
    ): List<CaloriesTotal> {
        val healthClient = client(context)
        requirePermission(healthClient, HealthPermission.getReadPermission(TotalCaloriesBurnedRecord::class))
        return healthClient.readRecords(
            ReadRecordsRequest(
                recordType = TotalCaloriesBurnedRecord::class,
                timeRangeFilter = TimeRangeFilter.between(start, end)
            )
        ).records.map {
            CaloriesTotal(it.startTime, it.endTime, it.energy.inKilocalories)
        }
    }

    suspend fun readSleep(
        context: Context,
        start: Instant,
        end: Instant
    ): List<SleepWindow> {
        val healthClient = client(context)
        requirePermission(healthClient, HealthPermission.getReadPermission(SleepSessionRecord::class))
        return healthClient.readRecords(
            ReadRecordsRequest(
                recordType = SleepSessionRecord::class,
                timeRangeFilter = TimeRangeFilter.between(start, end)
            )
        ).records.map { SleepWindow(it.startTime, it.endTime) }
    }

    private suspend fun requirePermission(client: HealthConnectClient, permission: String) {
        check(permission in client.permissionController.getGrantedPermissions()) {
            "Health Connect permission has not been granted: $permission"
        }
    }
}
