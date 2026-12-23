package earth.project7.mira.data

import earth.project7.mira.domain.ObservationDomain
import earth.project7.mira.domain.SourceState
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class HealthConnectObservationMappingTest {
    @Test
    fun healthConnectHeartRateMapsToRealBiologicalSoulprintObservation() {
        val measuredAt = Instant.parse("2026-12-23T18:20:00Z")
        val receivedAt = measuredAt.plusSeconds(4)
        val observation = HealthConnectReader.HeartRateSample(
            beatsPerMinute = 72,
            measuredAt = measuredAt,
            sourceApp = "com.example.wearable"
        ).toObservation(receivedAt)

        assertEquals(ObservationDomain.BIOLOGICAL, observation.domain)
        assertEquals("heart_rate", observation.metric)
        assertEquals("72", observation.value)
        assertEquals("beats/min", observation.unit)
        assertEquals("health-connect:com.example.wearable", observation.source.id)
        assertEquals("HEALTH_CONNECT", observation.source.type)
        assertEquals(measuredAt, observation.observedAt)
        assertEquals(receivedAt, observation.receivedAt)
        assertEquals(SourceState.CONNECTED, observation.state)
        assertEquals("health_connect_api", observation.provenance.method)
        assertFalse(observation.provenance.synthetic)
    }
}
