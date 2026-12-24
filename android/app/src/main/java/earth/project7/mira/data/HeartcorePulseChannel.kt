package earth.project7.mira.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * In-process, local-only pulse channel for Mira/Heartcore consumers.
 * No network transport is configured by this class.
 */
data class PulseObservation(
    val bpm: Int,
    val confidence: Float,
    val sourceId: String,
    val observedAtEpochMs: Long,
    val provenance: String = "camera-ppg-estimate"
)

object HeartcorePulseChannel {
    private val mutableLatest = MutableStateFlow<PulseObservation?>(null)
    val latest: StateFlow<PulseObservation?> = mutableLatest.asStateFlow()

    fun publish(estimate: PulseEstimate) {
        mutableLatest.value = PulseObservation(
            bpm = estimate.bpm,
            confidence = estimate.confidence,
            sourceId = "pixel-rear-camera-ppg",
            observedAtEpochMs = estimate.measuredAtEpochMs
        )
    }

    fun clear() {
        mutableLatest.value = null
    }
}
