package com.github.jkratz55.navajo.secrets

import com.fasterxml.jackson.annotation.JsonProperty
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import org.hibernate.validator.constraints.UUID
import java.net.URI
import java.time.Instant

/**
 * Represents a request to create a secret within the system. This request contains
 * the plaintext secret that will be encrypted and stored securely.
 *
 * The secret provided must meet the following constraints:
 * - It must not be blank or null.
 * - Its length must not exceed 4096 characters.
 *
 * This request is typically used as input to services or controllers responsible
 * for handling secret creation processes.
 *
 * @property secret The plaintext secret to be securely stored.
 */
data class CreateSecretRequest(
    @param:JsonProperty("secret")
    @field:NotBlank(message = "Secret cannot be empty")
    @field:Size(max = 4096, message = "Secret length cannot exceed 4096 characters")
    val secret: String = ""
)

/**
 * Represents the response returned when a secret is successfully created.
 * This includes metadata about the secret, such as its expiration timestamp and
 * a URI link to retrieve the secret.
 *
 * @property expiresAt The timestamp indicating when the secret will expire.
 * @property link The URI link to retrieve the created secret.
 */
data class CreateSecretResponse(
    @param:JsonProperty("expiresAt") val expiresAt: Instant,
    @param:JsonProperty("link") val link: URI
)

/**
 * Represents the response payload for a retrieved secret.
 *
 * This data class encapsulates the decrypted value of a secret that has been
 * successfully retrieved. The secret value is provided as a plain text string.
 *
 * @property secret The decrypted value of the secret.
 */
data class RetrieveSecretResponse(
    @param:JsonProperty("secret") val secret: String
)
