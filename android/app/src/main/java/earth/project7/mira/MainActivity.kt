package earth.project7.mira

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { LivingEnergyHouseApp() }
    }
}

@Composable
private fun LivingEnergyHouseApp() {
    var selectedRoom by remember { mutableStateOf("Great room") }
    var worldMode by remember { mutableStateOf("Mirror Earth preview") }
    var avatarStyle by remember { mutableStateOf("Natural") }
    var autonomyEnabled by remember { mutableStateOf(false) }

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("Living Energy House", style = MaterialTheme.typography.headlineLarge)
                Text("HSLL · NWA · HSE · Mira", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Persistent-world control surface. Current selections are local preview state; no live world service is connected.",
                    style = MaterialTheme.typography.bodyMedium
                )

                SectionCard(title = "Mira · AI presence") {
                    StatusLine("Avatar runtime", "Not connected")
                    StatusLine("Two-way live video", "Provider not configured")
                    StatusLine("Voice session", "Not connected")
                    Text(
                        "Mira's identity remains distinct. Live audio/video requires a verified media runtime and explicit camera/microphone permission.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text("Presentation preview: $avatarStyle", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { avatarStyle = "Natural" }) { Text("Natural") }
                        OutlinedButton(onClick = { avatarStyle = "Cinematic" }) { Text("Cinematic") }
                        OutlinedButton(onClick = { avatarStyle = "Studio" }) { Text("Studio") }
                    }
                }

                SectionCard(title = "Energy House · customization") {
                    Text("Active room: $selectedRoom", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Great room", "Bedroom", "Studio", "Atrium").forEach { room ->
                            OutlinedButton(onClick = { selectedRoom = room }) { Text(room) }
                        }
                    }
                    Text(
                        "Room selection is local preview state. Scene persistence and photorealistic rendering are not connected.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                SectionCard(title = "Mirror Earth · world") {
                    Text("World mode: $worldMode", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { worldMode = "Mirror Earth preview" }) { Text("Earth") }
                        OutlinedButton(onClick = { worldMode = "Energy House" }) { Text("House") }
                        OutlinedButton(onClick = { worldMode = "NWA independent world" }) { Text("NWA") }
                    }
                    StatusLine("Photorealistic world renderer", "Not connected")
                    StatusLine("Live Earth synchronization", "Not connected")
                    Text(
                        "NWA remains independent. Simulated world state is never presented as measured real-world activity.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                SectionCard(title = "Bounded autonomy") {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Allow Mira to propose house changes", style = MaterialTheme.typography.titleMedium)
                            Text("Preview toggle only. No autonomous changes execute here.", style = MaterialTheme.typography.bodySmall)
                        }
                        Switch(checked = autonomyEnabled, onCheckedChange = { autonomyEnabled = it })
                    }
                    StatusLine("Owner approval / undo controls", "Required for runtime")
                    StatusLine("Audit and revocation service", "Not connected")
                }

                SectionCard(title = "Video creation") {
                    StatusLine("Scene-to-video renderer", "Not connected")
                    StatusLine("Persistent character continuity", "Design contract")
                    Button(onClick = {}, enabled = false) { Text("Render video · unavailable") }
                }

                SectionCard(title = "Energy discipline") {
                    Text("Idle-first operating profile", style = MaterialTheme.typography.titleMedium)
                    Text("• Camera and microphone off by default")
                    Text("• Event-driven updates instead of constant polling")
                    Text("• Local context; synchronize approved deltas only")
                    Text("• Lower render detail and frame rate while idle")
                    Text("• No invented battery or energy measurements")
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Runtime truth: this commit creates the Android control surface and capability contract. It does not yet provide live video, photorealistic rendering, cloud persistence, or autonomous world execution.",
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge)
            content()
        }
    }
}

@Composable
private fun StatusLine(label: String, status: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        Text(status, style = MaterialTheme.typography.labelMedium)
    }
}
