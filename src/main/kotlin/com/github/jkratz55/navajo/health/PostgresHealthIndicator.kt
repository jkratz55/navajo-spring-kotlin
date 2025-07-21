package com.github.jkratz55.navajo.health

import org.jooq.DSLContext
import org.springframework.boot.actuate.health.Health
import org.springframework.boot.actuate.health.HealthIndicator
import org.springframework.stereotype.Component

@Component("postgresql")
class PostgresHealthIndicator(
    private val dsl: DSLContext
) : HealthIndicator {

    override fun health(): Health {
        return try {
            val result = dsl.selectOne()
                .queryTimeout(5)
                .fetchOne()

            if (result != null) {
                Health.up()
                    .withDetail("database", "PostgreSQL")
                    .withDetail("status", "Available")
                    .build()
            } else {
                Health.down()
                    .withDetail("database", "PostgreSQL")
                    .withDetail("error", "Query returned null result")
                    .build()
            }
        } catch (e: Exception) {
            Health.down()
                .withDetail("database", "PostgreSQL")
                .withDetail("error", e.message ?: "Unknown database error")
                .withDetail("cause", e.cause?.message)
                .build()
        }
    }
}
