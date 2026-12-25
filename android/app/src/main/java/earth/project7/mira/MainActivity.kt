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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URI
import java.util.UUID

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MiraApp() }
    }
}

private data class ChatLine(val role: String, val content: String)

@Composable
private fun MiraApp() {
    var endpoint by remember { mutableStateOf("https://your-host.example/v1") }
    var model by remember { mutableStateOf("your-model") }
    var apiKey by remember { mutableStateOf("") }
    var prompt by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var connected by remember { mutableStateOf(false) }
    val messages = remember { mutableStateListOf<ChatLine>() }
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()

    MaterialTheme {
        Surface(Modifier.fillMaxSize()) {
            Column(
                Modifier.fillMaxSize().verticalScroll(scroll).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Mira AI", style = MaterialTheme.typography.headlineLarge)
                Text("Your AI workspace. Choose your model host, keep your credentials under your control, and switch providers without changing the app.")
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Inference connection", style = MaterialTheme.typography.titleLarge)
                        OutlinedTextField(endpoint, { endpoint = it }, Modifier.fillMaxWidth(), label = { Text("OpenAI-compatible API base URL") }, singleLine = true)
                        OutlinedTextField(model, { model = it }, Modifier.fillMaxWidth(), label = { Text("Model ID") }, singleLine = true)
                        OutlinedTextField(apiKey, { apiKey = it }, Modifier.fillMaxWidth(), label = { Text("API key (optional for local hosts)") }, visualTransformation = PasswordVisualTransformation(), singleLine = true)
                        Text("Requests go to this endpoint. Use a trusted HTTPS host outside local development. The key is held in memory only and is not uploaded to Mira.")
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(enabled = !busy && endpoint.isNotBlank() && model.isNotBlank(), onClick = {
                        busy = true; error = null
                        val url = endpoint.trimEnd('/')
                        val selectedModel = model.trim()
                        val key = apiKey
                        scope.launch {
                            val result = runCatching { withContext(Dispatchers.IO) { requestChat(url, selectedModel, key, listOf(ChatLine("user", "Reply with exactly: Mira connection ready."))) } }
                            result.onSuccess { connected = true }.onFailure { error = it.message ?: "Connection failed" }
                            busy = false
                        }
                    }) { Text("Test connection") }
                    Text(if (connected) "Endpoint reachable" else "Not connected", style = MaterialTheme.typography.labelLarge)
                }
                Text("Conversation", style = MaterialTheme.typography.titleLarge)
                if (messages.isEmpty()) Text("Start a conversation. Your messages are sent only to the inference endpoint configured above.")
                messages.forEach { line ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp)) {
                            Text(if (line.role == "user") "You" else "Mira", style = MaterialTheme.typography.labelLarge)
                            Text(line.content)
                        }
                    }
                }
                OutlinedTextField(prompt, { prompt = it }, Modifier.fillMaxWidth(), label = { Text("Message Mira") }, minLines = 2)
                Button(enabled = !busy && prompt.isNotBlank() && endpoint.isNotBlank() && model.isNotBlank(), onClick = {
                    val text = prompt.trim()
                    prompt = ""
                    messages.add(ChatLine("user", text))
                    busy = true; error = null
                    val snapshot = messages.toList()
                    val url = endpoint.trimEnd('/')
                    val selectedModel = model.trim()
                    val key = apiKey
                    scope.launch {
                        val result = runCatching { withContext(Dispatchers.IO) { requestChat(url, selectedModel, key, snapshot) } }
                        result.onSuccess { messages.add(ChatLine("assistant", it)) }
                            .onFailure { error = it.message ?: "Request failed" }
                        busy = false
                    }
                }) { Text("Send") }
                if (busy) CircularProgressIndicator()
                error?.let { Text("Connection error: $it", color = MaterialTheme.colorScheme.error) }
                Text("Privacy: no account system, telemetry, or conversation sync is enabled in this build. Avoid sending sensitive information to hosts you do not control.")
                Text("Mira platform preview · HSLL / HSE integration and Project 07 production age verification are not yet connected.", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

private fun requestChat(baseUrl: String, model: String, apiKey: String, history: List<ChatLine>): String {
    val uri = runCatching { URI(baseUrl) }.getOrElse { throw IllegalArgumentException("Invalid inference endpoint URL") }
    val host = uri.host?.lowercase()
    val isLoopbackDevelopment = uri.scheme == "http" && (host == "10.0.2.2" || host == "127.0.0.1")
    require(uri.userInfo == null && uri.rawQuery == null && uri.rawFragment == null &&
        (uri.scheme == "https" || isLoopbackDevelopment) && !host.isNullOrBlank()) {
        "Use a valid HTTPS URL for remote hosts. HTTP is allowed only for exact emulator loopback hosts."
    }
    val connection = URL("$baseUrl/chat/completions").openConnection() as HttpURLConnection
    try {
        connection.requestMethod = "POST"
        connection.connectTimeout = 12_000
        connection.readTimeout = 90_000
        connection.doOutput = true
        connection.setRequestProperty("Content-Type", "application/json")
        if (apiKey.isNotBlank()) connection.setRequestProperty("Authorization", "Bearer $apiKey")
        val body = JSONObject()
            .put("model", model)
            .put("messages", JSONArray().apply {
                history.forEach { put(JSONObject().put("role", it.role).put("content", it.content)) }
            })
            .put("stream", false)
        connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
        val status = connection.responseCode
        val stream = if (status in 200..299) connection.inputStream else connection.errorStream
        val response = stream.bufferedReader().use { it.readText() }
        if (status !in 200..299) error("HTTP $status: ${response.take(500)}")
        val root = JSONObject(response)
        return root.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content")
    } finally {
        connection.disconnect()
    }
}
