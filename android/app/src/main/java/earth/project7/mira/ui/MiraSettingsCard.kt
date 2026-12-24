package earth.project7.mira.ui

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

/**
 * Owner-editable settings. Cloud sharing and proactive behaviour remain off by default.
 * Values are stored locally in app-private SharedPreferences.
 */
@Composable
fun MiraSettingsCard() {
    val context = LocalContext.current
    val prefs = remember {
        context.getSharedPreferences("hsll_owner_preferences", Context.MODE_PRIVATE)
    }
    var assistantName by remember { mutableStateOf(prefs.getString("assistant_name", "Mira") ?: "Mira") }
    var cloudRelay by remember { mutableStateOf(prefs.getBoolean("cloud_relay_enabled", false)) }
    var proactive by remember { mutableStateOf(prefs.getBoolean("proactive_suggestions", false)) }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Owner settings", style = MaterialTheme.typography.titleLarge)
            Text(
                "Customize the assistant locally. Changes are saved on this device.",
                style = MaterialTheme.typography.bodyMedium
            )
            OutlinedTextField(
                value = assistantName,
                onValueChange = {
                    assistantName = it.take(32)
                    prefs.edit().putString("assistant_name", assistantName).apply()
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Assistant name") },
                singleLine = true
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Allow cloud relay", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Off by default. Enabling this is only a preference; it does not create a network connection.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Switch(
                    checked = cloudRelay,
                    onCheckedChange = {
                        cloudRelay = it
                        prefs.edit().putBoolean("cloud_relay_enabled", it).apply()
                    }
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Proactive suggestions", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Off by default. No background monitoring is enabled by this setting alone.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Switch(
                    checked = proactive,
                    onCheckedChange = {
                        proactive = it
                        prefs.edit().putBoolean("proactive_suggestions", it).apply()
                    }
                )
            }
        }
    }
}
