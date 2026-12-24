package earth.project7.mira

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import earth.project7.mira.data.GeminiNanoAnalyzer
import earth.project7.mira.data.PixelTelemetryCollector
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    private lateinit var telemetry: PixelTelemetryCollector
    private val geminiOutput = mutableStateOf("Gemini Nano has not been checked.")
    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        telemetry.stop()
        telemetry.start()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        telemetry = PixelTelemetryCollector(this)
        setContent {
            EarthMirrorApp(
                bio = telemetry.bio,
                envio = telemetry.envio,
                digital = telemetry.digital,
                energy = telemetry.energy,
                sensors = telemetry.availableSensors,
                geminiOutput = geminiOutput.value,
                onGrantPermissions = { requestSensorPermissions() },
                onAnalyzeWithGemini = { analyzeWithGeminiNano() }
            )
        }
    }

    override fun onStart() {
        super.onStart()
        telemetry.start()
    }

    override fun onStop() {
        telemetry.stop()
        super.onStop()
    }

    private fun requestSensorPermissions() {
        val required = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= 29 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACTIVITY_RECOGNITION) != PackageManager.PERMISSION_GRANTED
        ) required += Manifest.permission.ACTIVITY_RECOGNITION
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.BODY_SENSORS) != PackageManager.PERMISSION_GRANTED) {
            required += Manifest.permission.BODY_SENSORS
        }
        if (required.isEmpty()) {
            telemetry.stop()
            telemetry.start()
        } else {
            permissionLauncher.launch(required.toTypedArray())
        }
    }

    private fun analyzeWithGeminiNano() {
        lifecycleScope.launch {
            geminiOutput.value = "Checking on-device Gemini Nano availability…"
            val snapshot = buildString {
                appendLine("BIO: ${telemetry.bio.toMap()}")
                appendLine("ENVIO: ${telemetry.envio.toMap()}")
                appendLine("DIGITAL: ${telemetry.digital.toMap()}")
                appendLine("ENERGY: ${telemetry.energy.toMap()}")
                appendLine("Available hardware sensors: ${telemetry.availableSensors.toList()}")
            }
            geminiOutput.value = withContext(Dispatchers.IO) {
                try {
                    GeminiNanoAnalyzer.analyze(snapshot)
                } catch (error: Exception) {
                    "Gemini Nano error: ${error.message ?: error.javaClass.simpleName}"
                }
            }
        }
    }
}

@Composable
private fun EarthMirrorApp(
    bio: Map<String, String>,
    envio: Map<String, String>,
    digital: Map<String, String>,
    energy: Map<String, String>,
    sensors: List<String>,
    geminiOutput: String,
    onGrantPermissions: () -> Unit,
    onAnalyzeWithGemini: () -> Unit
) {
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Earth Mirror", style = MaterialTheme.typography.headlineLarge)
                Text("Pixel live telemetry · foreground collection", style = MaterialTheme.typography.bodyMedium)
                Button(onClick = onGrantPermissions, modifier = Modifier.fillMaxWidth()) {
                    Text("Grant activity and heart-rate sensor access")
                }
                DomainCard("BIO · Biological", bio)
                DomainCard("ENVIO · Environmental", envio)
                DomainCard("DIGITAL · Device telemetry", digital)
                DomainCard("ENERGY · Device power", energy)
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Discovered hardware sensors (${sensors.size})", style = MaterialTheme.typography.titleMedium)
                        if (sensors.isEmpty()) Text("Waiting for Android sensor inventory…")
                        sensors.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
                    }
                }
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Pixel AI · Gemini Nano", style = MaterialTheme.typography.titleMedium)
                        Text("Run a local measurement-quality review on the current four-domain snapshot.")
                        Button(onClick = onAnalyzeWithGemini, modifier = Modifier.fillMaxWidth()) {
                            Text("Analyze readings with Gemini Nano")
                        }
                        Text(geminiOutput, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Text(
                    "Collection and Gemini Nano analysis run locally in the foreground. No personal readings are persisted or transmitted. " +
                        "Unavailable hardware and denied permissions remain unavailable; no values are fabricated.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun DomainCard(title: String, values: Map<String, String>) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            if (values.isEmpty()) Text("No readings available yet.")
            values.toSortedMap().forEach { (key, value) ->
                Text("$key: $value", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
