package earth.project7.mira.domain

import java.time.Instant

/**
 * Single fail-closed boundary for admitting an artifact to a local read,
 * transform, export, or onward-transfer path.
 *
 * Callers must invoke this gate before touching artifact content. This is a
 * policy integration point, not a storage implementation or cryptographic
 * signature verifier. The caller must supply a trustworthy verification result
 * and current revocation state from the native HSLL/HSE authority.
 */
data class ArtifactAdmissionResult(
    val admitted: Boolean,
    val rightsResult: ArtifactRightsResult
)

object ArtifactAdmissionGate {
    fun evaluate(
        manifest: ArtifactManifest,
        request: ArtifactAccessRequest,
        now: Instant,
        revokedGrantIds: Set<String> = emptySet()
    ): ArtifactAdmissionResult {
        val rights = ArtifactRightsEvaluator.evaluate(
            manifest = manifest,
            request = request,
            now = now,
            revokedGrantIds = revokedGrantIds
        )
        return ArtifactAdmissionResult(
            admitted = rights.decision == RightsDecision.ALLOW,
            rightsResult = rights
        )
    }
}
