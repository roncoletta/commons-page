package com.commons.pagination.exception;

import java.util.Map;

/**
 * Exception thrown when a requested page does not exist.
 *
 * <p>This exception is typically thrown when requesting a page number
 * that is beyond the total available pages in a dataset.</p>
 *
 * <p><b>HTTP Status:</b> 404 Not Found</p>
 *
 * <p><b>Error Code:</b> PAGE_NOT_FOUND</p>
 *
 * <p><b>Usage Example:</b></p>
 * <pre>{@code
 * if (page >= totalPages && totalPages > 0) {
 *     throw new PageNotFoundException(page, totalPages);
 * }
 * }</pre>
 *
 * @author Commons Pagination Library
 * @version 1.0.0
 */
public final class PageNotFoundException extends PaginationException {

    private static final String ERROR_CODE = "PAGE_NOT_FOUND";
    private static final int HTTP_STATUS = 404; // Not Found

    /**
     * Constructs a new PageNotFoundException.
     *
     * @param requestedPage the page number that was requested
     * @param totalPages the total number of available pages
     */
    public PageNotFoundException(int requestedPage, int totalPages) {
        super(
            String.format(
                "Page %d not found. Total pages: %d (valid range: 0 to %d)",
                requestedPage,
                totalPages,
                Math.max(0, totalPages - 1)
            ),
            ERROR_CODE,
            HTTP_STATUS,
            null,
            Map.of(
                "requestedPage", requestedPage,
                "totalPages", totalPages,
                "validRange", String.format("0 to %d", Math.max(0, totalPages - 1))
            )
        );
    }

    /**
     * Constructs a new PageNotFoundException with a custom message.
     *
     * @param requestedPage the page number that was requested
     * @param totalPages the total number of available pages
     * @param message custom error message
     */
    public PageNotFoundException(int requestedPage, int totalPages, String message) {
        super(
            message,
            ERROR_CODE,
            HTTP_STATUS,
            null,
            Map.of(
                "requestedPage", requestedPage,
                "totalPages", totalPages
            )
        );
    }
}
