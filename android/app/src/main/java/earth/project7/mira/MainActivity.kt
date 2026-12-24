package earth.project7.mira

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import earth.project7.mira.data.SourceRegistry
import earth.project7.mira.domain.AgentPrincipalRegistry
import earth.project7.mira.domain.PrincipalKind
import earth.project7.mira.platform.PixelCapabilitySnapshot
import earth.project7.mira.platform.PixelTelemetryProbe

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { EarthMirrorApp() }
    }
}

@Composable
private fun EarthMirrorApp() {
    val context = LocalContext.current
    var pixelScan by remember { mutableStateOf<PixelCapabilitySnapshot?>(null) }
    val principals = AgentPrincipalRegistry.current()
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

                Text("Pixel telemetry", style = MaterialTheme.typography.titleLarge)
                Text(
                    "On-demand, permission-free capability scan. It reads the current battery summary and lists available hardware sensors; it does not start sensor streams.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Button(onClick = { pixelScan = PixelTelemetryProbe.scan(context) }) {
                    Text("Scan this Pixel")
                }
                pixelScan?.let { scan ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(scan.device, style = MaterialTheme.typography.titleMedium)
                            Text("Battery: ${scan.battery.percent?.let { "$it%" } ?: "unavailable"}")
                            Text("Charging: ${scan.battery.charging?.toString() ?: "unknown"}")
                            Text(
                                "Battery temperature: ${scan.battery.batteryTemperatureC?.let { "$it °C" } ?: "unavailable"} (device battery, not body temperature)"
                            )
                            Text("Hardware sensors found: ${scan.sensors.size}")
                            scan.sensors.forEach { sensor ->
                                Text("• ${sensor.domain}: ${sensor.name} (${sensor.vendor})")
                            }
                            Text(scan.healthDataAccess)
                            Text(scan.digitalAccess)
                            Text("Captured: ${scan.battery.capturedAt}")
                        }
                    }
                }

                Text("Data sources", style = MaterialTheme.typography.titleLarge)
                SourceRegistry.current().forEach { source ->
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
                    "Native bridge components exist, but the broker is not deployed and Android-to-broker transport is not connected.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    "Privacy boundary: this build does not collect or transmit personal health data.",
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}
