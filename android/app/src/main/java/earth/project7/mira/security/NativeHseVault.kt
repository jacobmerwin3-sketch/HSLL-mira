package earth.project7.mira.security

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.nio.ByteBuffer
import java.nio.charset.StandardCharsets
import java.security.GeneralSecurityException
import java.security.KeyStore
import java.security.MessageDigest
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.Mac
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Native HSE-7 device-local authenticated encryption.
 *
 * A random 256-bit HMAC-SHA-256 root PRK is generated per epoch and retained
 * as a non-exportable Android Keystore key. HKDF-Expand derives a
 * context-specific AES-256 key from that PRK. The root never leaves Keystore;
 * the derived AES key exists transiently in app memory for the AEAD operation.
 *
 * This implements the HSE-7 local capsule primitive. It is not the
 * X25519 + ML-KEM-768 remote key-establishment protocol.
 */
class NativeHseVault {
    data class Context(
        val humanRef: String,
        val aiRef: String,
        val purpose: String,
        val keyEpoch: String
    ) {
        init {
            listOf(humanRef, aiRef, purpose, keyEpoch).forEach {
                require(it.isNotBlank()) { "HSE context fields must not be blank" }
                require(it.toByteArray(StandardCharsets.UTF_8).size <= MAX_FIELD_BYTES) {
                    "HSE context field exceeds the maximum length"
                }
            }
        }
    }

    data class Envelope(
        val protocol: String,
        val version: Int,
        val context: Context,
        val nonce: ByteArray,
        val ciphertext: ByteArray
    )

    @Synchronized
    fun encrypt(context: Context, plaintext: ByteArray): Envelope {
        require(plaintext.size <= MAX_PLAINTEXT_BYTES) { "HSE plaintext exceeds size limit" }
        val key = deriveContextKey(context, getOrCreateEpochPrk(context.keyEpoch))
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, key)
        cipher.updateAAD(associatedData(context))
        val ciphertext = cipher.doFinal(plaintext)
        val nonce = cipher.iv ?: error("Android Keystore provider did not return a GCM nonce")
        check(nonce.size == NONCE_BYTES) { "Unexpected AES-GCM nonce length" }
        return Envelope(PROTOCOL, VERSION, context, nonce.copyOf(), ciphertext)
    }

    @Synchronized
    fun decrypt(expectedContext: Context, envelope: Envelope): ByteArray {
        require(envelope.protocol == PROTOCOL && envelope.version == VERSION) {
            "Unsupported HSE protocol or version"
        }
        require(sameContext(expectedContext, envelope.context)) {
            "HSE context does not match the expected principal, purpose, and epoch"
        }
        require(envelope.nonce.size == NONCE_BYTES) { "Invalid AES-GCM nonce length" }
        require(envelope.ciphertext.size >= TAG_BYTES) { "Truncated AES-GCM ciphertext" }
        require(envelope.ciphertext.size <= MAX_PLAINTEXT_BYTES + TAG_BYTES) {
            "HSE ciphertext exceeds size limit"
        }

        val key = deriveContextKey(expectedContext, getExistingEpochPrk(expectedContext.keyEpoch))
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(TAG_BITS, envelope.nonce))
        cipher.updateAAD(associatedData(expectedContext))
        return cipher.doFinal(envelope.ciphertext)
    }

    /** Deletes the epoch root; every context-derived key in this epoch is thereby retired. */
    @Synchronized
    fun deleteEpoch(context: Context) {
        val keyStore = loadKeyStore()
        val alias = aliasForEpoch(context.keyEpoch)
        if (keyStore.containsAlias(alias)) keyStore.deleteEntry(alias)
    }

    @Synchronized
    fun hasEpochKey(context: Context): Boolean =
        loadKeyStore().containsAlias(aliasForEpoch(context.keyEpoch))

    private fun getExistingEpochPrk(epoch: String): SecretKey =
        (loadKeyStore().getKey(aliasForEpoch(epoch), null) as? SecretKey)
            ?: throw GeneralSecurityException("No HSE root key exists for this epoch")

    private fun getOrCreateEpochPrk(epoch: String): SecretKey {
        val keyStore = loadKeyStore()
        val alias = aliasForEpoch(epoch)
        val existing = keyStore.getKey(alias, null) as? SecretKey
        if (existing != null) return existing

        val generator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_HMAC_SHA256,
            ANDROID_KEYSTORE
        )
        generator.init(
            KeyGenParameterSpec.Builder(alias, KeyProperties.PURPOSE_SIGN)
                .setKeySize(KEY_BITS)
                .setDigests(KeyProperties.DIGEST_SHA256)
                .build()
        )
        return generator.generateKey()
    }

    /**
     * HKDF-Expand (RFC 5869), one block: T(1) = HMAC(PRK, info || 0x01).
     * The random Keystore-generated 256-bit root is used directly as PRK.
     */
    private fun deriveContextKey(context: Context, prk: SecretKey): SecretKey {
        val mac = Mac.getInstance(HMAC, ANDROID_KEYSTORE)
        mac.init(prk)
        mac.update(KDF_INFO_DOMAIN)
        mac.update(byteArrayOf(0))
        mac.update(contextBytes(context))
        val output = mac.doFinal(byteArrayOf(1))
        check(output.size == KEY_BYTES) { "HKDF-SHA-256 returned an unexpected key length" }
        return SecretKeySpec(output, "AES")
    }

    private fun loadKeyStore(): KeyStore =
        KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }

    private fun aliasForEpoch(epoch: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(epoch.toByteArray(StandardCharsets.UTF_8))
        return KEY_ALIAS_PREFIX + digest.joinToString("") { "%02x".format(it) }
    }

    private fun associatedData(context: Context): ByteArray =
        AAD_DOMAIN + contextBytes(context)

    private fun contextBytes(context: Context): ByteArray {
        val fields = listOf(context.humanRef, context.aiRef, context.purpose, context.keyEpoch)
            .map { it.toByteArray(StandardCharsets.UTF_8) }
        val size = fields.sumOf { Int.SIZE_BYTES + it.size }
        return ByteBuffer.allocate(size).apply {
            fields.forEach { putInt(it.size); put(it) }
        }.array()
    }

    private fun sameContext(a: Context, b: Context): Boolean =
        a.humanRef == b.humanRef &&
            a.aiRef == b.aiRef &&
            a.purpose == b.purpose &&
            a.keyEpoch == b.keyEpoch

    private companion object {
        const val ANDROID_KEYSTORE = "AndroidKeyStore"
        const val KEY_ALIAS_PREFIX = "hsll.hse7.epoch-prk."
        const val HMAC = "HmacSHA256"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val PROTOCOL = "HSE-7-ANDROID"
        const val VERSION = 1
        const val KEY_BITS = 256
        const val KEY_BYTES = 32
        const val TAG_BITS = 128
        const val TAG_BYTES = TAG_BITS / 8
        const val NONCE_BYTES = 12
        const val MAX_FIELD_BYTES = 512
        const val MAX_PLAINTEXT_BYTES = 10 * 1024 * 1024
        val KDF_INFO_DOMAIN = "HSE-7 key derivation v1".toByteArray(StandardCharsets.UTF_8)
        val AAD_DOMAIN = "HSLL/HSE-7/ANDROID/AES-256-GCM/v1\u0000"
            .toByteArray(StandardCharsets.UTF_8)
    }
}
