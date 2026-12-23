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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import earth.project7.mira.data.SourceRegistry

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { EarthMirrorApp() }
    }
}

@Composable
private fun EarthMirrorApp() {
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
                Text("Project 7 · Personal environment", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Live device data is not enabled. This dashboard reports verified connection states only.",
                    style = MaterialTheme.typography.bodyMedium
                )

                Text("Data sources", style = MaterialTheme.typography.titleLarge)
                SourceRegistry.current().forEach { source ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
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
                    "Native HSLL broker and HSE-7 reference components exist in the bridge repository. " +
                        "The broker is not deployed; Android-to-broker transport is not connected.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    "Privacy boundary: no personal health data is collected or transmitted by this build.",
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}
