package com.commons.pagination.util;

import com.commons.pagination.model.PageRequest;
import com.commons.pagination.sort.SortField;
import com.commons.pagination.sort.SortParser;
import com.commons.pagination.sort.SortValidator;

import java.util.List;
import java.util.Objects;

/**
 * Utility class for parsing HTTP query parameters into PageRequest objects.
 *
 * <p>This parser handles query parameters commonly used in REST APIs for
 * pagination and applies validation, defaults, and constraints.</p>
 *
 * <p><b>Features:</b></p>
 * <ul>
 *   <li>Applies default values for missing parameters</li>
 *   <li>Enforces size limits (MAX_SIZE)</li>
 *   <li>Parses and validates sort parameters</li>
 *   <li>Validates sort fields against allowed whitelist</li>
 *   <li>Handles null and invalid inputs gracefully</li>
 * </ul>
 *
 * <p><b>Thread Safety:</b> This class is stateless and thread-safe.</p>
 *
 * <p><b>Usage Example:</b></p>
 * <pre>{@code
 * // In a JAX-RS Resource
 * @GET
 * public Uni<PageResponse<ProductDTO>> list(
 *     @QueryParam("page") Integer page,
 *     @QueryParam("size") Integer size,
 *     @QueryParam("sort") String sort
 * ) {
 *     SortValidator validator = new WhitelistSortValidator(Set.of("name", "price"));
 *     PageRequest pageRequest = PageRequestParser.from(page, size, sort, validator);
 *     // Use pageRequest...
 * }
 * }</pre>
 *
 * @author Commons Pagination Library
 * @version 1.0.0
 */
public final class PageRequestParser {

    /**
     * Private constructor to prevent instantiation.
     */
    private PageRequestParser() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    /**
     * Parses query parameters into a PageRequest with validation.
     *
     * <p>This method:</p>
     * <ul>
     *   <li>Uses DEFAULT_PAGE (0) if page is null or negative</li>
     *   <li>Uses DEFAULT_SIZE (20) if size is null or invalid</li>
     *   <li>Enforces MAX_SIZE limit</li>
     *   <li>Parses and validates sort parameter</li>
     * </ul>
     *
     * @param page the page number (may be null)
     * @param size the page size (may be null)
     * @param sort the sort parameter string (may be null)
     * @param validator the validator for sort fields (not null)
     * @return a validated PageRequest instance
     * @throws com.commons.pagination.exception.InvalidSortException if sort field is invalid
     */
    public static PageRequest from(Integer page, Integer size, String sort, SortValidator validator) {
        Objects.requireNonNull(validator, "SortValidator cannot be null");

        // Apply defaults and constraints
        int safePage = normalizePage(page);
        int safeSize = normalizeSize(size);

        // Parse and validate sort
        List<SortField> sortFields = parseSortWithValidation(sort, validator);

        return PageRequest.of(safePage, safeSize, sortFields);
    }

    /**
     * Parses query parameters into a PageRequest without sort validation.
     *
     * <p>Use this method when you don't need to restrict sortable fields.</p>
     *
     * @param page the page number (may be null)
     * @param size the page size (may be null)
     * @param sort the sort parameter string (may be null)
     * @return a PageRequest instance
     */
    public static PageRequest from(Integer page, Integer size, String sort) {
        int safePage = normalizePage(page);
        int safeSize = normalizeSize(size);
        List<SortField> sortFields = SortParser.parse(sort);

        return PageRequest.of(safePage, safeSize, sortFields);
    }

    /**
     * Parses query parameters into a PageRequest without sorting.
     *
     * @param page the page number (may be null)
     * @param size the page size (may be null)
     * @return a PageRequest instance
     */
    public static PageRequest from(Integer page, Integer size) {
        int safePage = normalizePage(page);
        int safeSize = normalizeSize(size);

        return PageRequest.of(safePage, safeSize);
    }

    /**
     * Creates a PageRequest with all default values.
     *
     * @return a default PageRequest (page=0, size=20, no sort)
     */
    public static PageRequest defaults() {
        return PageRequest.ofDefault();
    }

    /**
     * Normalizes the page number, applying defaults and constraints.
     *
     * @param page the page number (may be null)
     * @return a valid page number (>= 0)
     */
    private static int normalizePage(Integer page) {
        if (page == null || page < 0) {
            return PageRequest.DEFAULT_PAGE;
        }
        return page;
    }

    /**
     * Normalizes the page size, applying defaults and constraints.
     *
     * @param size the page size (may be null)
     * @return a valid page size (between MIN_SIZE and MAX_SIZE)
     */
    private static int normalizeSize(Integer size) {
        if (size == null || size < PageRequest.MIN_SIZE) {
            return PageRequest.DEFAULT_SIZE;
        }
        if (size > PageRequest.MAX_SIZE) {
            return PageRequest.MAX_SIZE;
        }
        return size;
    }

    /**
     * Parses and validates the sort parameter.
     *
     * @param sort the sort parameter string (may be null)
     * @param validator the validator for sort fields
     * @return a list of validated SortField objects
     * @throws com.commons.pagination.exception.InvalidSortException if validation fails
     */
    private static List<SortField> parseSortWithValidation(String sort, SortValidator validator) {
        if (sort == null || sort.isBlank()) {
            return List.of();
        }

        return SortParser.parseAndValidate(sort, validator);
    }
}
