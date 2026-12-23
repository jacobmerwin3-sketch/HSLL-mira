package earth.project7.mira.data

import android.content.Context
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.HeartRateRecord
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import earth.project7.mira.domain.Observation
import earth.project7.mira.domain.ObservationDomain
import earth.project7.mira.domain.ObservationProvenance
import earth.project7.mira.domain.ObservationSource
import earth.project7.mira.domain.SourceState
import java.time.Instant
import java.time.temporal.ChronoUnit

/**
 * Read-only, user-authorized Health Connect adapter.
 *
 * Health Connect is a records store, not a continuous sensor stream. Every
 * returned sample preserves its recorded timestamp and originating app.
 * Raw personal readings are returned to the foreground caller only; this
 * adapter does not persist or transmit them.
 */
class HealthConnectReader(context: Context) {
    private val appContext = context.applicationContext

    enum class Availability { AVAILABLE, PROVIDER_UPDATE_REQUIRED, UNAVAILABLE }

    val readPermissions: Set<String> = setOf(
        HealthPermission.getReadPermission(HeartRateRecord::class)
    )

    fun availability(): Availability = when (
        HealthConnectClient.getSdkStatus(appContext, PROVIDER_PACKAGE)
    ) {
        HealthConnectClient.SDK_AVAILABLE -> Availability.AVAILABLE
        HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED ->
            Availability.PROVIDER_UPDATE_REQUIRED
        else -> Availability.UNAVAILABLE
    }

    private val client: HealthConnectClient
        get() = HealthConnectClient.getOrCreate(appContext)

    suspend fun grantedPermissions(): Set<String> {
        if (availability() != Availability.AVAILABLE) return emptySet()
        return client.permissionController.getGrantedPermissions()
    }

    /**
     * Reads a bounded recent window and follows every Health Connect page.
     * Historical and background access are intentionally not requested.
     */
    suspend fun readRecentHeartRate(hours: Long = DEFAULT_WINDOW_HOURS): List<HeartRateSample> {
        require(hours in 1..MAX_WINDOW_HOURS) {
            "Read window must be between 1 and $MAX_WINDOW_HOURS hours."
        }
        check(availability() == Availability.AVAILABLE) {
            "Health Connect is unavailable or requires a provider update."
        }
        check(readPermissions.all { it in client.permissionController.getGrantedPermissions() }) {
            "Heart-rate read permission has not been granted."
        }

        val end = Instant.now()
        val start = end.minus(hours, ChronoUnit.HOURS)
        val samples = mutableListOf<HeartRateSample>()
        var pageToken: String? = null

        do {
            val response = client.readRecords(
                ReadRecordsRequest(
                    recordType = HeartRateRecord::class,
                    timeRangeFilter = TimeRangeFilter.between(start, end),
                    ascendingOrder = false,
                    pageSize = PAGE_SIZE,
                    pageToken = pageToken
                )
            )
            response.records.forEach { record ->
                record.samples.forEach { sample ->
                    samples += HeartRateSample(
                        beatsPerMinute = sample.beatsPerMinute,
                        measuredAt = sample.time,
                        sourceApp = record.metadata.dataOrigin.packageName
                    )
                }
            }
            pageToken = response.pageToken
        } while (pageToken != null)

        return samples.sortedByDescending { it.measuredAt }
    }

    data class HeartRateSample(
        val beatsPerMinute: Long,
        val measuredAt: Instant,
        val sourceApp: String
    ) {
        /** Convert the provider record into the canonical Soulprint observation contract. */
        fun toObservation(receivedAt: Instant = Instant.now()): Observation {
            require(sourceApp.isNotBlank()) { "Health Connect source app must not be blank" }
            return Observation(
                id = "health-connect-heart-rate-${measuredAt.toEpochMilli()}-${beatsPerMinute}-${sourceApp.hashCode()}",
                domain = ObservationDomain.BIOLOGICAL,
                metric = "heart_rate",
                value = beatsPerMinute.toString(),
                unit = "beats/min",
                source = ObservationSource(
                    id = "health-connect:$sourceApp",
                    type = "HEALTH_CONNECT"
                ),
                observedAt = measuredAt,
                receivedAt = receivedAt,
                state = SourceState.CONNECTED,
                provenance = ObservationProvenance(
                    method = "health_connect_api",
                    synthetic = false
                )
            )
        }
    }

    private companion object {
        const val PROVIDER_PACKAGE = "com.google.android.apps.healthdata"
        const val DEFAULT_WINDOW_HOURS = 24L
        const val MAX_WINDOW_HOURS = 168L
        const val PAGE_SIZE = 500
    }
}
