package com.commons.pagination.exception;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Base exception class for all pagination-related errors.
 *
 * <p>This abstract class serves as the parent for all exceptions thrown
 * by the pagination library. It includes structured error information
 * compatible with RFC 7807 Problem Details for HTTP APIs.</p>
 *
 * <p><b>Error Structure:</b></p>
 * <ul>
 *   <li>errorCode: Machine-readable error identifier (e.g., "INVALID_PAGE")</li>
 *   <li>details: Additional context about the error</li>
 *   <li>httpStatus: Recommended HTTP status code</li>
 * </ul>
 *
 * <p><b>Thread Safety:</b> This class is immutable after construction.</p>
 *
 * @author Commons Pagination Library
 * @version 1.0.0
 */
public abstract class PaginationException extends RuntimeException {

    private final String errorCode;
    private final Map<String, Object> details;
    private final int httpStatus;

    /**
     * Constructs a new PaginationException with the specified parameters.
     *
     * @param message the error message (not null)
     * @param errorCode the machine-readable error code (not null)
     * @param httpStatus the recommended HTTP status code
     * @param cause the cause of this exception (may be null)
     * @param details additional error details (may be null or empty)
     */
    protected PaginationException(
        String message,
        String errorCode,
        int httpStatus,
        Throwable cause,
        Map<String, Object> details
    ) {
        super(Objects.requireNonNull(message, "Message cannot be null"), cause);
        this.errorCode = Objects.requireNonNull(errorCode, "Error code cannot be null");
        this.httpStatus = httpStatus;
        this.details = details == null
            ? Collections.emptyMap()
            : Collections.unmodifiableMap(new HashMap<>(details));
    }

    /**
     * Gets the machine-readable error code.
     *
     * @return the error code (never null)
     */
    public String getErrorCode() {
        return errorCode;
    }

    /**
     * Gets additional error details.
     *
     * @return an unmodifiable map of error details (never null, may be empty)
     */
    public Map<String, Object> getDetails() {
        return details;
    }

    /**
     * Gets the recommended HTTP status code for this error.
     *
     * @return the HTTP status code
     */
    public int getHttpStatus() {
        return httpStatus;
    }

    /**
     * Converts this exception to an RFC 7807 Problem Detail object.
     *
     * @param instance the URI of the request that caused this error
     * @return a ProblemDetail representation of this exception
     */
    public ProblemDetail toProblemDetail(String instance) {
        return ProblemDetail.fromException(this, instance);
    }
}
