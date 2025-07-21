package com.github.jkratz55.navajo.secrets

import io.micrometer.tracing.annotation.NewSpan
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.net.URI
import java.util.UUID

@RestController
@RequestMapping("/secrets", produces = ["application/json"])
class SecretController(private val secretService: SecretService) {

    @GetMapping("/{id}")
    @NewSpan("SecretController.getSecret")
    fun getSecret(@PathVariable("id") id: UUID): ResponseEntity<Any> {
        val secret = secretService.retrieveSecret(id)
        if (secret == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ProblemDetail.forStatusAndDetail(
                    HttpStatus.NOT_FOUND, "Secret not found."))
        }

        if (secret.isExpired()) {
            return ResponseEntity.status(HttpStatus.GONE)
                .body(ProblemDetail.forStatusAndDetail(
                    HttpStatus.GONE, "Secret has expired."))
        }
        if (secret.claimed) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ProblemDetail.forStatusAndDetail(
                    HttpStatus.CONFLICT, "Secret has already been claimed."))
        }

        return ResponseEntity.ok(RetrieveSecretResponse(secret.secret))
    }

    @PostMapping("", consumes = ["application/json"])
    @NewSpan("SecretController.createSecret")
    fun createSecret(@Valid @RequestBody req: CreateSecretRequest): ResponseEntity<Any> {
        val secret = secretService.createSecret(req.secret)
        val link = URI.create("/secrets/${secret.id}")
        return ResponseEntity.created(link)
            .body(CreateSecretResponse(secret.expiresAt, link))
    }

    @DeleteMapping("/{id}")
    @NewSpan("SecretController.deleteSecret")
    fun deleteSecret(@PathVariable("id") id: UUID): ResponseEntity<Unit> {
        secretService.deleteSecret(id)
        return ResponseEntity.noContent().build()
    }
}