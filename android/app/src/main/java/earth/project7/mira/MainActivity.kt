package earth.project7.mira

import android.Manifest
import android.content.pm.PackageManager
import android.content.Intent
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
import androidx.core.content.ContextCompat.startForegroundService
import androidx.lifecycle.lifecycleScope
import earth.project7.mira.data.GeminiNanoAnalyzer
import earth.project7.mira.data.HealthConnectReader
import earth.project7.mira.data.PixelTelemetryCollector
import earth.project7.mira.data.PixelTelemetryRuntime
import earth.project7.mira.service.PixelCollectionService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class MainActivity : ComponentActivity() {
    private lateinit var telemetry: PixelTelemetryCollector
    private lateinit var healthConnect: HealthConnectReader
    private val telemetryActive = mutableStateOf(false)
    private val telemetryStatus = mutableStateOf("Collection is stopped.")
    private val geminiOutput = mutableStateOf("Gemini Nano has not been checked.")
    private val healthStatus = mutableStateOf("Health Connect has not been checked.")
    private val healthSamples = mutableStateOf<List<HealthConnectReader.HeartRateSample>>(emptyList())

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        val hasHealthForegroundPrerequisite =
            (Build.VERSION.SDK_INT >= 29 &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.ACTIVITY_RECOGNITION) == PackageManager.PERMISSION_GRANTED) ||
            ContextCompat.checkSelfPermission(
                this,
                if (Build.VERSION.SDK_INT >= 36) HEALTH_READ_HEART_RATE else Manifest.permission.BODY_SENSORS
            ) == PackageManager.PERMISSION_GRANTED
        val notificationsAllowed = Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        if (hasHealthForegroundPrerequisite && notificationsAllowed) {
            startLocalTelemetry()
        } else {
            telemetryActive.value = false
            telemetryStatus.value = if (!notificationsAllowed) {
                "Notification permission is required so active collection remains visibly indicated."
            } else {
                "Grant an eligible activity or heart-rate permission before collection can start."
            }
        }
    }

    private val healthPermissionLauncher = registerForActivityResult(
        androidx.health.connect.client.PermissionController.createRequestPermissionResultContract()
    ) { granted ->
        if (healthConnect.readPermissions.all { it in granted }) {
            readHealthConnectRecords()
        } else {
            healthSamples.value = emptyList()
            healthStatus.value = "Heart-rate access was not granted. No Health Connect records were read."
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        telemetry = PixelTelemetryRuntime.collector(this)
        healthConnect = HealthConnectReader(this)
        setContent {
            EarthMirrorApp(
                bio = telemetry.bio,
                envio = telemetry.envio,
                digital = telemetry.digital,
                energy = telemetry.energy,
                sensors = telemetry.availableSensors,
                telemetryActive = telemetryActive.value,
                telemetryStatus = telemetryStatus.value,
                geminiOutput = geminiOutput.value,
                healthStatus = healthStatus.value,
                healthSamples = healthSamples.value,
                onStartTelemetry = { requestSensorPermissions() },
                onStopTelemetry = { stopLocalTelemetry() },
                onAnalyzeWithGemini = { analyzeWithGeminiNano() },
                onConnectHealth = { requestOrReadHealthConnect() }
            )
        }
    }

    override fun onStart() {
        super.onStart()
        telemetryActive.value = PixelCollectionService.running
        telemetryStatus.value = if (telemetryActive.value) "Collection is active. Stop it from this screen or its persistent notification." else "Collection is stopped."
    }

    override fun onStop() {
        healthSamples.value = emptyList()
        healthStatus.value = "Health Connect snapshot cleared when the app left the foreground. Reconnect to read again."
        super.onStop()
    }

    private fun startLocalTelemetry() {
        val serviceIntent = Intent(this, PixelCollectionService::class.java)
            .setAction(PixelCollectionService.ACTION_START)
        startForegroundService(this, serviceIntent)
        telemetryActive.value = true
        telemetryStatus.value = "Collection is active in a visible foreground service."
    }

    private fun stopLocalTelemetry() {
        stopService(Intent(this, PixelCollectionService::class.java))
        telemetryActive.value = false
        telemetryStatus.value = "Collection stopped."
    }

    private fun requestSensorPermissions() {
        val required = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= 29 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACTIVITY_RECOGNITION) != PackageManager.PERMISSION_GRANTED
        ) required += Manifest.permission.ACTIVITY_RECOGNITION

        val heartRatePermission = if (Build.VERSION.SDK_INT >= 36) {
            HEALTH_READ_HEART_RATE
        } else {
            Manifest.permission.BODY_SENSORS
        }
        if (ContextCompat.checkSelfPermission(this, heartRatePermission) != PackageManager.PERMISSION_GRANTED) {
            required += heartRatePermission
        }

        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) required += Manifest.permission.POST_NOTIFICATIONS

        if (required.isEmpty()) {
            startLocalTelemetry()
        } else {
            permissionLauncher.launch(required.toTypedArray())
        }
    }

    private fun requestOrReadHealthConnect() {
        when (healthConnect.availability()) {
            HealthConnectReader.Availability.PROVIDER_UPDATE_REQUIRED -> {
                healthStatus.value = "Health Connect needs an update. Update it through Android settings or Google Play, then retry."
                return
            }
            HealthConnectReader.Availability.UNAVAILABLE -> {
                healthStatus.value = "Health Connect is unavailable on this device."
                return
            }
            HealthConnectReader.Availability.AVAILABLE -> Unit
        }
        lifecycleScope.launch {
            try {
                val granted = healthConnect.grantedPermissions()
                if (healthConnect.readPermissions.all { it in granted }) {
                    readHealthConnectRecords()
                } else {
                    healthPermissionLauncher.launch(healthConnect.readPermissions)
                }
            } catch (error: Exception) {
                healthStatus.value = "Could not check Health Connect permissions: ${error.message ?: error.javaClass.simpleName}"
            }
        }
    }

    private fun readHealthConnectRecords() {
        lifecycleScope.launch {
            healthStatus.value = "Reading authorized heart-rate records from the last 24 hours…"
            try {
                val samples = withContext(Dispatchers.IO) {
                    healthConnect.readRecentHeartRate(hours = 24)
                }
                healthSamples.value = samples
                healthStatus.value = if (samples.isEmpty()) {
                    "Connected. No heart-rate records were found in the last 24 hours. This does not mean the sensor is broken."
                } else {
                    "Connected · ${samples.size} samples · newest record ${samples.first().measuredAt}"
                }
            } catch (error: SecurityException) {
                healthSamples.value = emptyList()
                healthStatus.value = "Health Connect access was denied or revoked. No records were retained."
            } catch (error: Exception) {
                healthSamples.value = emptyList()
                healthStatus.value = "Health Connect read failed: ${error.message ?: error.javaClass.simpleName}"
            }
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
                appendLine("SOULPRINT BIOLOGICAL observations from user-authorized Health Connect records:")
                healthSamples.value.take(30).map { it.toObservation() }.forEach { observation ->
                    appendLine(
                        "${observation.metric}=${observation.value} ${observation.unit} | " +
                            "state=${observation.state} | observedAt=${observation.observedAt} | " +
                            "source=${observation.source.id} | provenance=${observation.provenance.method}"
                    )
                }
                if (healthSamples.value.isEmpty()) appendLine("No Health Connect observations currently loaded.")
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

    private companion object {
        const val HEALTH_READ_HEART_RATE = "android.permission.health.READ_HEART_RATE"
    }
}

@Composable
private fun EarthMirrorApp(
    bio: Map<String, String>,
    envio: Map<String, String>,
    digital: Map<String, String>,
    energy: Map<String, String>,
    sensors: List<String>,
    telemetryActive: Boolean,
    telemetryStatus: String,
    geminiOutput: String,
    healthStatus: String,
    healthSamples: List<HealthConnectReader.HeartRateSample>,
    onStartTelemetry: () -> Unit,
    onStopTelemetry: () -> Unit,
    onAnalyzeWithGemini: () -> Unit,
    onConnectHealth: () -> Unit
) {
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Heartcore Soulprint", style = MaterialTheme.typography.headlineLarge)
                Text("Pixel personal data plane · visible foreground-service collection", style = MaterialTheme.typography.bodyMedium)
                if (telemetryActive) {
                    Button(onClick = onStopTelemetry, modifier = Modifier.fillMaxWidth()) {
                        Text("Stop local Pixel telemetry")
                    }
                } else {
                    Button(onClick = onStartTelemetry, modifier = Modifier.fillMaxWidth()) {
                        Text("Start local Pixel telemetry / grant permissions")
                    }
                }
                Text(telemetryStatus, style = MaterialTheme.typography.bodySmall)
                DomainCard("BIO · Biological", bio)
                DomainCard("ENVIO · Environmental", envio)
                DomainCard("DIGITAL · Device telemetry", digital)
                DomainCard("ENERGY · Device power", energy)
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Health Connect · Read-only", style = MaterialTheme.typography.titleMedium)
                        Text("Only heart-rate records are requested in this first slice. No background access or health-data upload.")
                        Button(onClick = onConnectHealth, modifier = Modifier.fillMaxWidth()) {
                            Text("Connect Health Connect / read recent records")
                        }
                        Text(healthStatus, style = MaterialTheme.typography.bodyMedium)
                        val formatter = DateTimeFormatter.ofPattern("MMM d, HH:mm:ss")
                            .withZone(ZoneId.systemDefault())
                        healthSamples.take(10).forEach { sample ->
                            Text(
                                "${sample.beatsPerMinute} BPM · ${formatter.format(sample.measuredAt)} · ${sample.sourceApp}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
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
                        Text("Analyze the current foreground snapshot, including only the Health Connect records you have authorized and loaded.")
                        Button(onClick = onAnalyzeWithGemini, modifier = Modifier.fillMaxWidth()) {
                            Text("Analyze Soulprint snapshot on-device")
                        }
                        Text(geminiOutput, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Text(
                    "Pixel telemetry runs in a visible, owner-started Android foreground service and remains active after the app is backgrounded, subject to OS sensor and permission limits. " +
                        "Health Connect samples remain in memory and are read on demand. Gemini Nano runs through Android AICore when available. " +
                        "No personal readings are uploaded or persisted. Missing sensors and denied permissions remain unavailable; no values are fabricated.",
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
