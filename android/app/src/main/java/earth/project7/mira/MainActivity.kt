package earth.project7.mira

import android.content.Context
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
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private object HousePreferences {
    private const val FILE = "hsll_energy_house"
    private fun prefs(context: Context) = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun room(context: Context) = prefs(context).getString("room", "Great room") ?: "Great room"
    fun world(context: Context) = prefs(context).getString("world", "Energy House") ?: "Energy House"
    fun avatar(context: Context) = prefs(context).getString("avatar", "Natural") ?: "Natural"
    fun atmosphere(context: Context) = prefs(context).getString("atmosphere", "Mountain dusk") ?: "Mountain dusk"
    fun brightness(context: Context) = prefs(context).getFloat("brightness", 0.72f)
    fun warmth(context: Context) = prefs(context).getFloat("warmth", 0.65f)
    fun autonomy(context: Context) = prefs(context).getBoolean("autonomy_proposals", false)

    fun save(context: Context, key: String, value: String) { prefs(context).edit().putString(key, value).apply() }
    fun save(context: Context, key: String, value: Float) { prefs(context).edit().putFloat(key, value).apply() }
    fun save(context: Context, key: String, value: Boolean) { prefs(context).edit().putBoolean(key, value).apply() }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { LivingEnergyHouseApp() }
    }
}

@Composable
private fun LivingEnergyHouseApp() {
    val context = LocalContext.current
    var selectedRoom by remember { mutableStateOf(HousePreferences.room(context)) }
    var worldMode by remember { mutableStateOf(HousePreferences.world(context)) }
    var avatarStyle by remember { mutableStateOf(HousePreferences.avatar(context)) }
    var atmosphere by remember { mutableStateOf(HousePreferences.atmosphere(context)) }
    var brightness by remember { mutableFloatStateOf(HousePreferences.brightness(context)) }
    var warmth by remember { mutableFloatStateOf(HousePreferences.warmth(context)) }
    var autonomyEnabled by remember { mutableStateOf(HousePreferences.autonomy(context)) }

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("Living Energy House", style = MaterialTheme.typography.headlineLarge)
                Text("HSLL · NWA · HSE · Mira", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Your house preferences are stored locally on this device. Live world and media services remain separate integrations.",
                    style = MaterialTheme.typography.bodyMedium
                )

                SectionCard(title = "Mira · avatar identity") {
                    StatusLine("Live avatar runtime", "Not connected")
                    StatusLine("Two-way video", "Provider not configured")
                    Text("Avatar presentation: $avatarStyle", style = MaterialTheme.typography.titleMedium)
                    ChoiceRow(listOf("Natural", "Cinematic", "Studio")) { choice ->
                        avatarStyle = choice
                        HousePreferences.save(context, "avatar", choice)
                    }
                    Text(
                        "Presentation preference is saved locally. Photorealistic animation and live calling require a media/render engine.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                SectionCard(title = "Energy House · room editor") {
                    Text("Selected room: $selectedRoom", style = MaterialTheme.typography.titleMedium)
                    ChoiceRow(listOf("Great room", "Bedroom", "Studio", "Atrium")) { choice ->
                        selectedRoom = choice
                        HousePreferences.save(context, "room", choice)
                    }
                    Text("Atmosphere: $atmosphere", style = MaterialTheme.typography.titleMedium)
                    ChoiceRow(listOf("Mountain dusk", "Morning alpine", "Warm evening", "Night sky")) { choice ->
                        atmosphere = choice
                        HousePreferences.save(context, "atmosphere", choice)
                    }
                    Text("Lighting · ${(brightness * 100).toInt()}%")
                    Slider(value = brightness, onValueChange = {
                        brightness = it
                        HousePreferences.save(context, "brightness", it)
                    })
                    Text("Warmth · ${(warmth * 100).toInt()}%")
                    Slider(value = warmth, onValueChange = {
                        warmth = it
                        HousePreferences.save(context, "warmth", it)
                    })
                    Text(
                        "Room, atmosphere and lighting preferences persist locally. A photorealistic scene renderer is not yet connected.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                SectionCard(title = "Mirror Earth · independent worlds") {
                    Text("Active world: $worldMode", style = MaterialTheme.typography.titleMedium)
                    ChoiceRow(listOf("Energy House", "Mirror Earth", "NWA world")) { choice ->
                        worldMode = choice
                        HousePreferences.save(context, "world", choice)
                    }
                    StatusLine("3D world renderer", "Not connected")
                    StatusLine("Live Earth data", "Not connected")
                    Text(
                        "NWA remains independently identified and is not merged into HSLL. This selector changes the local active-world preference only.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                SectionCard(title = "Mira · bounded autonomy") {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Allow Mira to propose house changes", style = MaterialTheme.typography.titleMedium)
                            Text("Preference only; no remote actions execute.", style = MaterialTheme.typography.bodySmall)
                        }
                        Switch(checked = autonomyEnabled, onCheckedChange = {
                            autonomyEnabled = it
                            HousePreferences.save(context, "autonomy_proposals", it)
                        })
                    }
                    StatusLine("Owner approval / undo", "Runtime required")
                    StatusLine("Action audit / revocation", "Not connected")
                }

                SectionCard(title = "Live presence and video creation") {
                    StatusLine("Camera / microphone", "Off · no capture")
                    StatusLine("Two-way AI video call", "Not connected")
                    StatusLine("Scene-to-video rendering", "Not connected")
                    Button(onClick = {}, enabled = false) { Text("Start live call · unavailable") }
                    Button(onClick = {}, enabled = false) { Text("Create video · unavailable") }
                }

                SectionCard(title = "Low-energy operating profile") {
                    Text("• No camera or microphone capture while idle")
                    Text("• Preferences saved locally; no continuous sync")
                    Text("• Event-driven updates, not polling loops")
                    Text("• World rendering deferred until a renderer exists")
                    Text("• No fabricated battery or energy readings")
                }

                OutlinedButton(onClick = {
                    selectedRoom = "Great room"
                    worldMode = "Energy House"
                    avatarStyle = "Natural"
                    atmosphere = "Mountain dusk"
                    brightness = 0.72f
                    warmth = 0.65f
                    autonomyEnabled = false
                    HousePreferences.save(context, "room", selectedRoom)
                    HousePreferences.save(context, "world", worldMode)
                    HousePreferences.save(context, "avatar", avatarStyle)
                    HousePreferences.save(context, "atmosphere", atmosphere)
                    HousePreferences.save(context, "brightness", brightness)
                    HousePreferences.save(context, "warmth", warmth)
                    HousePreferences.save(context, "autonomy_proposals", autonomyEnabled)
                }) { Text("Restore house defaults") }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Implemented: persistent on-device house and avatar preferences. Not implemented: live avatar rendering, live video transport, photorealistic 3D world, cloud sync, or autonomous scene execution.",
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

@Composable
private fun ChoiceRow(options: List<String>, onSelect: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        options.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pair.forEach { option ->
                    OutlinedButton(onClick = { onSelect(option) }) { Text(option) }
                }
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
