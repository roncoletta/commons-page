package com.commons.pagination.handler;

import com.commons.pagination.exception.PaginationException;
import com.commons.pagination.exception.ProblemDetail;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.jboss.logging.Logger;

/**
 * Global exception handler for pagination-related exceptions.
 *
 * <p>This JAX-RS ExceptionMapper automatically converts PaginationException
 * instances into RFC 7807 Problem Detail HTTP responses. It is registered
 * as a CDI bean and automatically discovered by Quarkus.</p>
 *
 * <p><b>Features:</b></p>
 * <ul>
 *   <li>Converts PaginationException to RFC 7807 Problem Details</li>
 *   <li>Sets appropriate HTTP status codes</li>
 *   <li>Sets Content-Type to application/problem+json</li>
 *   <li>Logs errors for monitoring and debugging</li>
 *   <li>Includes request URI in problem detail</li>
 * </ul>
 *
 * <p><b>Thread Safety:</b> This class is thread-safe and managed by CDI.</p>
 *
 * <p><b>Example Response:</b></p>
 * <pre>{@code
 * HTTP/1.1 400 Bad Request
 * Content-Type: application/problem+json
 *
 * {
 *   "type": "https://commons.pagination/problems/invalid-page",
 *   "title": "Invalid Page",
 *   "status": 400,
 *   "detail": "Page number cannot be negative: -1",
 *   "instance": "/api/v1/products?page=-1&size=10",
 *   "requestedPage": -1,
 *   "constraint": "Page must be >= 0"
 * }
 * }</pre>
 *
 * @author Commons Pagination Library
 * @version 1.0.0
 */
@Provider
public class GlobalPaginationExceptionHandler implements ExceptionMapper<PaginationException> {

    private static final Logger LOG = Logger.getLogger(GlobalPaginationExceptionHandler.class);

    /**
     * Media type for RFC 7807 Problem Details.
     */
    private static final String PROBLEM_JSON = "application/problem+json";

    @Context
    UriInfo uriInfo;

    /**
     * Converts a PaginationException to an HTTP Response with RFC 7807 Problem Detail.
     *
     * @param exception the pagination exception to handle
     * @return an HTTP Response with appropriate status and Problem Detail body
     */
    @Override
    public Response toResponse(PaginationException exception) {
        // Get the request URI for the instance field
        String instance = uriInfo != null
            ? uriInfo.getRequestUri().toString()
            : null;

        // Convert exception to Problem Detail
        ProblemDetail problemDetail = exception.toProblemDetail(instance);

        // Log the error
        logException(exception, problemDetail);

        // Build HTTP response
        return Response
            .status(exception.getHttpStatus())
            .entity(problemDetail)
            .type(PROBLEM_JSON)
            .build();
    }

    /**
     * Logs the exception with appropriate level based on HTTP status.
     *
     * <p>Client errors (4xx) are logged as warnings, server errors (5xx)
     * as errors, and others as info.</p>
     *
     * @param exception the exception that occurred
     * @param problemDetail the problem detail representation
     */
    private void logException(PaginationException exception, ProblemDetail problemDetail) {
        int status = exception.getHttpStatus();
        String message = String.format(
            "Pagination error [%s]: %s (status: %d, instance: %s)",
            exception.getErrorCode(),
            exception.getMessage(),
            status,
            problemDetail.getInstance()
        );

        if (status >= 500) {
            // Server errors - log as ERROR with stack trace
            LOG.error(message, exception);
        } else if (status >= 400) {
            // Client errors - log as WARN without stack trace
            LOG.warnf("%s - Details: %s", message, exception.getDetails());
        } else {
            // Other - log as INFO
            LOG.info(message);
        }
    }
}
