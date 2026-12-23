package earth.project7.mira.domain

import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ArtifactAdmissionGateTest {
    private val now = Instant.parse("2026-12-22T20:00:00Z")
    private val request = ArtifactAccessRequest("agent-b", "project7-collaboration", ArtifactOperation.READ)

    private fun manifest(
        signatureVerified: Boolean = true,
        recipients: Set<String> = setOf("agent-b"),
        purposes: Set<String> = setOf("project7-collaboration"),
        expiry: Instant? = now.plusSeconds(300),
        grants: Set<String> = setOf("grant-1")
    ) = ArtifactManifest(
        artifactId = "synthetic-artifact",
        contentDigest = "sha256:synthetic-fixture",
        artifactType = "synthetic-test",
        contributors = listOf(ArtifactContributor("agent-a", "synthetic", "author", "user_asserted")),
        rightsBasis = RightsBasis.USER_AUTHORIZED,
        provenanceStatus = ProvenanceStatus.VERIFIED,
        allowedOperations = setOf(ArtifactOperation.READ),
        allowedRecipients = recipients,
        allowedPurposes = purposes,
        grantIds = grants,
        expiresAt = expiry,
        confidentiality = "project_internal",
        manifestSignatureVerified = signatureVerified
    )

    @Test fun admitsOnlyAnExplicitlyAuthorizedRequest() {
        val result = ArtifactAdmissionGate.evaluate(manifest(), request, now)
        assertTrue(result.admitted)
        assertEquals(RightsDecision.ALLOW, result.rightsResult.decision)
    }

    @Test fun quarantinedManifestCannotEnterAnAdmissionPath() {
        val result = ArtifactAdmissionGate.evaluate(manifest(signatureVerified = false), request, now)
        assertFalse(result.admitted)
        assertEquals(RightsDecision.QUARANTINE_UNKNOWN, result.rightsResult.decision)
    }

    @Test fun recipientAndPurposeMismatchAreDenied() {
        assertFalse(ArtifactAdmissionGate.evaluate(manifest(recipients = setOf("other-agent")), request, now).admitted)
        assertFalse(ArtifactAdmissionGate.evaluate(manifest(purposes = setOf("other-purpose")), request, now).admitted)
    }

    @Test fun expiredOrRevokedPermissionIsDenied() {
        assertFalse(ArtifactAdmissionGate.evaluate(manifest(expiry = now), request, now).admitted)
        assertFalse(ArtifactAdmissionGate.evaluate(manifest(), request, now, setOf("grant-1")).admitted)
    }

    @Test fun trainingAndOnwardSharingRequireTheirOwnExplicitRights() {
        val training = request.copy(operation = ArtifactOperation.TRAIN)
        val onward = request.copy(operation = ArtifactOperation.ONWARD_SHARE)
        assertFalse(ArtifactAdmissionGate.evaluate(manifest(), training, now).admitted)
        assertFalse(ArtifactAdmissionGate.evaluate(manifest(), onward, now).admitted)
    }
}
