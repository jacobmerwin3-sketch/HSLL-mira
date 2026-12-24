package earth.project7.mira

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.health.connect.client.PermissionController
import earth.project7.mira.data.HealthConnectGateway
import earth.project7.mira.data.HealthConnectSnapshot
import earth.project7.mira.data.SourceRegistry
import earth.project7.mira.domain.AgentPrincipalRegistry
import earth.project7.mira.domain.PrincipalKind
import earth.project7.mira.ui.PixelLivePulseCard
import earth.project7.mira.ui.GeminiNanoPulseCard
import earth.project7.mira.ui.MiraSettingsCard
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
    val principals = AgentPrincipalRegistry.current()
    val gateway = remember { HealthConnectGateway(context) }
    val scope = rememberCoroutineScope()
    var healthStatus by remember { mutableStateOf("Not connected. No health records have been read.") }
    var snapshot by remember { mutableStateOf<HealthConnectSnapshot?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = PermissionController.createRequestPermissionResultContract()
    ) { grantedPermissions ->
        scope.launch {
            if (grantedPermissions.intersect(HealthConnectGateway.PERMISSIONS).isNotEmpty()) {
                healthStatus = "Reading only the categories you authorized…"
                snapshot = gateway.readRecentSnapshot()
                healthStatus = snapshot?.message ?: "No summary returned."
            } else {
                snapshot = null
                healthStatus = "No Health Connect access was granted. No records were read."
            }
        }
    }

    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("Earth Mirror", style = MaterialTheme.typography.headlineLarge)
                Text("Project 7 · Personal sovereignty", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Your personal twin is designed to remain under your authority. No provider receives its full context by default.",
                    style = MaterialTheme.typography.bodyMedium
                )

                MiraSettingsCard()

                Text("AI identities", style = MaterialTheme.typography.titleLarge)
                principals.filter { it.kind == PrincipalKind.AI_AGENT }.forEach { principal ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(principal.displayName, style = MaterialTheme.typography.titleMedium)
                                Text("· ${principal.connection.name}")
                            }
                            Text(
                                "Provider: ${principal.provider} · Identity: ${principal.assurance.name}",
                                style = MaterialTheme.typography.labelMedium
                            )
                            Text(principal.detail, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                "Private context sharing: disabled by default",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }

                Text("Heartcore · Pixel data bridge", style = MaterialTheme.typography.titleLarge)
                Text(
                    "Read-only Health Connect access. Each category is independently permissioned; denying sleep does not block heart-rate or step data. Nothing is uploaded from this screen.",
                    style = MaterialTheme.typography.bodyMedium
                )
                PixelLivePulseCard()
                GeminiNanoPulseCard()
                Button(
                    onClick = {
                        if (!HealthConnectGateway.isAvailable(context)) {
                            healthStatus = "Health Connect is unavailable on this device."
                            snapshot = null
                        } else {
                            scope.launch {
                                val granted = gateway.grantedPermissions()
                                if (granted.intersect(HealthConnectGateway.PERMISSIONS).isNotEmpty()) {
                                    healthStatus = "Reading only the categories you authorized…"
                                    snapshot = gateway.readRecentSnapshot()
                                    healthStatus = snapshot?.message ?: "No summary returned."
                                } else {
                                    permissionLauncher.launch(HealthConnectGateway.PERMISSIONS)
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Choose Health Connect permissions")
                }
                Text(healthStatus, style = MaterialTheme.typography.bodySmall)
                snapshot?.let { data ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text("Local seven-day snapshot", style = MaterialTheme.typography.titleMedium)
                            Text("Heart-rate samples: ${data.heartRateSampleCount}")
                            Text("Step total: ${data.stepsTotal}")
                            Text("Sleep sessions: ${data.sleepSessionCount} · ${data.sleepMinutes} minutes")
                            Text("Exercise sessions: ${data.exerciseSessionCount}")
                            Text("Categories not authorized: ${data.permissionRequiredCount}")
                            Text("Source: ${data.source}")
                            Text("Observed: ${data.observedAt}")
                        }
                    }
                }

                Text("Other data sources", style = MaterialTheme.typography.titleLarge)
                SourceRegistry.current().filter { it.id != "health-connect" }.forEach { source ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(source.label, style = MaterialTheme.typography.titleMedium)
                                Text("· ${source.state.name}")
                            }
                            Text(source.detail, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }

                Text("HSLL / HSE", style = MaterialTheme.typography.titleLarge)
                Text(
                    "Pulse samples are currently processed locally on the Pixel. Secure HSLL delivery to Mira's remote agent identity is the next integration gate; nothing is uploaded by this prototype.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    "Google Pixel AI / Gemini is not modified or replaced.",
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}
