package earth.project7.mira.data

import earth.project7.mira.domain.Observation
import earth.project7.mira.domain.ObservationDomain
import earth.project7.mira.domain.ObservationProvenance
import earth.project7.mira.domain.ObservationSource
import earth.project7.mira.domain.SourceState
import java.time.Instant
import org.junit.Assert.assertThrows
import org.junit.Test

class ObservationPersistencePolicyTest {
    private fun observation(synthetic: Boolean) = Observation(
        id = "test-observation",
        domain = ObservationDomain.BIOLOGICAL,
        metric = "heart_rate",
        value = "72",
        unit = "beats/min",
        source = ObservationSource(id = "test-source", type = "TEST"),
        observedAt = Instant.parse("2026-12-23T18:20:00Z"),
        receivedAt = Instant.parse("2026-12-23T18:20:01Z"),
        state = SourceState.CONNECTED,
        provenance = ObservationProvenance(method = "test", synthetic = synthetic)
    )

    @Test
    fun allowsSyntheticFixturePersistence() {
        requireSyntheticObservation(observation(synthetic = true))
    }

    @Test
    fun rejectsRealObservationPersistence() {
        assertThrows(IllegalArgumentException::class.java) {
            requireSyntheticObservation(observation(synthetic = false))
        }
    }
}
