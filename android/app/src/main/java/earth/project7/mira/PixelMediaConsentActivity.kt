package earth.project7.mira

import android.Manifest
import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/** Explicit-consent camera/audio observations. Raw media is never persisted or uploaded. */
class PixelMediaConsentActivity : ComponentActivity() {
    private val status = mutableStateOf("Microphone is stopped.")
    private val level = mutableStateOf("No sound-level sample yet.")
    private val cameraResult = mutableStateOf("Camera has not been used.")
    private var pollJob: Job? = null

    private val audioPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startAudioService()
        else status.value = "Microphone permission denied. No audio data collected."
    }

    private val cameraCapture = registerForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        cameraResult.value = if (bitmap == null) {
            "Camera capture cancelled. No image retained."
        } else {
            val brightness = calculateBrightness(bitmap)
            bitmap.recycle()
            "One-shot camera context processed locally · brightness index ${"%.1f".format(brightness)} / 255. Image discarded."
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(Modifier.fillMaxSize()) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("HSLL · Pixel media consent", style = MaterialTheme.typography.headlineMedium)
                        Text("Audio runs only after you press Start and stays visible in Android's foreground-service notification. It computes sound level only; it does not record, transcribe, save, or upload audio.")
                        Button(onClick = {
                            if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) ==
                                android.content.pm.PackageManager.PERMISSION_GRANTED
                            ) startAudioService() else audioPermission.launch(Manifest.permission.RECORD_AUDIO)
                        }, modifier = Modifier.fillMaxWidth()) { Text("Start local sound-level monitoring") }
                        Button(onClick = { stopAudioService() }, modifier = Modifier.fillMaxWidth()) {
                            Text("Stop microphone monitoring")
                        }
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(status.value)
                                Text(level.value)
                            }
                        }
                        Text("Camera is never continuously active. Each capture requires a separate tap and uses the Android camera app. A brightness feature is calculated in memory; the image is then discarded.")
                        Button(onClick = { cameraCapture.launch(null) }, modifier = Modifier.fillMaxWidth()) {
                            Text("Take one local camera observation")
                        }
                        Text(cameraResult.value)
                        Button(onClick = { shareAuthorizedSnapshot() }, modifier = Modifier.fillMaxWidth()) {
                            Text("Share selected HSLL summary with ChatGPT")
                        }
                        Text("Sharing is manual and sends only the displayed scalar summary, never raw media. No data is sent until you tap Share and choose an app.")
                        Button(onClick = { privacyBlackout() }, modifier = Modifier.fillMaxWidth()) {
                            Text("PRIVACY BLACKOUT · STOP + CLEAR LOCAL MEDIA DATA")
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        pollJob?.cancel()
        pollJob = lifecycleScope.launch {
            while (isActive) {
                val prefs = getSharedPreferences(PixelMediaTelemetryService.PREFS, MODE_PRIVATE)
                val state = prefs.getString(PixelMediaTelemetryService.KEY_STATE, "STOPPED") ?: "STOPPED"
                status.value = if (state == "ACTIVE_LOCAL_ONLY") "Microphone active · local processing only." else "Microphone state: $state"
                val db = prefs.getFloat(PixelMediaTelemetryService.KEY_DBFS, Float.NaN)
                val captured = prefs.getLong(PixelMediaTelemetryService.KEY_CAPTURED_AT, 0L)
                level.value = if (db.isNaN() || captured == 0L) "No sound-level sample yet."
                    else "Sound level: ${"%.1f".format(db)} dBFS · updated ${((System.currentTimeMillis() - captured) / 1000)}s ago"
                delay(1000)
            }
        }
    }

    override fun onPause() {
        pollJob?.cancel()
        pollJob = null
        super.onPause()
    }

    private fun startAudioService() {
        val intent = Intent(this, PixelMediaTelemetryService::class.java)
            .setAction(PixelMediaTelemetryService.ACTION_START)
        try {
            ContextCompat.startForegroundService(this, intent)
            status.value = "Starting microphone service…"
        } catch (error: Exception) {
            status.value = "Could not start microphone service: ${error.message ?: error.javaClass.simpleName}"
        }
    }

    private fun stopAudioService() {
        startService(Intent(this, PixelMediaTelemetryService::class.java).setAction(PixelMediaTelemetryService.ACTION_STOP))
        status.value = "Microphone stop requested."
    }

    /** One-tap defensive kill switch: stop capture and erase the cached media-derived scalars. */
    private fun privacyBlackout() {
        stopAudioService()
        getSharedPreferences(PixelMediaTelemetryService.PREFS, MODE_PRIVATE)
            .edit()
            .clear()
            .putString(PixelMediaTelemetryService.KEY_STATE, "PRIVACY_LOCKED")
            .apply()
        cameraResult.value = "Camera is idle. No image is retained."
        level.value = "Local media-derived values cleared."
        status.value = "PRIVACY LOCKED · microphone stop requested; local media cache cleared."
    }

    private fun shareAuthorizedSnapshot() {
        val prefs = getSharedPreferences(PixelMediaTelemetryService.PREFS, MODE_PRIVATE)
        val db = prefs.getFloat(PixelMediaTelemetryService.KEY_DBFS, Float.NaN)
        val capturedAt = prefs.getLong(PixelMediaTelemetryService.KEY_CAPTURED_AT, 0L)
        val audioSummary = if (db.isNaN() || capturedAt == 0L) "Audio level: unavailable"
            else "Audio level: ${"%.1f".format(db)} dBFS (sample age ${(System.currentTimeMillis() - capturedAt) / 1000}s)"
        val summary = "HSLL / Heartcore Soulprint — user-authorized local snapshot\n" +
            audioSummary + "\n" + cameraResult.value +
            "\nRaw audio/video was not included. This summary was shared by the user."
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, summary)
        }
        startActivity(Intent.createChooser(send, "Share HSLL snapshot"))
    }

    private fun calculateBrightness(bitmap: Bitmap): Double {
        val stepX = maxOf(1, bitmap.width / 32)
        val stepY = maxOf(1, bitmap.height / 32)
        var total = 0.0
        var count = 0
        var y = 0
        while (y < bitmap.height) {
            var x = 0
            while (x < bitmap.width) {
                val pixel = bitmap.getPixel(x, y)
                val red = (pixel shr 16) and 0xff
                val green = (pixel shr 8) and 0xff
                val blue = pixel and 0xff
                total += 0.2126 * red + 0.7152 * green + 0.0722 * blue
                count++
                x += stepX
            }
            y += stepY
        }
        return if (count == 0) 0.0 else total / count
    }
}
