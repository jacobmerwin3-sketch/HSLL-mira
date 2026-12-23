package earth.project7.mira

import earth.project7.mira.domain.Observation
import earth.project7.mira.domain.ObservationDomain
import earth.project7.mira.domain.ObservationProvenance
import earth.project7.mira.domain.ObservationSource
import earth.project7.mira.domain.SourceState
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ObservationStateTest {
    private val timestamp = Instant.parse("2026-12-22T12:00:00Z")
    private val source = ObservationSource("health-connect", "HEALTH_CONNECT")
    private val provenance = ObservationProvenance("platform_api", synthetic = false)

    @Test fun disconnectedSourcesMustNotShowAReading() {
        val observation = Observation(
            id = "obs-1", domain = ObservationDomain.BIOLOGICAL,
            metric = "heart_rate", value = null, unit = "beats/min",
            source = source, observedAt = timestamp, receivedAt = timestamp,
            state = SourceState.DISCONNECTED, provenance = provenance
        )
        assertEquals(SourceState.DISCONNECTED, observation.state)
        assertEquals(null, observation.value)
    }

    @Test fun connectedObservationRequiresAValue() {
        assertThrows(IllegalArgumentException::class.java) {
            Observation(
                id = "obs-2", domain = ObservationDomain.BIOLOGICAL,
                metric = "heart_rate", value = null, unit = "beats/min",
                source = source, observedAt = timestamp, receivedAt = timestamp,
                state = SourceState.CONNECTED, provenance = provenance
            )
        }
    }

    @Test fun disconnectedObservationCannotContainAReading() {
        assertThrows(IllegalArgumentException::class.java) {
            Observation(
                id = "obs-3", domain = ObservationDomain.BIOLOGICAL,
                metric = "heart_rate", value = "72", unit = "beats/min",
                source = source, observedAt = timestamp, receivedAt = timestamp,
                state = SourceState.DISCONNECTED, provenance = provenance
            )
        }
    }

    @Test fun receivedTimeCannotPrecedeObservationTime() {
        assertThrows(IllegalArgumentException::class.java) {
            Observation(
                id = "obs-4", domain = ObservationDomain.ENVIRONMENTAL,
                metric = "temperature", value = "20.0", unit = "Cel",
                source = ObservationSource("environment", "SENSOR"),
                observedAt = timestamp, receivedAt = timestamp.minusSeconds(1),
                state = SourceState.CONNECTED, provenance = provenance
            )
        }
    }
}
