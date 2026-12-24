package earth.project7.mira.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CameraPpgEstimatorTest {
    @Test fun rejectsNonIncreasingTimestamps() {
        val estimator = CameraPpgEstimator()
        assertNull(estimator.addSample(1000, 120f))
        assertNull(estimator.addSample(1000, 130f))
    }

    @Test fun doesNotInventEstimateFromFlatSignal() {
        val estimator = CameraPpgEstimator()
        var result: PulseEstimate? = null
        for (i in 0..120) result = estimator.addSample(i * 100L, 120f)
        assertNull(result)
    }

    @Test fun estimatesRegularSyntheticPulseSignal() {
        val estimator = CameraPpgEstimator()
        var result: PulseEstimate? = null
        for (i in 0..240) {
            val t = i * 50L
            val phase = (t % 800L).toFloat() / 800f
            val pulse = if (phase < 0.12f) 28f * (1f - phase / 0.12f) else 0f
            result = estimator.addSample(t, 120f + pulse)
        }
        assertEquals(75, result?.bpm)
    }

    @Test fun estimatesNarrowPulseWaveformWithoutLosingItsHighTail() {
        val estimator = CameraPpgEstimator()
        var result: PulseEstimate? = null
        for (i in 0..480) {
            val t = i * 25L
            val phase = (t % 750L).toFloat() / 750f
            val pulse = if (phase < 0.08f) 24f * (1f - phase / 0.08f) else 0f
            result = estimator.addSample(t, 118f + pulse)
        }
        assertEquals(80, result?.bpm)
    }
}
