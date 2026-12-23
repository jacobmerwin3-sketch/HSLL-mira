package earth.project7.mira.domain

import java.time.Instant

enum class ArtifactOperation {
    DISCOVER, READ, QUOTE, SUMMARIZE, TRANSFORM, DERIVE, EXPORT, PUBLISH, TRAIN, ONWARD_SHARE
}

enum class RightsBasis { OWNER_PERMISSION, PROVIDER_TERMS, LICENSE, CONTRACT, PUBLIC_DOMAIN, USER_AUTHORIZED, UNKNOWN }
enum class ProvenanceStatus { VERIFIED, PARTIALLY_VERIFIED, ASSERTED, UNKNOWN }
enum class RightsDecision { ALLOW, REQUIRE_APPROVAL, DENY, QUARANTINE_UNKNOWN }

data class ArtifactContributor(
    val principalId: String,
    val provider: String,
    val role: String,
    val identityAssurance: String
) {
    init {
        require(principalId.isNotBlank() && provider.isNotBlank() && role.isNotBlank())
        require(identityAssurance in setOf("verified", "provider_attested", "user_asserted", "unverified"))
    }
}

/**
 * Rights metadata travels with the artifact. This is a local policy model, not a
 * legal determination or cryptographic signature. Parent manifests are evaluated
 * recursively so a derivative cannot silently shed a source restriction.
 */
data class ArtifactManifest(
    val artifactId: String,
    val contentDigest: String,
    val artifactType: String,
    val contributors: List<ArtifactContributor>,
    val parentManifests: List<ArtifactManifest> = emptyList(),
    val rightsBasis: RightsBasis = RightsBasis.UNKNOWN,
    val provenanceStatus: ProvenanceStatus = ProvenanceStatus.UNKNOWN,
    val allowedOperations: Set<ArtifactOperation> = emptySet(),
    val allowedRecipients: Set<String> = emptySet(),
    val allowedPurposes: Set<String> = emptySet(),
    val grantIds: Set<String> = emptySet(),
    val expiresAt: Instant? = null,
    val confidentiality: String = "unknown",
    val manifestSignatureVerified: Boolean = false
) {
    init {
        require(artifactId.isNotBlank() && contentDigest.isNotBlank() && artifactType.isNotBlank())
        require(contributors.isNotEmpty()) { "At least one attributed contributor is required" }
    }
}

data class ArtifactAccessRequest(
    val recipientPrincipalId: String,
    val purpose: String,
    val operation: ArtifactOperation
)

data class ArtifactRightsResult(
    val decision: RightsDecision,
    val reason: String,
    val artifactId: String
)

object ArtifactRightsEvaluator {
    fun evaluate(
        manifest: ArtifactManifest,
        request: ArtifactAccessRequest,
        now: Instant,
        revokedGrantIds: Set<String> = emptySet()
    ): ArtifactRightsResult {
        if (!manifest.manifestSignatureVerified) {
            return result(manifest, RightsDecision.QUARANTINE_UNKNOWN, "Manifest signature is not verified")
        }
        if (manifest.rightsBasis == RightsBasis.UNKNOWN ||
            manifest.provenanceStatus == ProvenanceStatus.UNKNOWN ||
            manifest.confidentiality == "unknown") {
            return result(manifest, RightsDecision.QUARANTINE_UNKNOWN, "Rights, provenance, or confidentiality is unknown")
        }
        if (manifest.expiresAt != null && !now.isBefore(manifest.expiresAt)) {
            return result(manifest, RightsDecision.DENY, "Artifact permission has expired")
        }
        if (manifest.grantIds.any { it in revokedGrantIds }) {
            return result(manifest, RightsDecision.DENY, "A required grant has been revoked")
        }
        if (request.operation == ArtifactOperation.TRAIN) {
            return result(manifest, RightsDecision.DENY, "Training is denied by default; a separate explicit training-rights path is required")
        }
        if (request.recipientPrincipalId !in manifest.allowedRecipients) {
            return result(manifest, RightsDecision.DENY, "Recipient is not authorized")
        }
        if (request.purpose !in manifest.allowedPurposes) {
            return result(manifest, RightsDecision.DENY, "Purpose is not authorized")
        }
        if (request.operation !in manifest.allowedOperations) {
            return result(manifest, RightsDecision.DENY, "Operation is not authorized")
        }
        for (parent in manifest.parentManifests) {
            val parentResult = evaluate(parent, request, now, revokedGrantIds)
            if (parentResult.decision != RightsDecision.ALLOW) {
                return result(
                    manifest,
                    parentResult.decision,
                    "Parent ${parent.artifactId} restriction: ${parentResult.reason}"
                )
            }
        }
        return result(manifest, RightsDecision.ALLOW, "Manifest and inherited restrictions permit this operation")
    }

    private fun result(
        manifest: ArtifactManifest,
        decision: RightsDecision,
        reason: String
    ) = ArtifactRightsResult(decision, reason, manifest.artifactId)
}
