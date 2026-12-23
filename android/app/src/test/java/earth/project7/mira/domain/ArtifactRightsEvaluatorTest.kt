package earth.project7.mira.domain

import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Test

class ArtifactRightsEvaluatorTest {
    private val now = Instant.parse("2026-12-22T20:00:00Z")
    private val request = ArtifactAccessRequest("agent-b", "project7-collaboration", ArtifactOperation.READ)

    private fun manifest(
        id: String = "artifact-a",
        operations: Set<ArtifactOperation> = setOf(ArtifactOperation.READ),
        recipients: Set<String> = setOf("agent-b"),
        purposes: Set<String> = setOf("project7-collaboration"),
        parents: List<ArtifactManifest> = emptyList(),
        grants: Set<String> = setOf("grant-1"),
        expiry: Instant? = now.plusSeconds(600),
        basis: RightsBasis = RightsBasis.USER_AUTHORIZED,
        provenance: ProvenanceStatus = ProvenanceStatus.VERIFIED,
        signatureVerified: Boolean = true
    ) = ArtifactManifest(
        artifactId = id,
        contentDigest = "sha256:synthetic-test-digest-$id",
        artifactType = "synthetic-record",
        contributors = listOf(ArtifactContributor("agent-a", "synthetic", "author", "user_asserted")),
        parentManifests = parents,
        rightsBasis = basis,
        provenanceStatus = provenance,
        allowedOperations = operations,
        allowedRecipients = recipients,
        allowedPurposes = purposes,
        grantIds = grants,
        expiresAt = expiry,
        confidentiality = "project_internal",
        manifestSignatureVerified = signatureVerified
    )

    @Test fun permitsOnlyExplicitlyScopedRead() {
        assertEquals(RightsDecision.ALLOW, ArtifactRightsEvaluator.evaluate(manifest(), request, now).decision)
    }

    @Test fun deniesUnknownRecipientPurposeAndOperation() {
        assertEquals(RightsDecision.DENY, ArtifactRightsEvaluator.evaluate(manifest(recipients = emptySet()), request, now).decision)
        assertEquals(RightsDecision.DENY, ArtifactRightsEvaluator.evaluate(manifest(purposes = emptySet()), request, now).decision)
        assertEquals(RightsDecision.DENY, ArtifactRightsEvaluator.evaluate(manifest(operations = emptySet()), request, now).decision)
    }

    @Test fun quarantinesUnknownOrUnsignedManifest() {
        assertEquals(RightsDecision.QUARANTINE_UNKNOWN, ArtifactRightsEvaluator.evaluate(manifest(basis = RightsBasis.UNKNOWN), request, now).decision)
        assertEquals(RightsDecision.QUARANTINE_UNKNOWN, ArtifactRightsEvaluator.evaluate(manifest(signatureVerified = false), request, now).decision)
    }

    @Test fun deniesExpiredAndRevokedGrant() {
        assertEquals(RightsDecision.DENY, ArtifactRightsEvaluator.evaluate(manifest(expiry = now), request, now).decision)
        assertEquals(RightsDecision.DENY, ArtifactRightsEvaluator.evaluate(manifest(), request, now, setOf("grant-1")).decision)
    }

    @Test fun derivativeCannotWidenParentRights() {
        val parent = manifest(id = "parent", recipients = setOf("agent-c"))
        val derivative = manifest(id = "derivative", parents = listOf(parent))
        assertEquals(RightsDecision.DENY, ArtifactRightsEvaluator.evaluate(derivative, request, now).decision)
    }

    @Test fun trainingIsDeniedEvenWhenOtherOperationsAreAllowed() {
        val trainingRequest = request.copy(operation = ArtifactOperation.TRAIN)
        val trainingManifest = manifest(operations = setOf(ArtifactOperation.READ, ArtifactOperation.TRAIN))
        assertEquals(RightsDecision.DENY, ArtifactRightsEvaluator.evaluate(trainingManifest, trainingRequest, now).decision)
    }
}
