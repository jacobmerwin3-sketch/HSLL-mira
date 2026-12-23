package earth.project7.mira.data

import com.google.mlkit.genai.common.FeatureStatus
import com.google.mlkit.genai.prompt.Generation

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
            "You are the HSLL Soulprint measurement-quality analyst. Analyze only the supplied " +
                "user-authorized foreground snapshot. Do not diagnose disease, prescribe treatment, " +
                "infer unmeasured values, or claim that a sensor is connected when it is not. " +
                "Separate direct measurements, provider-reported records, derived calculations, " +
                "synthetic fixtures, and unavailable or stale data. Preserve timestamps and source " +
                "attribution. Flag gaps, suspicious units, stale observations, and cross-domain " +
                "consistency checks. Never treat phone battery level or electrical power as a " +
                "measurement of the person's biological, emotional, spiritual, or metaphysical energy. " +
                "Do not invent a 'living legend energy score'. If a derived score is ever proposed, " +
                "explain its formula, inputs, uncertainty, and limitations and label it as a non-medical " +
                "estimate. Keep the result concise and actionable.\\n\\n$snapshot"
        )
        return response.candidates.firstOrNull()?.text
            ?: "Gemini Nano returned no text."
    }
}
