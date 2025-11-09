package com.commons.pagination.model;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Metadata information about a paginated result set.
 *
 * <p>This record encapsulates all pagination-related metadata including
 * page numbers, sizes, and boolean flags indicating page position.</p>
 *
 * <p><b>JSON Example:</b></p>
 * <pre>{@code
 * {
 *   "number": 0,
 *   "size": 10,
 *   "totalElements": 156,
 *   "totalPages": 16,
 *   "first": true,
 *   "last": false,
 *   "empty": false,
 *   "numberOfElements": 10
 * }
 * }</pre>
 *
 * <p><b>Thread Safety:</b> This record is immutable and thread-safe.</p>
 *
 * @param number the current page number (zero-based)
 * @param size the page size (number of items per page)
 * @param totalElements the total number of elements in the dataset
 * @param totalPages the total number of pages
 * @param first true if this is the first page
 * @param last true if this is the last page
 * @param empty true if the page has no elements
 * @param numberOfElements the number of elements in the current page
 *
 * @author Commons Pagination Library
 * @version 1.0.0
 */
public record PageMetadata(
    @JsonProperty("number") int number,
    @JsonProperty("size") int size,
    @JsonProperty("totalElements") long totalElements,
    @JsonProperty("totalPages") int totalPages,
    @JsonProperty("first") boolean first,
    @JsonProperty("last") boolean last,
    @JsonProperty("empty") boolean empty,
    @JsonProperty("numberOfElements") int numberOfElements
) {

    /**
     * Compact constructor with validation.
     */
    public PageMetadata {
        if (number < 0) {
            throw new IllegalArgumentException("Page number cannot be negative: " + number);
        }
        if (size < 1) {
            throw new IllegalArgumentException("Page size must be at least 1: " + size);
        }
        if (totalElements < 0) {
            throw new IllegalArgumentException("Total elements cannot be negative: " + totalElements);
        }
        if (totalPages < 0) {
            throw new IllegalArgumentException("Total pages cannot be negative: " + totalPages);
        }
        if (numberOfElements < 0) {
            throw new IllegalArgumentException("Number of elements cannot be negative: " + numberOfElements);
        }
        if (numberOfElements > size) {
            throw new IllegalArgumentException(
                "Number of elements (" + numberOfElements + ") cannot exceed page size (" + size + ")"
            );
        }
    }

    /**
     * Creates PageMetadata from basic pagination parameters.
     *
     * <p>This method automatically calculates derived fields like totalPages,
     * first, last, empty, and numberOfElements.</p>
     *
     * @param page the current page number (zero-based)
     * @param size the page size
     * @param totalElements the total number of elements
     * @param currentPageElements the number of elements in the current page
     * @return a new PageMetadata instance
     */
    public static PageMetadata of(int page, int size, long totalElements, int currentPageElements) {
        int totalPages = calculateTotalPages(totalElements, size);
        boolean first = page == 0;
        boolean last = page >= totalPages - 1 || totalPages == 0;
        boolean empty = currentPageElements == 0;

        return new PageMetadata(
            page,
            size,
            totalElements,
            totalPages,
            first,
            last,
            empty,
            currentPageElements
        );
    }

    /**
     * Calculates the total number of pages based on total elements and page size.
     *
     * @param totalElements the total number of elements
     * @param size the page size
     * @return the total number of pages
     */
    private static int calculateTotalPages(long totalElements, int size) {
        if (totalElements == 0 || size == 0) {
            return 0;
        }
        return (int) Math.ceil((double) totalElements / size);
    }
}
