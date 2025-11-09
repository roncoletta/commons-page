package com.commons.pagination.util;

import com.commons.pagination.model.PageRequest;
import com.commons.pagination.model.PageResponse;

import java.util.List;
import java.util.Objects;
import java.util.function.Function;

/**
 * Fluent builder utility for constructing PageResponse instances.
 *
 * <p>This builder provides a fluent API for creating paginated responses
 * with automatic metadata and link generation. It simplifies the process
 * of converting entity lists to DTO lists and wrapping them in a PageResponse.</p>
 *
 * <p><b>Features:</b></p>
 * <ul>
 *   <li>Fluent API for readability</li>
 *   <li>Automatic metadata calculation</li>
 *   <li>HATEOAS link generation</li>
 *   <li>Support for entity-to-DTO mapping</li>
 *   <li>Validation of required fields</li>
 * </ul>
 *
 * <p><b>Thread Safety:</b> Builder instances are not thread-safe and should
 * not be shared between threads.</p>
 *
 * <p><b>Usage Example:</b></p>
 * <pre>{@code
 * PageResponse<ProductDTO> response = PageResponseBuilder.<Product, ProductDTO>create()
 *     .entities(productEntities)
 *     .mapper(this::toDTO)
 *     .pageRequest(pageRequest)
 *     .totalElements(totalCount)
 *     .baseUrl(uriInfo.getRequestUri().toString())
 *     .build();
 * }</pre>
 *
 * @param <E> the entity type (source)
 * @param <D> the DTO type (destination)
 *
 * @author Commons Pagination Library
 * @version 1.0.0
 */
public final class PageResponseBuilder<E, D> {

    private List<E> entities;
    private Function<E, D> mapper;
    private PageRequest pageRequest;
    private Long totalElements;
    private String baseUrl;

    /**
     * Private constructor. Use static factory method.
     */
    private PageResponseBuilder() {
    }

    /**
     * Creates a new PageResponseBuilder instance.
     *
     * @param <E> the entity type
     * @param <D> the DTO type
     * @return a new builder instance
     */
    public static <E, D> PageResponseBuilder<E, D> create() {
        return new PageResponseBuilder<>();
    }

    /**
     * Sets the entity list to be converted.
     *
     * @param entities the list of entities (not null)
     * @return this builder for chaining
     */
    public PageResponseBuilder<E, D> entities(List<E> entities) {
        this.entities = entities;
        return this;
    }

    /**
     * Sets the mapper function to convert entities to DTOs.
     *
     * @param mapper the mapping function (not null)
     * @return this builder for chaining
     */
    public PageResponseBuilder<E, D> mapper(Function<E, D> mapper) {
        this.mapper = mapper;
        return this;
    }

    /**
     * Sets the page request that was used to fetch the data.
     *
     * @param pageRequest the page request (not null)
     * @return this builder for chaining
     */
    public PageResponseBuilder<E, D> pageRequest(PageRequest pageRequest) {
        this.pageRequest = pageRequest;
        return this;
    }

    /**
     * Sets the total number of elements in the dataset.
     *
     * @param totalElements the total element count (>= 0)
     * @return this builder for chaining
     */
    public PageResponseBuilder<E, D> totalElements(long totalElements) {
        this.totalElements = totalElements;
        return this;
    }

    /**
     * Sets the base URL for HATEOAS link generation.
     *
     * @param baseUrl the base URL (not null)
     * @return this builder for chaining
     */
    public PageResponseBuilder<E, D> baseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
        return this;
    }

    /**
     * Builds the PageResponse with validation.
     *
     * <p>This method:</p>
     * <ul>
     *   <li>Validates that all required fields are set</li>
     *   <li>Applies the mapper function to convert entities to DTOs</li>
     *   <li>Generates metadata and HATEOAS links</li>
     *   <li>Returns an immutable PageResponse</li>
     * </ul>
     *
     * @return a new PageResponse instance
     * @throws NullPointerException if any required field is null
     * @throws IllegalArgumentException if totalElements is negative
     */
    public PageResponse<D> build() {
        Objects.requireNonNull(entities, "Entities cannot be null");
        Objects.requireNonNull(mapper, "Mapper function cannot be null");
        Objects.requireNonNull(pageRequest, "PageRequest cannot be null");
        Objects.requireNonNull(totalElements, "Total elements cannot be null");
        Objects.requireNonNull(baseUrl, "Base URL cannot be null");

        if (totalElements < 0) {
            throw new IllegalArgumentException("Total elements cannot be negative: " + totalElements);
        }

        // Map entities to DTOs
        List<D> content = entities.stream()
            .map(mapper)
            .toList();

        // Build and return PageResponse
        return PageResponse.of(
            content,
            pageRequest.page(),
            pageRequest.size(),
            totalElements,
            baseUrl,
            pageRequest
        );
    }

    /**
     * Builds the PageResponse from a pre-mapped DTO list.
     *
     * <p>Use this method when you've already converted entities to DTOs
     * and just need to wrap them in a PageResponse.</p>
     *
     * @param dtos the list of DTOs (not null)
     * @param pageRequest the page request (not null)
     * @param totalElements the total element count (>= 0)
     * @param baseUrl the base URL (not null)
     * @param <D> the DTO type
     * @return a new PageResponse instance
     */
    public static <D> PageResponse<D> buildFrom(
        List<D> dtos,
        PageRequest pageRequest,
        long totalElements,
        String baseUrl
    ) {
        Objects.requireNonNull(dtos, "DTOs cannot be null");
        Objects.requireNonNull(pageRequest, "PageRequest cannot be null");
        Objects.requireNonNull(baseUrl, "Base URL cannot be null");

        return PageResponse.of(
            dtos,
            pageRequest.page(),
            pageRequest.size(),
            totalElements,
            baseUrl,
            pageRequest
        );
    }
}
