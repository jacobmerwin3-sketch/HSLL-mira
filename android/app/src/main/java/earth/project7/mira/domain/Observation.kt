package earth.project7.mira.domain

import java.time.Instant

enum class ObservationDomain { BIOLOGICAL, ENVIRONMENTAL, DIGITAL }

enum class SourceState {
    CONNECTED, DISCONNECTED, PERMISSION_DENIED, UNAVAILABLE, ERROR, STALE, NOT_CONFIGURED
}

data class ObservationSource(
    val id: String,
    val type: String,
    val providerVersion: String? = null
) {
    init {
        require(id.isNotBlank()) { "Source id must not be blank" }
        require(type.isNotBlank()) { "Source type must not be blank" }
    }
}

data class ObservationProvenance(
    val method: String,
    val synthetic: Boolean,
    val consentReference: String? = null,
    val quality: String? = null
) {
    init { require(method.isNotBlank()) { "Provenance method must not be blank" } }
}

data class Observation(
    val id: String,
    val domain: ObservationDomain,
    val metric: String,
    val value: String?,
    val unit: String?,
    val source: ObservationSource,
    val observedAt: Instant,
    val receivedAt: Instant,
    val state: SourceState,
    val provenance: ObservationProvenance
) {
    init {
        require(id.isNotBlank()) { "Observation id must not be blank" }
        require(metric.isNotBlank()) { "Metric must not be blank" }
        require(!receivedAt.isBefore(observedAt)) { "Received time cannot precede observed time" }
        when (state) {
            SourceState.CONNECTED -> require(value != null) {
                "A connected observation must contain a value"
            }
            SourceState.DISCONNECTED,
            SourceState.PERMISSION_DENIED,
            SourceState.UNAVAILABLE,
            SourceState.ERROR,
            SourceState.NOT_CONFIGURED -> require(value == null) {
                "Unavailable observations must not contain a value"
            }
            SourceState.STALE -> Unit // A stale value may be retained, but must be labeled stale.
        }
    }
}
