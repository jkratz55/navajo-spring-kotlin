package com.github.jkratz55.navajo.secrets

import com.github.jkratz55.navajo.config.SecretConfig
import com.github.jkratz55.navajo.encryption.EncryptionService
import io.micrometer.tracing.annotation.NewSpan
import org.jooq.exception.DataAccessException
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.util.*

/**
 * Service for managing encrypted secrets. This service provides functionalities to create, retrieve, delete,
 * and clean up secrets while ensuring security through encryption and decryption mechanisms.
 *
 * @property secretRepository Repository for persisting and retrieving secrets.
 * @property encryptionService Service for handling encryption and decryption of secrets.
 * @property config Configuration related to secrets, such as expiration duration.
 */
@Service
class SecretService(
    private val secretRepository: SecretRepository,
    private val encryptionService: EncryptionService,
    private val config: SecretConfig,
) {
    private val logger: Logger = LoggerFactory.getLogger(SecretService::class.java)

    /**
     * Retrieves a secret by its unique identifier, decrypts its value, and marks it as claimed.
     * If the secret is not found, null is returned. If the secret is successfully retrieved,
     * its decrypted value is included in the returned object.
     *
     * @param id The unique identifier of the secret to retrieve, represented as a string.
     * @return A [Secret] object with decrypted value if the secret exists, or null if no secret is found.
     * @throws org.jooq.exception.DataAccessException if database operations fail
     */
    @Transactional
    fun retrieveSecret(id: UUID): Secret? {

        val secret = secretRepository.getById(id) ?: return null

        // If the secret is already claimed, it cannot be claimed again. The secret is
        // returned as is, and the controller will handle returning the appropriate
        // HTTP response to the consumer. Decryption is skipped and we don't attempt to
        // claim the secret as that would result in an exception.
        if (secret.claimed) {
            return secret
        }

        val decryptedValue = encryptionService.decrypt(secret.secret, secret.nonce)

        try {
            secret.claim()
            secretRepository.save(secret)
        } catch (e: IllegalStateException) {
            logger.error("Secret has already been claimed.", e)
            throw e
        } catch (e: DataAccessException) {
            logger.error("Failed to mark secret as claimed in database", e)
            throw e
        }

        return secret.copy(secret = decryptedValue, claimed = false)
    }

    /**
     * Creates a secret by encrypting the provided plaintext value and generating a data structure
     * that includes metadata such as an ID and validity duration. The encrypted secret is persisted for further retrieval or operations.
     *
     * @param secret The plaintext secret to be encrypted and stored.
     * @return An empty string, or a future implementation-defined value.
     * @throws org.jooq.exception.DataAccessException if database operations fail
     */
    @Transactional
    @NewSpan(name = "secret.create")
    fun createSecret(secret: String): Secret {
        val (encrypted, iv) = encryptionService.encrypt(secret)

        val s = Secret(
            id = UUID.randomUUID(),
            secret = encrypted,
            nonce = iv,
            expiresAt = Instant.now().plus(config.expiration),
            claimed = false,
            createdAt = Instant.now()
        )

        secretRepository.save(s)
        return s
    }

    /**
     * Deletes the secret with the provided ID.
     *
     * This method removes the specified secret from the repository. If no secret with the given
     * ID exists, the operation will have no effect.
     *
     * @param id The ID of the secret to be deleted, represented as a string.
     * @throws org.jooq.exception.DataAccessException if database operations fail
     */
    fun deleteSecret(id: UUID) {
        secretRepository.delete(id)
    }

    /**
     * Deletes expired or already claimed secrets from the repository.
     *
     * This operation ensures that secrets that are no longer valid (either because they
     * have expired or have already been claimed) are removed, freeing up storage and
     * maintaining data integrity.
     *
     * @return The number of secrets successfully deleted from the repository.
     * @throws org.jooq.exception.DataAccessException if a database operation fails.
     */
    fun deleteExpiredAndClaimed(): Int {
        return secretRepository.cleanup()
    }
}