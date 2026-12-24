package earth.project7.mira

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.health.connect.client.permission.PermissionController
import earth.project7.mira.data.HealthConnectReader
import earth.project7.mira.domain.AgentPrincipalRegistry
import earth.project7.mira.domain.PrincipalKind
import java.time.Instant
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { EarthMirrorApp() }
    }
}

@Composable
private fun EarthMirrorApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val principals = AgentPrincipalRegistry.current()
    var healthStatus by remember { mutableStateOf("Not connected · owner permission required") }
    var latestHealthPulse by remember { mutableStateOf<Int?>(null) }
    var cameraGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var cameraActive by remember { mutableStateOf(false) }
    var rppgStatus by remember { mutableStateOf("Stopped · no camera access") }
    var cameraPulse by remember { mutableStateOf<Int?>(null) }

    val healthPermissionLauncher = rememberLauncherForActivityResult(
        contract = PermissionController.createRequestPermissionResultContract()
    ) { granted ->
        if (granted.isEmpty()) {
            healthStatus = "No Health Connect permissions granted"
        } else {
            healthStatus = "Permissions granted · reading recent records"
            scope.launch {
                try {
                    val end = Instant.now()
                    val start = end.minus(24, ChronoUnit.HOURS)
                    val points = HealthConnectReader.readHeartRate(context, start, end)
                    latestHealthPulse = points.maxByOrNull { it.time }?.beatsPerMinute?.toInt()
                    healthStatus = if (latestHealthPulse == null) {
                        "Connected · no heart-rate records in the last 24 hours"
                    } else {
                        "Connected · latest record from Health Connect"
                    }
                } catch (error: Exception) {
                    healthStatus = "Read unavailable · ${error.message ?: "permission or provider issue"}"
                }
            }
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        cameraGranted = granted
        cameraActive = granted
        rppgStatus = if (granted) "Camera authorized · starting when session begins" else "Camera permission denied"
    }

    LaunchedEffect(Unit) {
        healthStatus = when (HealthConnectReader.availability(context)) {
            HealthConnectReader.Availability.AVAILABLE -> "Available · waiting for your permission"
            HealthConnectReader.Availability.UPDATE_REQUIRED -> "Health Connect update required"
            HealthConnectReader.Availability.UNAVAILABLE -> "Health Connect unavailable on this device"
        }
    }

    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("Heartcore Soulprint", style = MaterialTheme.typography.headlineLarge)
                Text("Living Legend · Pixel 10 Pro", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Your phone is the local hub. Measurements stay on-device unless you separately authorize a specific export.",
                    style = MaterialTheme.typography.bodyMedium
                )

                Text("Live body signals", style = MaterialTheme.typography.titleLarge)
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Camera rPPG · fingertip pulse", style = MaterialTheme.typography.titleMedium)
                        Text(
                            cameraPulse?.let { "$it BPM · experimental camera estimate" }
                                ?: "No live camera estimate",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(rppgStatus, style = MaterialTheme.typography.bodySmall)
                        Text(
                            "Place your fingertip gently over the rear camera and flash. Keep still. This prototype is not medically validated.",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = {
                                if (cameraActive) {
                                    cameraActive = false
                                } else if (cameraGranted) {
                                    cameraActive = true
                                } else {
                                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                }
                            }) {
                                Text(if (cameraActive) "Stop reading" else "Start pulse reading")
                            }
                            if (cameraActive) {
                                OutlinedButton(onClick = { cameraActive = false }) { Text("Stop") }
                            }
                        }
                    }
                }
                RppgCameraCapture(
                    active = cameraActive,
                    onStatus = { rppgStatus = it },
                    onPulse = { cameraPulse = it }
                )

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Health Connect", style = MaterialTheme.typography.titleMedium)
                        Text(latestHealthPulse?.let { "$it BPM · latest stored record" } ?: "No stored pulse record loaded")
                        Text(healthStatus, style = MaterialTheme.typography.bodySmall)
                        Button(onClick = {
                            if (HealthConnectReader.availability(context) == HealthConnectReader.Availability.AVAILABLE) {
                                healthPermissionLauncher.launch(HealthConnectReader.requiredReadPermissions)
                            } else {
                                healthStatus = "Open Android Settings and update Health Connect first"
                            }
                        }) { Text("Connect health data") }
                    }
                }

                Text("Soulprint data streams", style = MaterialTheme.typography.titleLarge)
                SignalCard("Biological", "Pulse estimates and Health Connect records", "Local · permission-gated")
                SignalCard("Activity", "Steps and total-calorie records", "Health Connect · permission-gated")
                SignalCard("Recovery", "Sleep session windows", "Health Connect · permission-gated")
                SignalCard("Environmental", "Location and ambient context", "Not connected")
                SignalCard("Digital energy", "Derived activity and recovery indicators; no unmeasured energy field is claimed", "Model inputs · not a physical sensor")

                Text("Personal AI twin", style = MaterialTheme.typography.titleLarge)
                Text(
                    "The interface is prepared to present consented Soulprint signals to your personal AI. Live cloud relay, avatar rendering, and agent synchronization are not connected by this build.",
                    style = MaterialTheme.typography.bodyMedium
                )
                principals.filter { it.kind == PrincipalKind.AI_AGENT }.forEach { principal ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(principal.displayName, style = MaterialTheme.typography.titleMedium)
                            Text("Provider: ${principal.provider} · ${principal.connection.name}")
                            Text(principal.detail, style = MaterialTheme.typography.bodySmall)
                            Text("Private context sharing: off by default", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }

                Text("HSLL / HSE connection", style = MaterialTheme.typography.titleLarge)
                Text(
                    "Global compute and the HSLL broker are not connected to this Android build. No health data is transmitted. Local capture and consent come first; any cloud sync needs a separate explicit control.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun SignalCard(title: String, detail: String, state: String) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(detail, style = MaterialTheme.typography.bodyMedium)
            Text(state, style = MaterialTheme.typography.labelSmall)
        }
    }
}
