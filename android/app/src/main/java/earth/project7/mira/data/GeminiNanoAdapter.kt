package earth.project7.mira.data

import com.google.mlkit.genai.prompt.Generation
import com.google.mlkit.genai.prompt.TextPart
import com.google.mlkit.genai.prompt.generateContentRequest

/**
 * Foreground, on-device Gemini Nano adapter. No network client is used here.
 * Observations are filtered by HSE consent before any prompt is constructed.
 */
class GeminiNanoAdapter {
    private var model: com.google.mlkit.genai.prompt.GenerativeModel? = null

    suspend fun interpret(
        observations: List<HsllObservation>,
        grant: HseConsentGrant,
        purpose: String,
        destination: String,
        nowEpochMs: Long
    ): String {
        val approved = observations.filter {
            grant.permits(it, purpose, destination, nowEpochMs)
        }
        require(approved.isNotEmpty()) { "No observations are authorized for this request." }

        val context = approved.joinToString(separator = "\n") { item ->
            listOf(
                "domain=" + item.domain.name.lowercase(),
                "metric=" + item.metric,
                "value=" + (item.value ?: "unavailable"),
                "unit=" + (item.unit ?: "none"),
                "source=" + item.sourceId,
                "source_type=" + item.sourceType,
                "observed_at_ms=" + item.observedAtEpochMs,
                "kind=" + item.kind.name.lowercase(),
                "provenance_label=" + item.provenanceLabel,
                "confidence=" + (item.confidence?.toString() ?: "unknown"),
                "uncertainty=" + (item.uncertainty?.toString() ?: "unknown")
            ).joinToString(", ")
        }
        val prompt =
            "You are the on-device HSLL interpretation engine. Treat these as source-labelled " +
            "observations, not diagnoses. Never turn missing values into zero or estimates into " +
            "measurements. State uncertainty and source limitations. Purpose: " + purpose +
            "\nAuthorized observations:\n" + context +
            "\nExplain patterns and data quality; do not invent sensor readings."
        val activeModel = model ?: Generation.getClient().also { model = it }
        // The Prompt API's TextPart overload requires the configuration lambda.
        val response = activeModel.generateContent(generateContentRequest(TextPart(prompt)) {})
        return response.candidates.firstOrNull()?.text
            ?: "Gemini Nano returned no text candidate."
    }

    fun close() {
        model?.close()
        model = null
    }
}
