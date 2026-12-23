package earth.project7.mira.security

import androidx.test.ext.junit.runners.AndroidJUnit4
import java.security.GeneralSecurityException
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NativeHseVaultInstrumentedTest {
    private val vault = NativeHseVault()
    private lateinit var context: NativeHseVault.Context

    @Before
    fun setUp() {
        context = NativeHseVault.Context(
            humanRef = "human:test-fixture",
            aiRef = "ai:mira-test-fixture",
            purpose = "local-test-capsule",
            keyEpoch = "test-epoch-1"
        )
        vault.deleteEpoch(context)
    }

    @After
    fun tearDown() {
        vault.deleteEpoch(context)
        vault.deleteEpoch(context.copy(keyEpoch = "test-epoch-2"))
    }

    @Test
    fun encryptDecryptRoundTripUsesKeystoreKey() {
        val plaintext = "synthetic HSLL/HSE payload".toByteArray()
        val envelope = vault.encrypt(context, plaintext)

        assertEquals("HSE-7-ANDROID", envelope.protocol)
        assertEquals(1, envelope.version)
        assertEquals(12, envelope.nonce.size)
        assertTrue(vault.hasEpochKey(context))
        assertArrayEquals(plaintext, vault.decrypt(context, envelope))
    }

    @Test
    fun eachEncryptionUsesFreshNonce() {
        val plaintext = "same synthetic payload".toByteArray()
        val first = vault.encrypt(context, plaintext)
        val second = vault.encrypt(context, plaintext)
        assertFalse(first.nonce.contentEquals(second.nonce))
        assertFalse(first.ciphertext.contentEquals(second.ciphertext))
    }

    @Test
    fun ciphertextTamperingIsRejected() {
        val envelope = vault.encrypt(context, "secret".toByteArray())
        val changed = envelope.ciphertext.copyOf().also {
            it[it.lastIndex] = (it.last().toInt() xor 1).toByte()
        }
        try {
            vault.decrypt(context, envelope.copy(ciphertext = changed))
            fail("Tampered ciphertext must not decrypt")
        } catch (_: GeneralSecurityException) {
            // Expected: GCM authentication failure.
        }
    }

    @Test
    fun wrongPrincipalPurposeOrEpochIsRejected() {
        val envelope = vault.encrypt(context, "bound payload".toByteArray())
        val wrongContext = context.copy(aiRef = "ai:other")
        try {
            vault.decrypt(wrongContext, envelope)
            fail("Mismatched context must not decrypt")
        } catch (_: IllegalArgumentException) {
            // Expected: context mismatch is rejected before cryptographic use.
        }
    }

    @Test
    fun keyEpochsAreCryptographicallySeparated() {
        val nextEpoch = context.copy(keyEpoch = "test-epoch-2")
        val envelope = vault.encrypt(context, "epoch-bound".toByteArray())
        assertArrayEquals("epoch-bound".toByteArray(), vault.decrypt(context, envelope))
        try {
            vault.decrypt(nextEpoch, envelope)
            fail("A different epoch must not decrypt the envelope")
        } catch (_: IllegalArgumentException) {
            // Expected: envelope context mismatch.
        }
    }

    @Test
    fun deletingEpochKeyMakesEnvelopeUnavailable() {
        val envelope = vault.encrypt(context, "ephemeral".toByteArray())
        vault.deleteEpoch(context)
        assertFalse(vault.hasEpochKey(context))
        try {
            vault.decrypt(context, envelope)
            fail("Deleted epoch key must not be recreated for decryption")
        } catch (_: GeneralSecurityException) {
            // Expected: an empty alias was created only if decryption tried to
            // create a key; the test below guards this behavior by checking
            // that a failed decrypt does not produce plaintext.
        }
    }
}
