package earth.project7.mira.edge

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
fun EdgeRuntimePanel() {
    val context = LocalContext.current
    val queue = remember { EdgeTaskStore(context) }
    val snapshot = remember { PixelCapabilitySnapshot.discover(context) }
    val queueCounts = remember { queue.counts() }
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text("Pixel edge runtime", style = MaterialTheme.typography.titleLarge)
            Text("Device: ${snapshot.manufacturer} ${snapshot.model}")
            Text("Android ${snapshot.androidRelease} · API ${snapshot.apiLevel} · patch ${snapshot.securityPatch}")
            Text("StrongBox feature: ${snapshot.strongBoxFeature}")
            Text("Hardware-backed HSLL key: ${snapshot.hardwareBackedKeystore?.toString() ?: "not provisioned yet"}")
            Text("App memory ceiling: ${snapshot.totalRamBytes / (1024 * 1024)} MiB")
            Text("Available device storage: ${snapshot.availableStorageBytes / (1024 * 1024)} MiB")
            Text("Durable queue: ${queueCounts[EdgeTaskState.QUEUED] ?: 0} queued · ${queueCounts[EdgeTaskState.RUNNING] ?: 0} running · ${queueCounts[EdgeTaskState.COMPLETE] ?: 0} complete")
            Text(
                "Local AES-256-GCM queue initialized with SQLite WAL and restart recovery. No sensors are read and no network connection is started.",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
