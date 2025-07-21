package com.github.jkratz55.navajo.middleware

import io.micrometer.tracing.Tracer
import jakarta.servlet.Filter
import jakarta.servlet.FilterChain
import jakarta.servlet.ServletRequest
import jakarta.servlet.ServletResponse
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.stereotype.Component

/**
 * A servlet filter that sets default response headers for HTTP responses.
 *
 * This filter is responsible for adding tracing information and an optional request ID to the HTTP
 * response headers. Specifically:
 * - If a trace ID is available from the tracer's current span, it is added to the response header
 * under the key "X-Trace-ID".
 * - If a request ID is provided in the incoming request's "X-Request-ID" header, it is propagated
 * to the response header.
 *
 * @property tracer The tracer used to retrieve tracing information, such as the trace ID from the current span.
 */
@Component
class DefaultResponseHeaders(private val tracer: Tracer): Filter {
    override fun doFilter(
        request: ServletRequest?,
        response: ServletResponse?,
        chain: FilterChain?
    ) {
        var requestId: String? = null;
        if (request is HttpServletRequest) {
            requestId = request.getHeader("X-Request-ID")
        }

        if (response is HttpServletResponse) {
            tracer.currentSpan()?.context()?.traceId()?.let { traceId ->
                response.setHeader("X-Trace-ID", traceId)
            }
            requestId?.let {
                response.setHeader("X-Request-ID", requestId)
            }
        }

        chain?.doFilter(request, response)
    }
}