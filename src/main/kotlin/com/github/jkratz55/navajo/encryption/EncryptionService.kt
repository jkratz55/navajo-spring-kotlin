package com.github.jkratz55.navajo.encryption

/**
 * Defines encryption and decryption operations.
 *
 * This interface should be implemented by classes that provide functionality
 * to securely encrypt plaintext values and decrypt encrypted data using a specified
 * encryption mechanism. The encryption typically involves both the plaintext and an
 * initialization vector (IV) for added security.
 */
interface EncryptionService {
    fun encrypt(value: String): EncryptionResult
    fun decrypt(encrypted: EncryptedString, iv: IV): String
}