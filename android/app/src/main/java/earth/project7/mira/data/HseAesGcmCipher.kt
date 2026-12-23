package earth.project7.mira.data

import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * HSE authenticated-encryption primitive.
 *
 * The caller must supply a 256-bit key held by an approved key manager (Android Keystore
 * integration is a separate platform adapter). A fresh 96-bit nonce is generated per seal.
 * Associated data binds ciphertext to its envelope metadata without encrypting that metadata.
 */
class HseAesGcmCipher(
    private val key: SecretKey,
    private val random: SecureRandom = SecureRandom()
) {
    init {
        require(key.algorithm.equals("AES", ignoreCase = true)) { "HSE requires an AES key." }
        // Android Keystore keys are intentionally non-exportable (encoded == null).
        // Key provisioning must create AES-256 keys; validate exportable test/software keys here.
        key.encoded?.let { require(it.size == 32) { "HSE requires a 256-bit AES key." } }
    }

    fun seal(plaintext: ByteArray, associatedData: ByteArray): HseCiphertext {
        val nonce = ByteArray(NONCE_BYTES).also(random::nextBytes)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(TAG_BITS, nonce))
        cipher.updateAAD(associatedData)
        return HseCiphertext(nonce = nonce, ciphertextAndTag = cipher.doFinal(plaintext))
    }

    fun open(payload: HseCiphertext, associatedData: ByteArray): ByteArray {
        require(payload.nonce.size == NONCE_BYTES) { "Invalid HSE nonce length." }
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(TAG_BITS, payload.nonce))
        cipher.updateAAD(associatedData)
        return cipher.doFinal(payload.ciphertextAndTag)
    }

    companion object {
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val NONCE_BYTES = 12
        private const val TAG_BITS = 128
    }
}

data class HseCiphertext(
    val nonce: ByteArray,
    val ciphertextAndTag: ByteArray
)
