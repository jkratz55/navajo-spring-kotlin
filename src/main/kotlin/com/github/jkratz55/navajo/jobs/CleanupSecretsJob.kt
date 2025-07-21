package com.github.jkratz55.navajo.jobs

import com.github.jkratz55.navajo.secrets.SecretService
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import java.time.Instant

/**
 * Represents a scheduled job that periodically cleans up expired and claimed secrets
 * from the database to maintain storage efficiency and system integrity.
 *
 * The job is scheduled to run at fixed intervals and ensures that cleanup operations
 * are handled in a thread-safe manner using distributed locking to avoid concurrent execution.
 *
 * @constructor Creates an instance of this job and requires a [SecretService] for performing
 * the cleanup operations.
 *
 * @param secretService The service responsible for handling secret-related operations,
 * including deletion of expired and claimed secrets.
 */
@Component
class CleanupSecretsJob(private val secretService: SecretService) {

    private val logger: Logger = LoggerFactory.getLogger(CleanupSecretsJob::class.java)

    @Scheduled(cron = "0 */10 * * * ?")
    @SchedulerLock(
        name = "CleanupSecretsJob_execute",
        lockAtMostFor = "9m",
        lockAtLeastFor = "1m"
    )
    fun execute() {
        logger.info("Cleaning up expired and claimed secrets from the database")
        val start = Instant.now()
        val deleted = secretService.deleteExpiredAndClaimed()
        logger.info("Deleted $deleted expired or claimed secrets from the database in ${start.epochSecond - Instant.now().epochSecond} seconds")
    }
}