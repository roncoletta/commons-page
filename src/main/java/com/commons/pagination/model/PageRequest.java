package com.commons.pagination.model;

import com.commons.pagination.exception.InvalidPageException;
import com.commons.pagination.exception.InvalidSizeException;
import com.commons.pagination.sort.SortField;
import io.quarkus.panache.common.Page;
import io.quarkus.panache.common.Sort;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Encapsulation of pagination request parameters.
 *
 * <p>This record represents all parameters needed for a pagination request,
 * including page number, page size, and sort criteria. It provides conversion
 * methods to Panache-specific types for seamless integration with Hibernate
 * Reactive Panache.</p>
 *
 * <p><b>Defaults:</b></p>
 * <ul>
 *   <li>Default page: 0 (first page)</li>
 *   <li>Default size: 20</li>
 *   <li>Maximum size: 100</li>
 *   <li>Default sort: empty (no sorting)</li>
 * </ul>
 *
 * <p><b>Thread Safety:</b> This record is immutable and thread-safe.</p>
 *
 * <p><b>Usage Example:</b></p>
 * <pre>{@code
 * PageRequest request = PageRequest.of(0, 20, List.of(
 *     SortField.of("name", SortDirection.ASC),
 *     SortField.of("price", SortDirection.DESC)
 * ));
 *
 * Page panachePage = request.toPanachePage();
 * Sort panacheSort = request.toPanacheSort();
 * }</pre>
 *
 * @param page the page number (zero-based, must be >= 0)
 * @param size the page size (must be between 1 and MAX_SIZE)
 * @param sort the list of sort fields (may be empty but not null)
 *
 * @author Commons Pagination Library
 * @version 1.0.0
 */
public record PageRequest(
    @Min(0) int page,
    @Min(1) @Max(100) int size,
    List<SortField> sort
) {

    /**
     * Default page number (zero-based).
     */
    public static final int DEFAULT_PAGE = 0;

    /**
     * Default page size.
     */
    public static final int DEFAULT_SIZE = 20;

    /**
     * Maximum allowed page size.
     */
    public static final int MAX_SIZE = 100;

    /**
     * Minimum allowed page size.
     */
    public static final int MIN_SIZE = 1;

    /**
     * Compact constructor with validation.
     */
    public PageRequest {
        if (page < 0) {
            throw InvalidPageException.negative(page);
        }
        if (size < MIN_SIZE) {
            throw InvalidSizeException.tooSmall(size);
        }
        if (size > MAX_SIZE) {
            throw InvalidSizeException.tooLarge(size, MAX_SIZE);
        }

        // Ensure sort is never null
        sort = sort == null ? Collections.emptyList() : List.copyOf(sort);
    }

    /**
     * Creates a PageRequest with specified parameters.
     *
     * @param page the page number (zero-based)
     * @param size the page size
     * @param sort the list of sort fields (may be null or empty)
     * @return a new PageRequest instance
     */
    public static PageRequest of(int page, int size, List<SortField> sort) {
        return new PageRequest(page, size, sort);
    }

    /**
     * Creates a PageRequest with specified page and size, no sorting.
     *
     * @param page the page number (zero-based)
     * @param size the page size
     * @return a new PageRequest instance
     */
    public static PageRequest of(int page, int size) {
        return new PageRequest(page, size, Collections.emptyList());
    }

    /**
     * Creates a PageRequest with default values.
     *
     * @return a new PageRequest with default page (0) and size (20)
     */
    public static PageRequest ofDefault() {
        return new PageRequest(DEFAULT_PAGE, DEFAULT_SIZE, Collections.emptyList());
    }

    /**
     * Creates a builder for constructing PageRequest instances.
     *
     * @return a new Builder instance
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Converts this PageRequest to a Panache Page object.
     *
     * <p>The Panache Page is used for query pagination with PanacheQuery.</p>
     *
     * @return a Panache Page instance
     */
    public Page toPanachePage() {
        return Page.of(page, size);
    }

    /**
     * Converts this PageRequest to a Panache Sort object.
     *
     * <p>Returns null if no sort fields are specified.</p>
     *
     * @return a Panache Sort instance, or null if no sorting
     */
    public Sort toPanacheSort() {
        if (sort == null || sort.isEmpty()) {
            return null;
        }

        Sort panacheSort = null;

        for (SortField sortField : sort) {
            Sort.Direction direction = sortField.getDirection().toPanache();
            String field = sortField.getField();

            if (panacheSort == null) {
                panacheSort = Sort.by(field, direction);
            } else {
                panacheSort = panacheSort.and(field, direction);
            }
        }

        return panacheSort;
    }

    /**
     * Checks if this request has any sort criteria.
     *
     * @return true if sort fields are specified, false otherwise
     */
    public boolean hasSorting() {
        return sort != null && !sort.isEmpty();
    }

    /**
     * Creates a new PageRequest for the next page.
     *
     * @return a new PageRequest for the next page
     */
    public PageRequest next() {
        return new PageRequest(page + 1, size, sort);
    }

    /**
     * Creates a new PageRequest for the previous page.
     *
     * @return a new PageRequest for the previous page
     * @throws InvalidPageException if already on the first page
     */
    public PageRequest previous() {
        if (page == 0) {
            throw InvalidPageException.negative(page - 1);
        }
        return new PageRequest(page - 1, size, sort);
    }

    /**
     * Creates a new PageRequest for the first page.
     *
     * @return a new PageRequest for the first page
     */
    public PageRequest first() {
        return new PageRequest(0, size, sort);
    }

    /**
     * Builder for constructing PageRequest instances.
     */
    public static final class Builder {
        private int page = DEFAULT_PAGE;
        private int size = DEFAULT_SIZE;
        private List<SortField> sort = Collections.emptyList();

        private Builder() {
        }

        public Builder page(int page) {
            this.page = page;
            return this;
        }

        public Builder size(int size) {
            this.size = size;
            return this;
        }

        public Builder sort(List<SortField> sort) {
            this.sort = sort;
            return this;
        }

        public Builder addSort(SortField sortField) {
            Objects.requireNonNull(sortField, "Sort field cannot be null");
            if (this.sort.isEmpty()) {
                this.sort = List.of(sortField);
            } else {
                var newSort = new java.util.ArrayList<>(this.sort);
                newSort.add(sortField);
                this.sort = newSort;
            }
            return this;
        }

        public PageRequest build() {
            return new PageRequest(page, size, sort);
        }
    }
}
