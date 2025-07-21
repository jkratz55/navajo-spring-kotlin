package com.github.jkratz55.navajo.config

import org.springframework.boot.context.properties.ConfigurationProperties
import java.time.Duration

@ConfigurationProperties(prefix = "application.secret")
data class SecretConfig(
    val expiration: Duration
)