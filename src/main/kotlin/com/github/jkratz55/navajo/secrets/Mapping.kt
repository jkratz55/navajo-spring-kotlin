package com.github.jkratz55.navajo.secrets

import com.github.jkratz55.navajo.generated.tables.references.SECRETS
import org.jooq.Record
import java.time.OffsetDateTime
import java.util.*

/**
 * Maps a database record to a [Secret], extracting necessary values and converting them
 * to their respective types for use in the application.
 *
 * @return A [Secret] object containing the mapped values from the database record.
 * @throws org.jooq.exception.DataTypeException if any of the column values cannot be
 * converted to their expected types
 * @throws IllegalArgumentException if required columns are missing or null
 */
internal fun Record.toSecret(): Secret {
    return Secret(
        id = get(SECRETS.ID, UUID::class.java),
        secret = String(get(SECRETS.SECRET, ByteArray::class.java)),
        expiresAt = get(SECRETS.EXPIRES_AT, OffsetDateTime::class.java).toInstant(),
        nonce = String(get(SECRETS.NONCE, ByteArray::class.java)),
        claimed = get(SECRETS.CLAIMED, Boolean::class.java),
        createdAt = get(SECRETS.CREATED_AT, OffsetDateTime::class.java).toInstant()
    )
}