package earth.project7.mira.data

import android.content.Context
import android.util.Size
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

/**
 * User-started fingertip camera PPG. Requires the fingertip to cover the rear camera
 * and flash. Frames are analyzed in memory and are never saved or transmitted.
 */
class CameraPulseCapture private constructor(
    private val provider: ProcessCameraProvider,
    private val analysis: ImageAnalysis,
    private val executor: ExecutorService,
    private val camera: androidx.camera.core.Camera
) : AutoCloseable {
    override fun close() {
        camera.cameraControl.enableTorch(false)
        provider.unbind(analysis)
        executor.shutdown()
    }

    companion object {
        fun start(
            context: Context,
            owner: LifecycleOwner,
            previewView: PreviewView,
            onEstimate: (PulseEstimate) -> Unit,
            onStatus: (String) -> Unit
        ) {
            val future = ProcessCameraProvider.getInstance(context)
            future.addListener({
                try {
                    val provider = future.get()
                    val executor = Executors.newSingleThreadExecutor()
                    val estimator = CameraPpgEstimator()
                    val active = AtomicBoolean(true)
                    val preview = Preview.Builder().build().also {
                        it.setSurfaceProvider(previewView.surfaceProvider)
                    }
                    val analysis = ImageAnalysis.Builder()
                        .setTargetResolution(Size(640, 480))
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build()
                    analysis.setAnalyzer(executor) { image ->
                        try {
                            if (active.get()) {
                                val red = centerRedMean(image)
                                val estimate = estimator.addSample(
                                    image.imageInfo.timestamp / 1_000_000L,
                                    red
                                )
                                if (estimate != null) onEstimate(estimate)
                            }
                        } catch (_: Exception) {
                            onStatus("Camera signal unavailable. Reposition your fingertip.")
                        } finally {
                            image.close()
                        }
                    }
                    provider.unbindAll()
                    val camera = provider.bindToLifecycle(
                        owner, CameraSelector.DEFAULT_BACK_CAMERA, preview, analysis
                    )
                    camera.cameraControl.enableTorch(true)
                    onStatus("Measuring. Gently cover the rear camera and flash with your fingertip.")
                    // The lifecycle owns the camera; the UI closes this session on stop.
                    current = CameraPulseCapture(provider, analysis, executor, camera)
                    currentActive = active
                } catch (error: Exception) {
                    onStatus("Could not start camera pulse capture: ${error.message ?: "camera unavailable"}")
                }
            }, ContextCompat.getMainExecutor(context))
        }

        @Volatile private var current: CameraPulseCapture? = null
        @Volatile private var currentActive: AtomicBoolean? = null

        fun stop() {
            currentActive?.set(false)
            current?.close()
            current = null
            currentActive = null
        }

        private fun centerRedMean(image: ImageProxy): Float {
            val yPlane = image.planes[0]
            val uPlane = image.planes[1]
            val vPlane = image.planes[2]
            val width = image.width
            val height = image.height
            val left = width * 35 / 100
            val right = width * 65 / 100
            val top = height * 35 / 100
            val bottom = height * 65 / 100
            val yBuffer = yPlane.buffer
            val uBuffer = uPlane.buffer
            val vBuffer = vPlane.buffer
            var total = 0.0
            var count = 0
            for (y in top until bottom step 4) {
                for (x in left until right step 4) {
                    val yIndex = y * yPlane.rowStride + x * yPlane.pixelStride
                    val uvX = x / 2
                    val uvY = y / 2
                    val uIndex = uvY * uPlane.rowStride + uvX * uPlane.pixelStride
                    val vIndex = uvY * vPlane.rowStride + uvX * vPlane.pixelStride
                    if (yIndex < yBuffer.limit() && uIndex < uBuffer.limit() && vIndex < vBuffer.limit()) {
                        val yy = (yBuffer.get(yIndex).toInt() and 0xff).toFloat()
                        val vv = (vBuffer.get(vIndex).toInt() and 0xff).toFloat() - 128f
                        val red = (yy + 1.402f * vv).coerceIn(0f, 255f)
                        total += red
                        count++
                    }
                }
            }
            return if (count > 0) (total / count).toFloat() else 0f
        }
    }
}
