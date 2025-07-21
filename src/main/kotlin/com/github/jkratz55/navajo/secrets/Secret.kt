package com.github.jkratz55.navajo.secrets

import java.time.Instant
import java.util.*

/**
 * Represents a secret within the system with metadata and behavior for managing its state.
 *
 * @property id The unique identifier of the secret.
 * @property secret The encrypted value of the secret.
 * @property nonce A random value used during the encryption of the secret.
 * @property expiresAt The timestamp when the secret will expire.
 * @property claimed A flag indicating whether the secret has been claimed.
 * @property createdAt The timestamp when the secret was created.
 */
data class Secret(
    val id: UUID,
    val secret: String,
    val nonce: String,
    val expiresAt: Instant,
    var claimed: Boolean = false,
    val createdAt: Instant = Instant.now()) {

    /**
     * Marks the secret as claimed, ensuring that it cannot be claimed multiple times.
     *
     * This function checks if the `claimed` property of the secret is already set to `true`.
     * If the secret has already been claimed, an `IllegalStateException` is thrown. Otherwise,
     * the secret's `claimed` property is updated to `true`, indicating that it has been claimed.
     *
     * @throws IllegalStateException if the secret has already been claimed.
     */
    fun claim() {
        if (claimed) {
            throw IllegalStateException("Secret has already been claimed.")
        }
        claimed = true
    }

    /**
     * Determines whether the secret is expired based on its expiration timestamp.
     *
     * @return `true` if the current timestamp is after the expiration timestamp of the secret;
     *         otherwise, `false`.
     */
    fun isExpired(): Boolean = expiresAt.isBefore(Instant.now())
}
