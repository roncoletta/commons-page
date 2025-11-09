package com.commons.pagination.exception;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Exception thrown when an invalid sort parameter is provided.
 *
 * <p>This exception is thrown when:</p>
 * <ul>
 *   <li>Sort field name is not in the allowed whitelist</li>
 *   <li>Sort parameter format is invalid</li>
 *   <li>Sort direction is not recognized</li>
 * </ul>
 *
 * <p><b>HTTP Status:</b> 400 Bad Request</p>
 *
 * <p><b>Error Code:</b> INVALID_SORT</p>
 *
 * <p><b>Usage Example:</b></p>
 * <pre>{@code
 * if (!allowedFields.contains(field)) {
 *     throw new InvalidSortException("Invalid field: " + field, field);
 * }
 * }</pre>
 *
 * @author Commons Pagination Library
 * @version 1.0.0
 */
public final class InvalidSortException extends PaginationException {

    private static final String ERROR_CODE = "INVALID_SORT";
    private static final int HTTP_STATUS = 400; // Bad Request

    /**
     * Constructs a new InvalidSortException.
     *
     * @param message the error message
     * @param invalidField the invalid sort field
     */
    public InvalidSortException(String message, String invalidField) {
        super(
            message,
            ERROR_CODE,
            HTTP_STATUS,
            null,
            Map.of("invalidField", invalidField)
        );
    }

    /**
     * Constructs a new InvalidSortException with a cause.
     *
     * @param message the error message
     * @param cause the underlying cause
     * @param invalidField the invalid sort field
     */
    public InvalidSortException(String message, Throwable cause, String invalidField) {
        super(
            message,
            ERROR_CODE,
            HTTP_STATUS,
            cause,
            Map.of("invalidField", invalidField)
        );
    }

    /**
     * Creates an exception with valid field suggestions.
     *
     * @param message the error message
     * @param invalidField the invalid sort field
     * @param validFields the set of valid fields
     * @return a new InvalidSortException with valid field information
     */
    public static InvalidSortException withValidFields(
        String message,
        String invalidField,
        Set<String> validFields
    ) {
        Map<String, Object> details = new HashMap<>();
        details.put("invalidField", invalidField);
        details.put("validFields", validFields);

        return new InvalidSortException(
            message + ". Valid fields: " + validFields,
            ERROR_CODE,
            HTTP_STATUS,
            null,
            details
        );
    }

    /**
     * Private constructor for custom details.
     */
    private InvalidSortException(
        String message,
        String errorCode,
        int httpStatus,
        Throwable cause,
        Map<String, Object> details
    ) {
        super(message, errorCode, httpStatus, cause, details);
    }
}
