package earth.project7.mira.edge

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.Signature
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Device-local cryptography. AES key material never leaves Android Keystore.
 * The ECDSA key is a device receipt key, NOT the owner's Ed25519 manifest key.
 */
internal class EdgeCrypto {
    data class Sealed(val nonce: ByteArray, val ciphertext: ByteArray)

    private val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }

    init {
        ensureAesKey()
        ensureDeviceReceiptKey()
    }

    private fun ensureAesKey(): SecretKey {
        (store.getKey(AES_ALIAS, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(
            KeyGenParameterSpec.Builder(
                AES_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setKeySize(256)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .build()
        )
        return generator.generateKey()
    }

    private fun ensureDeviceReceiptKey() {
        if (store.containsAlias(RECEIPT_ALIAS)) return
        val generator = KeyPairGenerator.getInstance(KeyProperties.KEY_ALGORITHM_EC, "AndroidKeyStore")
        generator.initialize(
            KeyGenParameterSpec.Builder(
                RECEIPT_ALIAS,
                KeyProperties.PURPOSE_SIGN or KeyProperties.PURPOSE_VERIFY
            )
                .setAlgorithmParameterSpec(java.security.spec.ECGenParameterSpec("secp256r1"))
                .setDigests(KeyProperties.DIGEST_SHA256)
                .build()
        )
        generator.generateKeyPair()
    }

    fun seal(plaintext: ByteArray, aad: ByteArray): Sealed {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, ensureAesKey())
        cipher.updateAAD(aad)
        return Sealed(cipher.iv, cipher.doFinal(plaintext))
    }

    fun open(nonce: ByteArray, ciphertext: ByteArray, aad: ByteArray): ByteArray {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, ensureAesKey(), GCMParameterSpec(128, nonce))
        cipher.updateAAD(aad)
        return cipher.doFinal(ciphertext)
    }

    /** Signs local receipts with a device key. It does not satisfy Ed25519 owner-manifest verification. */
    fun signDeviceReceipt(message: ByteArray): ByteArray {
        val privateKey = (store.getKey(RECEIPT_ALIAS, null) as java.security.PrivateKey)
        return Signature.getInstance("SHA256withECDSA").run {
            initSign(privateKey)
            update(message)
            sign()
        }
    }

    fun deviceReceiptPublicKeyEncoded(): ByteArray =
        store.getCertificate(RECEIPT_ALIAS).publicKey.encoded

    companion object {
        private const val AES_ALIAS = "hsll.edge.queue.aesgcm.v1"
        private const val RECEIPT_ALIAS = "hsll.edge.device-receipt.p256.v1"
    }
}
