package com.github.jkratz55.navajo.config

import io.opentelemetry.api.common.Attributes
import io.opentelemetry.sdk.resources.Resource
import org.springframework.boot.info.BuildProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class OpenTelemetryConfig(private val buildProperties: BuildProperties) {

    /**
     * Creates and returns an OpenTelemetry Resource with additional custom attributes.
     * This includes service-related metadata
     *
     * The custom attributes are merged with the default OpenTelemetry Resource to
     * provide a more comprehensive representation of the service. Since this is creating
     * a resource bean, it will replace the default Spring Boot one.
     *
     * @return a Resource instance containing both default attributes and additional custom attributes.
     */
    @Bean
    fun otelResource(): Resource {

        // Additional properties not part of the default Resource
        val attributes = Attributes.builder()
            .put("service.name", buildProperties.name ?: "unknown")
            .put("service.version", buildProperties.version ?: "unknown")
            .put("service.namespace", System.getenv("NAMESPACE") ?: "unknown")
            .put("deployment.environment", System.getenv("DEPLOY_ENV") ?: "unknown")
            .put("region", System.getenv("DEPLOY_REGION") ?: "unknown")
            .build()

        val defaultResource = Resource.getDefault()

        return defaultResource.merge(Resource.create(attributes))
    }

}