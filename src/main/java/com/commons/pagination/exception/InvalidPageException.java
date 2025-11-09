package com.commons.pagination.exception;

import java.util.Map;

/**
 * Exception thrown when an invalid page number is requested.
 *
 * <p>This exception is thrown when:</p>
 * <ul>
 *   <li>Page number is negative (less than 0)</li>
 *   <li>Page number exceeds the maximum available pages</li>
 * </ul>
 *
 * <p><b>HTTP Status:</b> 400 Bad Request</p>
 *
 * <p><b>Error Code:</b> INVALID_PAGE</p>
 *
 * <p><b>Usage Example:</b></p>
 * <pre>{@code
 * if (page < 0) {
 *     throw new InvalidPageException(page, "Page number must be >= 0");
 * }
 * }</pre>
 *
 * @author Commons Pagination Library
 * @version 1.0.0
 */
public final class InvalidPageException extends PaginationException {

    private static final String ERROR_CODE = "INVALID_PAGE";
    private static final int HTTP_STATUS = 400; // Bad Request

    /**
     * Constructs a new InvalidPageException.
     *
     * @param page the invalid page number
     * @param message the error message
     */
    public InvalidPageException(int page, String message) {
        super(
            message,
            ERROR_CODE,
            HTTP_STATUS,
            null,
            Map.of(
                "requestedPage", page,
                "constraint", "Page must be >= 0"
            )
        );
    }

    /**
     * Constructs a new InvalidPageException for out-of-bounds pages.
     *
     * @param page the invalid page number
     * @param totalPages the total number of available pages
     */
    public InvalidPageException(int page, int totalPages) {
        super(
            String.format("Page %d is out of bounds. Valid range: 0 to %d", page, totalPages - 1),
            ERROR_CODE,
            HTTP_STATUS,
            null,
            Map.of(
                "requestedPage", page,
                "totalPages", totalPages,
                "validRange", String.format("0 to %d", totalPages - 1)
            )
        );
    }

    /**
     * Creates an exception for negative page numbers.
     *
     * @param page the negative page number
     * @return a new InvalidPageException
     */
    public static InvalidPageException negative(int page) {
        return new InvalidPageException(
            page,
            "Page number cannot be negative: " + page
        );
    }

    /**
     * Creates an exception for page numbers that exceed the total.
     *
     * @param page the requested page number
     * @param totalPages the total number of pages
     * @return a new InvalidPageException
     */
    public static InvalidPageException outOfBounds(int page, int totalPages) {
        return new InvalidPageException(page, totalPages);
    }
}
