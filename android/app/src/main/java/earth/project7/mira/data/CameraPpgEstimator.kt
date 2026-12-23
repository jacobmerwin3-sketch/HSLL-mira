package earth.project7.mira.data

import kotlin.math.abs
import kotlin.math.max

data class PulseEstimate(
    val bpm: Int,
    val confidence: Float,
    val sampleCount: Int,
    val measuredAtEpochMs: Long
)

/**
 * Estimates pulse from fingertip PPG brightness samples captured by the rear camera.
 * This is an experimental wellness estimate, not a medical measurement.
 */
class CameraPpgEstimator(
    private val windowMs: Long = 12_000L,
    private val minIntervalMs: Long = 350L,
    private val maxIntervalMs: Long = 1_500L
) {
    private val samples = ArrayDeque<Pair<Long, Float>>()

    fun addSample(timestampMs: Long, redMean: Float): PulseEstimate? {
        if (!redMean.isFinite() || redMean <= 0f) return null
        if (samples.lastOrNull()?.first?.let { timestampMs <= it } == true) return null
        samples.addLast(timestampMs to redMean)
        while (samples.isNotEmpty() && timestampMs - samples.first().first > windowMs) {
            samples.removeFirst()
        }
        if (samples.size < 40 || timestampMs - samples.first().first < 8_000L) return null

        val values = samples.map { it.second }.sorted()
        // Camera PPG pulses occupy a short part of each cycle. An 85th percentile
        // can equal the baseline and erase the pulse entirely at common frame rates.
        // Use a high-tail percentile while retaining a low-tail baseline estimate.
        val low = percentile(values, 0.05f)
        val high = percentile(values, 0.98f)
        val amplitude = high - low
        if (amplitude < max(1.5f, high * 0.008f)) return null
        val threshold = low + amplitude * 0.55f
        val points = samples.toList()
        val peaks = mutableListOf<Long>()
        var lastPeak = Long.MIN_VALUE
        for (i in 1 until points.lastIndex) {
            val (time, value) = points[i]
            if (value >= threshold && value >= points[i - 1].second &&
                value > points[i + 1].second &&
                (lastPeak == Long.MIN_VALUE || time - lastPeak >= minIntervalMs)) {
                peaks += time
                lastPeak = time
            }
        }
        if (peaks.size < 5) return null
        val intervals = peaks.zipWithNext { a, b -> b - a }
            .filter { it in minIntervalMs..maxIntervalMs }
        if (intervals.size < 4) return null
        val sorted = intervals.sorted()
        val median = sorted[sorted.size / 2].toFloat()
        val bpm = (60_000f / median).toInt().coerceIn(40, 180)
        val deviations = intervals.map { abs(it - median) }.sorted()
        val mad = deviations[deviations.size / 2]
        val regularity = (1f - mad / median).coerceIn(0f, 1f)
        val amplitudeScore = (amplitude / max(high, 1f) * 18f).coerceIn(0f, 1f)
        val confidence = (0.65f * regularity + 0.35f * amplitudeScore).coerceIn(0f, 1f)
        if (confidence < 0.35f) return null
        return PulseEstimate(bpm, confidence, samples.size, timestampMs)
    }

    fun reset() = samples.clear()

    private fun percentile(sorted: List<Float>, fraction: Float): Float {
        val index = ((sorted.size - 1) * fraction).toInt().coerceIn(0, sorted.lastIndex)
        return sorted[index]
    }
}
