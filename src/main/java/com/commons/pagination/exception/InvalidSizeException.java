package com.commons.pagination.exception;

import java.util.Map;

/**
 * Exception thrown when an invalid page size is requested.
 *
 * <p>This exception is thrown when:</p>
 * <ul>
 *   <li>Page size is less than 1</li>
 *   <li>Page size exceeds the configured maximum</li>
 * </ul>
 *
 * <p><b>HTTP Status:</b> 400 Bad Request</p>
 *
 * <p><b>Error Code:</b> INVALID_SIZE</p>
 *
 * <p><b>Usage Example:</b></p>
 * <pre>{@code
 * if (size < 1) {
 *     throw InvalidSizeException.tooSmall(size);
 * }
 * if (size > MAX_SIZE) {
 *     throw InvalidSizeException.tooLarge(size, MAX_SIZE);
 * }
 * }</pre>
 *
 * @author Commons Pagination Library
 * @version 1.0.0
 */
public final class InvalidSizeException extends PaginationException {

    private static final String ERROR_CODE = "INVALID_SIZE";
    private static final int HTTP_STATUS = 400; // Bad Request

    /**
     * Constructs a new InvalidSizeException.
     *
     * @param size the invalid size value
     * @param message the error message
     * @param details additional error details
     */
    private InvalidSizeException(int size, String message, Map<String, Object> details) {
        super(message, ERROR_CODE, HTTP_STATUS, null, details);
    }

    /**
     * Creates an exception for size values that are too small.
     *
     * @param size the invalid size value
     * @return a new InvalidSizeException
     */
    public static InvalidSizeException tooSmall(int size) {
        return new InvalidSizeException(
            size,
            "Page size must be at least 1, got: " + size,
            Map.of(
                "requestedSize", size,
                "minimumSize", 1,
                "constraint", "size >= 1"
            )
        );
    }

    /**
     * Creates an exception for size values that are too large.
     *
     * @param size the invalid size value
     * @param maxSize the maximum allowed size
     * @return a new InvalidSizeException
     */
    public static InvalidSizeException tooLarge(int size, int maxSize) {
        return new InvalidSizeException(
            size,
            String.format("Page size exceeds maximum allowed: %d (max: %d)", size, maxSize),
            Map.of(
                "requestedSize", size,
                "maximumSize", maxSize,
                "constraint", "size <= " + maxSize
            )
        );
    }

    /**
     * Creates an exception for invalid size values (generic).
     *
     * @param size the invalid size value
     * @param minSize the minimum allowed size
     * @param maxSize the maximum allowed size
     * @return a new InvalidSizeException
     */
    public static InvalidSizeException invalid(int size, int minSize, int maxSize) {
        return new InvalidSizeException(
            size,
            String.format("Page size must be between %d and %d, got: %d", minSize, maxSize, size),
            Map.of(
                "requestedSize", size,
                "minimumSize", minSize,
                "maximumSize", maxSize,
                "validRange", String.format("%d to %d", minSize, maxSize)
            )
        );
    }
}
