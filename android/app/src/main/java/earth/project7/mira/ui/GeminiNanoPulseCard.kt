package earth.project7.mira.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import earth.project7.mira.data.GeminiNanoAdapter
import earth.project7.mira.data.HeartcorePulseChannel
import earth.project7.mira.data.HseConsentGrant
import earth.project7.mira.data.HsllDomain
import earth.project7.mira.data.HsllObservation
import earth.project7.mira.data.HsllValueKind
import kotlinx.coroutines.launch
import java.util.UUID

@Composable
fun GeminiNanoPulseCard() {
    val pulse by HeartcorePulseChannel.latest.collectAsState()
    val scope = rememberCoroutineScope()
    val adapter = remember { GeminiNanoAdapter() }
    var consent by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Gemini Nano has not received any personal data.") }
    DisposableEffect(adapter) { onDispose { adapter.close() } }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Gemini Nano · local intelligence", style = MaterialTheme.typography.titleMedium)
            Text("This sends the current pulse estimate to Gemini Nano through Android AICore on this Pixel. It does not send it to a cloud API.")
            if (pulse == null) {
                Text("No live pulse observation available. Start a measurement above first.")
            } else {
                Text("Available observation: " + pulse!!.bpm + " BPM · estimated · source " + pulse!!.sourceId)
            }
            androidx.compose.foundation.layout.Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Checkbox(checked = consent, onCheckedChange = { consent = it })
                Text("I approve using this current reading for local Gemini Nano analysis.")
            }
            Button(
                enabled = consent && pulse != null,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    val reading = pulse ?: return@Button
                    val now = System.currentTimeMillis().coerceAtLeast(reading.observedAtEpochMs)
                    val consentId = "local-user-approval-" + UUID.randomUUID().toString()
                    val observation = HsllObservation(
                        id = UUID.randomUUID().toString(),
                        domain = HsllDomain.BIOLOGICAL,
                        metric = "heart_rate",
                        value = reading.bpm.toString(),
                        unit = "beats/min",
                        sourceId = reading.sourceId,
                        sourceType = "pixel-rear-camera-ppg",
                        observedAtEpochMs = reading.observedAtEpochMs,
                        receivedAtEpochMs = now,
                        kind = HsllValueKind.ESTIMATED,
                        confidence = reading.confidence,
                        uncertainty = (1f - reading.confidence).coerceIn(0f, 1f),
                        provenanceLabel = "camera-ppg-estimate",
                        consentRef = consentId
                    )
                    val grant = HseConsentGrant(
                        consentRef = consentId,
                        domains = setOf(HsllDomain.BIOLOGICAL),
                        metrics = setOf("heart_rate"),
                        purpose = "user-requested local wellness interpretation",
                        destination = "gemini-nano-on-device",
                        expiresAtEpochMs = now + 60_000L
                    )
                    consent = false
                    status = "Preparing a consent-scoped local request…"
                    scope.launch {
                        status = try {
                            adapter.interpret(
                                observations = listOf(observation),
                                grant = grant,
                                purpose = "user-requested local wellness interpretation",
                                destination = "gemini-nano-on-device",
                                nowEpochMs = System.currentTimeMillis()
                            )
                        } catch (error: Exception) {
                            "Gemini Nano unavailable or request failed: " + (error.message ?: "unknown error")
                        }
                    }
                }
            ) { Text("Analyze this reading on-device") }
            Text(status, style = MaterialTheme.typography.bodySmall)
        }
    }
}
