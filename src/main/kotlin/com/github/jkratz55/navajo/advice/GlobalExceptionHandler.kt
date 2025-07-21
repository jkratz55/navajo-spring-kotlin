package com.github.jkratz55.navajo.advice

import io.micrometer.tracing.Tracer
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.http.*
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.context.request.RequestContextHolder
import org.springframework.web.context.request.ServletRequestAttributes
import org.springframework.web.context.request.WebRequest
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler
import java.net.URI

/**
 * GlobalExceptionHandler is responsible for handling exceptions that are not caught and handled by
 * a controller or a lower layer. GlobalExceptionHandler extends and overrides Spring's
 * ResponseEntityExceptionHandler to add additional standard properties to the error response and
 * customize some of the default Spring behavior.
 *
 * @param tracer Tracer managed by Spring used to fetch the trace id
 */
@ControllerAdvice
class GlobalExceptionHandler(
    private val tracer: Tracer
): ResponseEntityExceptionHandler() {

    private val log: Logger = LoggerFactory.getLogger(GlobalExceptionHandler::class.java)

    /**
     * Handles exceptions of type MethodArgumentNotValidException, typically thrown when validation
     * on an argument annotated with @Valid fails. Constructs a detailed problem response including
     * validation error messages.
     *
     * @param ex The MethodArgumentNotValidException that encapsulates validation errors.
     * @param headers The HttpHeaders associated with the request.
     * @param status The HttpStatusCode reflecting the error status.
     * @param request The WebRequest that triggered the exception.
     * @return A ResponseEntity containing the problem details with the validation errors.
     */
    override fun handleMethodArgumentNotValid(
        ex: MethodArgumentNotValidException,
        headers: HttpHeaders,
        status: HttpStatusCode,
        request: WebRequest
    ): ResponseEntity<in Any>? {
        log.warn("Request validation failed", ex)

        val problem = createProblemDetail(
            status = HttpStatus.BAD_REQUEST,
            detail = "Request validation failed",
            title = "Bad Request"
        )

        val errors = ex.bindingResult.fieldErrors.associate {
            it.field to (it.defaultMessage ?: "Invalid value")
        }
        problem.setProperty("errors", errors)

        return ResponseEntity.badRequest().body(problem)
    }

    override fun createProblemDetail(
        ex: Exception,
        status: HttpStatusCode,
        defaultDetail: String,
        detailMessageCode: String?,
        detailMessageArguments: Array<out Any?>?,
        request: WebRequest
    ): ProblemDetail {
        val problem = super.createProblemDetail(ex, status, defaultDetail, detailMessageCode, detailMessageArguments, request)
        tracer.currentSpan()?.context()?.traceId()?.let { traceId ->
            problem.setProperty("traceId", traceId)
        }
        return problem
    }

    override fun createResponseEntity(
        body: Any?,
        headers: HttpHeaders,
        statusCode: HttpStatusCode,
        request: WebRequest
    ): ResponseEntity<in Any> {
        if (body is ProblemDetail) {
            tracer.currentSpan()?.context()?.traceId()?.let { traceId ->
                body.setProperty("traceId", traceId)
            }
            getRequestId()?.let { requestId ->
                body.setProperty("requestId", requestId)
            }
        }
        return super.createResponseEntity(body, headers, statusCode, request)
    }

    private fun createProblemDetail(
        status: HttpStatus,
        detail: String,
        type: String? = null,
        title: String? = null
    ): ProblemDetail {
        val problemDetail = ProblemDetail.forStatusAndDetail(status, detail)

        problemDetail.type = URI.create(type ?: "about:blank")
        problemDetail.title = title ?: status.reasonPhrase

        tracer.currentSpan()?.context()?.traceId()?.let { traceId ->
            problemDetail.setProperty("traceId", traceId)
        }

        getRequestId()?.let { requestId ->
            problemDetail.setProperty("requestId", requestId)
        }

        return problemDetail
    }

    private fun getRequestId(): String? {
        return try {
            val requestAttributes = RequestContextHolder.getRequestAttributes() as? ServletRequestAttributes
            requestAttributes?.request?.getHeader("X-Request-ID")
        } catch (e: kotlin.Exception) {
            null
        }
    }
}