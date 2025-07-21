package com.github.jkratz55.navajo.secrets

import com.github.jkratz55.navajo.generated.tables.references.SECRETS
import io.micrometer.tracing.annotation.NewSpan
import org.jooq.DSLContext
import org.springframework.stereotype.Repository
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.util.*

/**
 * Repository class for managing and interacting with secrets in the database.
 *
 * This class provides methods for retrieving, saving, deleting, and cleaning up
 * secret records. Secrets are stored in a relational database with fields such as
 * an identifier, an encrypted secret value, expiration timestamps, and other metadata.
 *
 * @constructor Initializes the repository with a provided [DSLContext] instance.
 * This context is used to execute SQL queries and perform database operations.
 */
@Repository
class SecretRepository(private val dsl: DSLContext) {

    /**
     * Retrieves a [Secret] by its unique identifier.
     *
     * @param id The unique identifier of the secret, represented as a string.
     * @return The [Secret] if it exists, otherwise null
     */
    @NewSpan("SecretRepository.getById")
    fun getById(id: UUID): Secret? {
        return dsl.selectFrom(SECRETS)
            .where(SECRETS.ID.eq(id))
            .fetchOne()
            ?.toSecret()
    }

    /**
     * Persists the provided [Secret] into the database.
     *
     * Inserts the record if it doesn't exist, otherwise updates the record.
     *
     * @param secret The [Secret] to be saved or updated.
     * @throws org.jooq.exception.DataAccessException if a database operation fails
     */
    @NewSpan("SecretRepository.save")
    fun save(secret: Secret) {
        dsl.insertInto(SECRETS)
            .set(SECRETS.ID, secret.id)
            .set(SECRETS.SECRET, secret.secret.toByteArray())
            .set(SECRETS.NONCE, secret.nonce.toByteArray())
            .set(SECRETS.EXPIRES_AT, secret.expiresAt.atOffset(ZoneOffset.UTC))
            .set(SECRETS.CLAIMED, secret.claimed)
            .set(SECRETS.CREATED_AT, secret.createdAt.atOffset(ZoneOffset.UTC))
            .onConflict(SECRETS.ID)
            .doUpdate()
            .set(SECRETS.SECRET, secret.secret.toByteArray())
            .set(SECRETS.NONCE, secret.nonce.toByteArray())
            .set(SECRETS.EXPIRES_AT, secret.expiresAt.atOffset(ZoneOffset.UTC))
            .set(SECRETS.CLAIMED, secret.claimed)
            .set(SECRETS.CREATED_AT, secret.createdAt.atOffset(ZoneOffset.UTC))
            .execute()
    }

    /**
     * Deletes the secret with the provided ID.
     *
     * If the ID doesn't exist this operation is a no-op.
     *
     * @param id The ID of the secret to be deleted, represented as a string.
     * @throws org.jooq.exception.DataAccessException if a database operation fails
     */
    @NewSpan("SecretRepository.delete")
    fun delete(id: UUID) {
        dsl.deleteFrom(SECRETS)
            .where(SECRETS.ID.eq(id))
            .execute()
    }

    /**
     * Removes expired or already claimed secrets from the database.
     *
     * @throws org.jooq.exception.DataAccessException if a database operation fails
     */
    fun cleanup(): Int {
        return dsl.deleteFrom(SECRETS)
            .where(SECRETS.EXPIRES_AT.lt(OffsetDateTime.now()))
            .or(SECRETS.CLAIMED.isTrue)
            .execute()
    }
}