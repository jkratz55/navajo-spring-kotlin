package com.github.jkratz55.navajo.encryption

import io.micrometer.tracing.annotation.NewSpan
import java.security.SecureRandom
import java.util.*
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

typealias EncryptedString = String
typealias IV = String
typealias EncryptionResult = Pair<EncryptedString, IV>

/**
 * A service implementation for AES encryption and decryption using AES/CBC/PKCS5Padding.
 *
 * This class provides functionality to securely encrypt and decrypt data using the AES algorithm,
 * employing a symmetric key and initialization vectors for enhanced security. The implementation
 * uses CBC (Cipher Block Chaining) mode and PKCS#5 padding for block cipher operation.
 *
 * @constructor Initializes the encryption service with a specified AES encryption key.
 * The key must be 32 bytes long (256-bit) to ensure compatibility with the AES algorithm.
 *
 * @param key A 256-bit AES key as a byte array used for encryption and decryption operations.
 * Ensure that the key is securely generated and stored.
 */
open class AESEncryptionService(private val key: ByteArray) : EncryptionService {

    companion object {
        private const val CIPHER = "AES/CBC/PKCS5Padding"
        private const val ALGORITHM = "AES"
    }

    /**
     * Encrypts the provided plaintext value using AES encryption with CBC mode and PKCS#5 padding.
     * A random initialization vector (IV) is generated for each encryption, and the result includes
     * both the base64-encoded encrypted data and the base64-encoded IV.
     *
     * @param value the plaintext value to encrypt
     * @return a pair containing the base64-encoded encrypted string and the base64-encoded IV
     */
    @NewSpan(name = "AESEncryptionService.encrypt")
    override fun encrypt(value: String): EncryptionResult {
        val cipher = Cipher.getInstance(CIPHER)
        val keySpec = SecretKeySpec(key, ALGORITHM)

        val iv = ByteArray(16).apply {
            SecureRandom().nextBytes(this)
        }
        val ivSpec = IvParameterSpec(iv)

        cipher.init(Cipher.ENCRYPT_MODE, keySpec, ivSpec)

        val encrypted = cipher.doFinal(value.toByteArray())
        val encryptedString: EncryptedString = Base64.getEncoder().encodeToString(encrypted)
        val ivString: IV = Base64.getEncoder().encodeToString(iv)

        return EncryptionResult(encryptedString, ivString)
    }

    /**
     * Decrypts the provided base64-encoded encrypted string using AES decryption with CBC mode and PKCS#5 padding.
     * Requires the corresponding base64-encoded initialization vector (IV) used during encryption.
     *
     * @param encrypted the base64-encoded encrypted string to decrypt
     * @param iv the base64-encoded initialization vector (IV) used during the encryption process
     * @return the decrypted plaintext string
     */
    @NewSpan(name = "AESEncryptionService.decrypt")
    override fun decrypt(encrypted: EncryptedString, iv: IV): String {
        val cipherText = Base64.getDecoder().decode(encrypted)
        val decodedIv = Base64.getDecoder().decode(iv)

        val cipher = Cipher.getInstance(CIPHER)
        val keySpec = SecretKeySpec(key, ALGORITHM)
        val ivSpec = IvParameterSpec(decodedIv)

        cipher.init(Cipher.DECRYPT_MODE, keySpec, ivSpec)
        return String(cipher.doFinal(cipherText))
    }
}