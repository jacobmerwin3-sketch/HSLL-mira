package earth.project7.mira.data

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import javax.crypto.KeyGenerator

/** Deterministic policy/security acceptance tests run by the Android unit-test CI job. */
class HsePolicyGhostTest {
    private fun observation(consentRef: String = "grant-1") = HsllObservation(
        id = "obs-1",
        domain = HsllDomain.BIOLOGICAL,
        metric = "heart_rate",
        value = "72",
        unit = "beats/min",
        sourceId = "pixel-camera",
        sourceType = "camera-ppg",
        observedAtEpochMs = 1_000L,
        receivedAtEpochMs = 1_100L,
        kind = HsllValueKind.ESTIMATED,
        confidence = 0.8f,
        uncertainty = 0.2f,
        provenanceLabel = "camera-ppg-estimate",
        consentRef = consentRef
    )

    private fun grant(
        revoked: Boolean = false,
        expiresAt: Long = 5_000L,
        metrics: Set<String> = setOf("heart_rate")
    ) = HseConsentGrant(
        consentRef = "grant-1",
        domains = setOf(HsllDomain.BIOLOGICAL),
        metrics = metrics,
        purpose = "local-test",
        destination = "gemini-nano",
        expiresAtEpochMs = expiresAt,
        revoked = revoked
    )

    @Test fun permitsOnlyMatchingMetricPurposeDestinationAndConsent() {
        val item = observation()
        assertTrue(grant().permits(item, "local-test", "gemini-nano", 2_000L))
        assertFalse(grant().permits(item, "other-purpose", "gemini-nano", 2_000L))
        assertFalse(grant().permits(item, "local-test", "other-agent", 2_000L))
        assertFalse(grant(metrics = setOf("steps")).permits(item, "local-test", "gemini-nano", 2_000L))
        assertFalse(grant().permits(observation("different-grant"), "local-test", "gemini-nano", 2_000L))
    }

    @Test fun rejectsExpiredAndRevokedGrants() {
        val item = observation()
        assertFalse(grant(expiresAt = 2_000L).permits(item, "local-test", "gemini-nano", 2_000L))
        assertFalse(grant(revoked = true).permits(item, "local-test", "gemini-nano", 1_500L))
    }

    @Test fun aes256GcmAuthenticatesPayloadAndMetadata() {
        val generator = KeyGenerator.getInstance("AES").apply { init(256) }
        val cipher = HseAesGcmCipher(generator.generateKey())
        val plaintext = "HSLL observation payload".toByteArray()
        val aad = "schema=v1;destination=mira".toByteArray()
        val sealed = cipher.seal(plaintext, aad)
        assertArrayEquals(plaintext, cipher.open(sealed, aad))
        assertFalse(sealed.nonce.contentEquals(cipher.seal(plaintext, aad).nonce))
    }

    @Test fun aes256GcmRejectsAlteredAssociatedData() {
        val generator = KeyGenerator.getInstance("AES").apply { init(256) }
        val cipher = HseAesGcmCipher(generator.generateKey())
        val sealed = cipher.seal("secret".toByteArray(), "destination=mira".toByteArray())
        try {
            cipher.open(sealed, "destination=unknown".toByteArray())
            throw AssertionError("Tampered associated data must fail authentication.")
        } catch (_: javax.crypto.AEADBadTagException) {
            // Expected: GCM authentication rejected the changed envelope metadata.
        }
    }
}
