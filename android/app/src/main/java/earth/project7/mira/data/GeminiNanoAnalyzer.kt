package earth.project7.mira.data

import com.google.mlkit.genai.common.FeatureStatus
import com.google.mlkit.genai.prompt.Generation
import kotlinx.coroutines.flow.collect

/**
 * Uses Gemini Nano through Android AICore. This is an on-device model endpoint,
 * not a connection to the separate Gemini cloud app/account.
 */
object GeminiNanoAnalyzer {
    suspend fun analyze(snapshot: String): String {
        val model = Generation.getClient()
        return when (model.checkStatus()) {
            FeatureStatus.AVAILABLE -> generate(model, snapshot)
            FeatureStatus.DOWNLOADABLE -> {
                model.download().collect { }
                if (model.checkStatus() == FeatureStatus.AVAILABLE) generate(model, snapshot)
                else "Gemini Nano download finished but the model is not available yet. Retry shortly."
            }
            FeatureStatus.DOWNLOADING -> "Gemini Nano is downloading through Android AICore. Retry when it finishes."
            else -> "Gemini Nano is unavailable on this device or AICore has not completed setup."
        }
    }

    private suspend fun generate(
        model: com.google.mlkit.genai.prompt.GenerativeModel,
        snapshot: String
    ): String {
        val response = model.generateContent(
            "You are the HSLL measurement-quality analyst. Analyze only the supplied authorized " +
                "Pixel telemetry. Do not diagnose disease or infer unmeasured values. " +
                "Separate direct readings from missing data, flag stale or low-confidence readings, " +
                "identify cross-domain consistency checks, and recommend concrete ways to improve " +
                "measurement quality. Never invent sensor availability.\n\n$snapshot"
        )
        return response.candidates.firstOrNull()?.text ?: "Gemini Nano returned no text."
    }
}
