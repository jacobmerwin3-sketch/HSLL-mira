package earth.project7.mira.data

enum class HsllDomain { BIOLOGICAL, ENVIRONMENTAL, DIGITAL }
enum class HsllValueKind { MEASURED, ESTIMATED, INFERRED, SELF_REPORTED, SYNTHETIC }

/**
 * Canonical HSLL observation envelope. Provenance and uncertainty travel with the value;
 * null means unknown, never zero. Every consumer must preserve this lineage.
 */
data class HsllObservation(
    val id: String,
    val domain: HsllDomain,
    val metric: String,
    val value: String?,
    val unit: String?,
    val sourceId: String,
    val sourceType: String,
    val observedAtEpochMs: Long,
    val receivedAtEpochMs: Long,
    val kind: HsllValueKind,
    val confidence: Float?,
    val uncertainty: Float?,
    val provenanceLabel: String,
    val consentRef: String
) {
    init {
        require(id.isNotBlank() && metric.isNotBlank())
        require(sourceId.isNotBlank() && sourceType.isNotBlank())
        require(observedAtEpochMs > 0L && receivedAtEpochMs >= observedAtEpochMs)
        require(confidence == null || confidence in 0f..1f)
        require(uncertainty == null || uncertainty in 0f..1f)
        require(provenanceLabel.isNotBlank())
        require(consentRef.isNotBlank())
        require(value != null || unit == null) { "Missing data is never encoded as zero or given a unit." }
    }
}

data class HseConsentGrant(
    val consentRef: String,
    val domains: Set<HsllDomain>,
    val metrics: Set<String>,
    val purpose: String,
    val destination: String,
    val expiresAtEpochMs: Long,
    val revoked: Boolean = false
) {
    fun permits(item: HsllObservation, requestedPurpose: String, requestedDestination: String, nowEpochMs: Long): Boolean =
        !revoked && nowEpochMs < expiresAtEpochMs && consentRef == item.consentRef &&
            item.domain in domains && item.metric in metrics &&
            purpose == requestedPurpose && destination == requestedDestination
}
