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
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Device-local HSE-7 authenticated encryption.
 *
 * Keys are generated and retained by Android Keystore; raw key material is never
 * exported to application code. A separate key alias is derived for each
 * (human, AI, purpose, epoch) context. This is a local-storage primitive, not
 * a network key exchange and not the X25519 + ML-KEM hybrid protocol.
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
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey(context))
        val aad = associatedData(context)
        cipher.updateAAD(aad)
        val ciphertext = cipher.doFinal(plaintext)
        val nonce = cipher.iv ?: error("Android Keystore did not return a GCM nonce")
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

        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(
            Cipher.DECRYPT_MODE,
            getExistingKey(expectedContext),
            GCMParameterSpec(TAG_BITS, envelope.nonce)
        )
        cipher.updateAAD(associatedData(expectedContext))
        return cipher.doFinal(envelope.ciphertext)
    }

    /** Deletes only this context's epoch key. Existing envelopes then become undecryptable. */
    @Synchronized
    fun deleteEpoch(context: Context) {
        val keyStore = loadKeyStore()
        if (keyStore.containsAlias(aliasFor(context))) {
            keyStore.deleteEntry(aliasFor(context))
        }
    }

    @Synchronized
    fun hasEpochKey(context: Context): Boolean =
        loadKeyStore().containsAlias(aliasFor(context))

    private fun getExistingKey(context: Context): SecretKey =
        (loadKeyStore().getKey(aliasFor(context), null) as? SecretKey)
            ?: throw GeneralSecurityException("No HSE key exists for this context and epoch")

    private fun getOrCreateKey(context: Context): SecretKey {
        val keyStore = loadKeyStore()
        val alias = aliasFor(context)
        val existing = keyStore.getKey(alias, null) as? SecretKey
        if (existing != null) return existing

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        generator.init(
            KeyGenParameterSpec.Builder(
                alias,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setKeySize(KEY_BITS)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .build()
        )
        return generator.generateKey()
    }

    private fun loadKeyStore(): KeyStore =
        KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }

    private fun aliasFor(context: Context): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(contextBytes(context))
        return KEY_ALIAS_PREFIX + digest.joinToString("") { "%02x".format(it) }
    }

    private fun associatedData(context: Context): ByteArray =
        DOMAIN_SEPARATOR + contextBytes(context)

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
        const val KEY_ALIAS_PREFIX = "hsll.hse7.aesgcm."
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val PROTOCOL = "HSE-7-ANDROID"
        const val VERSION = 1
        const val KEY_BITS = 256
        const val TAG_BITS = 128
        const val TAG_BYTES = TAG_BITS / 8
        const val NONCE_BYTES = 12
        const val MAX_FIELD_BYTES = 512
        const val MAX_PLAINTEXT_BYTES = 10 * 1024 * 1024
        val DOMAIN_SEPARATOR = "HSLL/HSE-7/ANDROID/AES-256-GCM/v1\u0000"
            .toByteArray(StandardCharsets.UTF_8)
    }
}
