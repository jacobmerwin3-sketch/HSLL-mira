package earth.project7.mira.ui

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LocalLifecycleOwner
import earth.project7.mira.data.CameraPulseCapture
import earth.project7.mira.data.HeartcorePulseChannel
import earth.project7.mira.data.PulseEstimate

@Composable
fun PixelLivePulseCard() {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    var active by remember { mutableStateOf(false) }
    var preview by remember { mutableStateOf<PreviewView?>(null) }
    var status by remember { mutableStateOf("Stopped. Start a measurement to use the rear camera and flash.") }
    var estimate by remember { mutableStateOf<PulseEstimate?>(null) }

    val permission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) active = true else status = "Camera permission denied. No pulse measurement was made."
    }

    DisposableEffect(active, preview) {
        if (active && preview != null) {
            CameraPulseCapture.start(
                context = context,
                owner = owner,
                previewView = preview!!,
                onEstimate = {
                    estimate = it
                    HeartcorePulseChannel.publish(it)
                },
                onStatus = { status = it }
            )
        }
        onDispose {
            CameraPulseCapture.stop()
            if (!active) HeartcorePulseChannel.clear()
        }
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Pixel live pulse · experimental", style = MaterialTheme.typography.titleMedium)
            Text("Place a fingertip gently over the rear camera and flash. Keep still. The camera analyzes frames in memory; it does not record video.")
            if (active) {
                AndroidView(
                    factory = { ctx -> PreviewView(ctx).also { preview = it } },
                    modifier = Modifier.fillMaxWidth().height(150.dp)
                )
            }
            estimate?.let {
                Text("${it.bpm} BPM", style = MaterialTheme.typography.headlineMedium)
                Text("Signal confidence: ${(it.confidence * 100).toInt()}% · ${it.sampleCount} frames")
                Text("Measured: ${it.measuredAtEpochMs}")
                Text("Published to the local Heartcore pulse channel.")
            }
            Text(status, style = MaterialTheme.typography.bodySmall)
            Button(
                onClick = {
                    if (active) {
                        active = false
                        estimate = null
                        status = "Measurement stopped."
                    } else {
                        permission.launch(Manifest.permission.CAMERA)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (active) "Stop pulse measurement" else "Start live pulse measurement")
            }
            Text("Wellness experiment only; not a medical device or continuous background monitor.")
        }
    }
}
