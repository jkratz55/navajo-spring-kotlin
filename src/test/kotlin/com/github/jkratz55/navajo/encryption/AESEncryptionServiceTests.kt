package com.github.jkratz55.navajo.encryption

import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertDoesNotThrow
import org.junit.jupiter.api.assertNotNull
import org.junit.jupiter.api.assertThrows
import java.util.Base64
import javax.crypto.BadPaddingException
import javax.crypto.IllegalBlockSizeException
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class AESEncryptionServiceTests {

    private lateinit var encryptionService: AESEncryptionService
    private lateinit var testKey: ByteArray

    @BeforeEach
    fun setUp() {
        testKey = "thisisatestkeyfortestingpurposes".toByteArray() // exactly 32 bytes
        encryptionService = AESEncryptionService(testKey)
    }

    @Test
    fun `encrypt should return non-null result with encrypted string and IV`() {
        // Given
        val plaintext = "Hello, World!"

        // When
        val result = encryptionService.encrypt(plaintext)

        // Then
        assertNotNull(result)
        assertNotNull(result.first) // encrypted string
        assertNotNull(result.second) // IV
        assertNotEquals("", result.first)
        assertNotEquals("", result.second)
    }

    @Test
    fun `encrypt should produce different results for same input on multiple calls`() {
        // Given
        val plaintext = "Hello, World!"

        // When
        val result1 = encryptionService.encrypt(plaintext)
        val result2 = encryptionService.encrypt(plaintext)

        // Then
        assertNotEquals(result1.first, result2.first) // encrypted strings should differ
        assertNotEquals(result1.second, result2.second) // IVs should differ
    }

    @Test
    fun `decrypt should return original plaintext when given valid encrypted data and IV`() {
        // Given
        val originalText = "Hello, World!"
        val encryptionResult = encryptionService.encrypt(originalText)

        // When
        val decryptedText = encryptionService.decrypt(encryptionResult.first, encryptionResult.second)

        // Then
        assertEquals(originalText, decryptedText)
    }

    @Test
    fun `encrypt and decrypt should work with empty string`() {
        // Given
        val originalText = ""

        // When
        val encryptionResult = encryptionService.encrypt(originalText)
        val decryptedText = encryptionService.decrypt(encryptionResult.first, encryptionResult.second)

        // Then
        assertEquals(originalText, decryptedText)
    }

    @Test
    fun `encrypt and decrypt should work with unicode characters`() {
        // Given
        val originalText = "Hello, 世界! 🌍 émojis and spëcial chars"

        // When
        val encryptionResult = encryptionService.encrypt(originalText)
        val decryptedText = encryptionService.decrypt(encryptionResult.first, encryptionResult.second)

        // Then
        assertEquals(originalText, decryptedText)
    }

    @Test
    fun `encrypt and decrypt should work with long text`() {
        // Given
        val originalText = "A".repeat(1000) // 1000 character string

        // When
        val encryptionResult = encryptionService.encrypt(originalText)
        val decryptedText = encryptionService.decrypt(encryptionResult.first, encryptionResult.second)

        // Then
        assertEquals(originalText, decryptedText)
    }

    @Test
    fun `decrypt should fail with invalid base64 encrypted string`() {
        // Given
        val invalidEncryptedString = "invalid-base64!"
        val validIV = Base64.getEncoder().encodeToString(ByteArray(16))

        // When & Then
        assertThrows<IllegalArgumentException> {
            encryptionService.decrypt(invalidEncryptedString, validIV)
        }
    }

    @Test
    fun `decrypt should fail with invalid base64 IV`() {
        // Given
        val validEncryptedString = Base64.getEncoder().encodeToString("test".toByteArray())
        val invalidIV = "invalid-base64!"

        // When & Then
        assertThrows<IllegalArgumentException> {
            encryptionService.decrypt(validEncryptedString, invalidIV)
        }
    }

    @Test
    fun `decrypt should fail with wrong IV`() {
        // Given
        val originalText = "Hello, World!"
        val encryptionResult = encryptionService.encrypt(originalText)
        val wrongIV = Base64.getEncoder().encodeToString(ByteArray(16)) // different IV

        // When & Then
        assertThrows<BadPaddingException> {
            encryptionService.decrypt(encryptionResult.first, wrongIV)
        }
    }

    @Test
    fun `decrypt should fail with tampered encrypted data`() {
        // Given
        val originalText = "Hello, World!"
        val encryptionResult = encryptionService.encrypt(originalText)

        // Tamper with the encrypted data
        val tamperedEncrypted = Base64.getEncoder().encodeToString("tampered data".toByteArray())

        // When & Then
        assertThrows<IllegalBlockSizeException> {
            encryptionService.decrypt(tamperedEncrypted, encryptionResult.second)
        }
    }

    @Test
    fun `IV should be 16 bytes when base64 decoded`() {
        // Given
        val plaintext = "test"

        // When
        val result = encryptionService.encrypt(plaintext)
        val decodedIV = Base64.getDecoder().decode(result.second)

        // Then
        assertEquals(16, decodedIV.size)
    }

    @Test
    fun `encrypted string should be valid base64`() {
        // Given
        val plaintext = "test"

        // When
        val result = encryptionService.encrypt(plaintext)

        // Then
        assertDoesNotThrow {
            Base64.getDecoder().decode(result.first)
        }
    }

    @Test
    fun `IV should be valid base64`() {
        // Given
        val plaintext = "test"

        // When
        val result = encryptionService.encrypt(plaintext)

        // Then
        assertDoesNotThrow {
            Base64.getDecoder().decode(result.second)
        }
    }

    @Test
    fun `decrypt with different AESEncryptionService instance should work with same key`() {
        // Given
        val originalText = "Hello, World!"
        val encryptionResult = encryptionService.encrypt(originalText)

        // Create another instance with the same key
        val anotherService = AESEncryptionService(testKey)

        // When
        val decryptedText = anotherService.decrypt(encryptionResult.first, encryptionResult.second)

        // Then
        assertEquals(originalText, decryptedText)
    }

    @Test
    fun `decrypt with different AESEncryptionService instance should fail with different key`() {
        // Given
        val originalText = "Hello, World!"
        val encryptionResult = encryptionService.encrypt(originalText)

        // Create another instance with a different key
        val differentKey = "thisisatestkeyfortestingpurposed".toByteArray() // 32 bytes
        val differentService = AESEncryptionService(differentKey)

        // When & Then
        assertThrows<BadPaddingException> {
            differentService.decrypt(encryptionResult.first, encryptionResult.second)
        }
    }

    @Test
    fun `constructor should accept exactly 32 byte key`() {
        // Given
        val validKey = ByteArray(32) { it.toByte() }

        // When & Then
        assertDoesNotThrow {
            AESEncryptionService(validKey)
        }
    }

    @Test
    fun `multiple encrypt decrypt cycles should work correctly`() {
        // Given
        val originalText = "Sensitive data that needs multiple encryptions"

        // When & Then
        repeat(5) {
            val encryptionResult = encryptionService.encrypt(originalText)
            val decryptedText = encryptionService.decrypt(encryptionResult.first, encryptionResult.second)
            assertEquals(originalText, decryptedText)
        }
    }
}