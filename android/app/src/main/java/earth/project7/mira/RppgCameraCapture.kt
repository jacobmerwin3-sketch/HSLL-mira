package earth.project7.mira

import android.util.Size
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.core.content.ContextCompat
import java.nio.ByteBuffer
import java.util.ArrayDeque
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import kotlin.math.sqrt

/**
 * Experimental fingertip camera PPG. The owner must explicitly start the session
 * after granting CAMERA permission. Frames are analyzed in memory and are not saved.
 * This is a wellness prototype, not a medical device or validated pulse monitor.
 */
@Composable
fun RppgCameraCapture(
    active: Boolean,
    onStatus: (String) -> Unit,
    onPulse: (Int?) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(active, lifecycleOwner) {
        if (!active) {
            onStatus("Stopped")
            onPulse(null)
            onDispose { }
        } else {
            val mainExecutor = ContextCompat.getMainExecutor(context)
            val analysisExecutor: ExecutorService = Executors.newSingleThreadExecutor()
            val providerFuture = ProcessCameraProvider.getInstance(context)
            var provider: ProcessCameraProvider? = null
            var analysis: ImageAnalysis? = null
            var disposed = false

            onStatus("Starting rear camera · place fingertip over lens and flash")
            providerFuture.addListener({
                if (disposed) return@addListener
                try {
                    provider = providerFuture.get()
                    val useCase = ImageAnalysis.Builder()
                        .setTargetResolution(Size(320, 240))
                        .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build()
                    useCase.setAnalyzer(analysisExecutor, FingerPpgAnalyzer { bpm, quality ->
                        mainExecutor.execute {
                            onStatus(quality)
                            onPulse(bpm)
                        }
                    })
                    analysis = useCase
                    val camera = provider!!.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        useCase
                    )
                    camera.cameraControl.enableTorch(true)
                } catch (error: Exception) {
                    mainExecutor.execute {
                        onStatus("Camera unavailable: ${error.message ?: "unknown error"}")
                        onPulse(null)
                    }
                }
            }, mainExecutor)

            onDispose {
                try {
                    disposed = true
                    analysis?.clearAnalyzer()
                    analysis?.let { useCase -> provider?.unbind(useCase) }
                    provider?.let { it.unbindAll() }
                } catch (_: Exception) {
                    // Camera may have been released by the lifecycle already.
                }
                analysisExecutor.shutdownNow()
                onPulse(null)
                onStatus("Stopped")
            }
        }
    }
}

private class FingerPpgAnalyzer(
    private val onEstimate: (Int?, String) -> Unit
) : ImageAnalysis.Analyzer {
    private val samples = ArrayDeque<Pair<Long, Double>>()
    private var lastReport = 0L

    override fun analyze(image: ImageProxy) {
        try {
            val plane = image.planes.firstOrNull() ?: return
            val red = meanRedInCenter(
                plane.buffer,
                image.width,
                image.height,
                plane.rowStride,
                plane.pixelStride
            )
            val now = image.imageInfo.timestamp
            samples.addLast(now to red)
            while (samples.isNotEmpty() && now - samples.first().first > 12_000_000_000L) {
                samples.removeFirst()
            }

            if (now - lastReport < 500_000_000L) return
            lastReport = now

            if (red < 35.0 || red > 245.0) {
                onEstimate(null, "Adjust fingertip · cover rear lens and flash")
                return
            }
            if (samples.size < 90) {
                onEstimate(null, "Calibrating signal · keep still")
                return
            }

            val values = samples.toList()
            val detrended = values.indices.map { index ->
                val from = (index - 15).coerceAtLeast(0)
                val to = (index + 15).coerceAtMost(values.lastIndex)
                val baseline = values.subList(from, to + 1).map { it.second }.average()
                values[index].second - baseline
            }
            val mean = detrended.average()
            val std = sqrt(detrended.map { (it - mean) * (it - mean) }.average())
            if (std < 0.12) {
                onEstimate(null, "Weak pulse signal · adjust pressure and stay still")
                return
            }

            val threshold = mean + std * 0.35
            val peaks = mutableListOf<Long>()
            for (i in 1 until detrended.lastIndex) {
                val t = values[i].first
                if (detrended[i] > threshold &&
                    detrended[i] >= detrended[i - 1] &&
                    detrended[i] > detrended[i + 1] &&
                    (peaks.isEmpty() || t - peaks.last() >= 350_000_000L)
                ) {
                    peaks += t
                }
            }

            val intervals = peaks.zipWithNext { a, b -> b - a }
                .filter { it in 350_000_000L..1_500_000_000L }
                .takeLast(6)
            if (intervals.size < 2) {
                onEstimate(null, "Finding pulse rhythm · keep fingertip steady")
                return
            }
            val sorted = intervals.sorted()
            val median = sorted[sorted.size / 2].toDouble()
            val bpm = (60_000_000_000.0 / median).toInt()
            if (bpm in 40..180) {
                onEstimate(bpm, "Experimental camera estimate · not medically validated")
            } else {
                onEstimate(null, "Signal outside supported range · reposition fingertip")
            }
        } catch (_: Exception) {
            onEstimate(null, "Signal processing retrying")
        } finally {
            image.close()
        }
    }

    private fun meanRedInCenter(
        buffer: ByteBuffer,
        width: Int,
        height: Int,
        rowStride: Int,
        pixelStride: Int
    ): Double {
        val data = buffer.duplicate()
        val left = width / 4
        val right = width * 3 / 4
        val top = height / 4
        val bottom = height * 3 / 4
        var total = 0L
        var count = 0
        val stepX = 4
        val stepY = 4
        for (y in top until bottom step stepY) {
            for (x in left until right step stepX) {
                val offset = y * rowStride + x * pixelStride
                if (offset + 1 < data.limit()) {
                    total += data.get(offset + 1).toInt() and 0xff
                    count++
                }
            }
        }
        return if (count == 0) 0.0 else total.toDouble() / count
    }
}
