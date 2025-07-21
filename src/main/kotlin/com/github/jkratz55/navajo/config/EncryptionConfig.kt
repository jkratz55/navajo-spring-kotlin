package com.github.jkratz55.navajo.config

import com.github.jkratz55.navajo.encryption.AESEncryptionService
import com.github.jkratz55.navajo.encryption.EncryptionService
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.util.*

@ConfigurationProperties(prefix = "application.encryption")
internal data class EncryptionProperties(
    val key: String
)

@Configuration
class EncryptionConfig() {

    /**
     * Creates and configures an `EncryptionService` instance based on the provided `EncryptionProperties`.
     * The service uses AES encryption with a 256-bit key for secure data encryption and decryption.
     *
     * @param properties the encryption-related properties, including the base64-encoded AES key
     * @return the configured `EncryptionService` instance
     * @throws IllegalArgumentException if the decoded AES key is not 32 bytes (256-bit) long
     */
    @Bean
    internal fun encryptionService(properties: EncryptionProperties): EncryptionService {
        val key = Base64.getDecoder().decode(properties.key)
        require(key.size == 32) {"AES key must be 32 bytes long"}
        return AESEncryptionService(key)
    }
}