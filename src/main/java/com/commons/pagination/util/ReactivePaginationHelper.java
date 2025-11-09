package com.commons.pagination.util;

import com.commons.pagination.model.PageRequest;
import com.commons.pagination.model.PageResponse;
import io.quarkus.hibernate.reactive.panache.PanacheQuery;
import io.quarkus.panache.common.Page;
import io.smallrye.mutiny.Uni;

import java.util.List;
import java.util.Objects;
import java.util.function.Function;

/**
 * Reactive pagination helper utilities for SmallRye Mutiny.
 *
 * <p>This class provides utility methods for paginating Panache reactive queries
 * with automatic metadata and link generation. It leverages SmallRye Mutiny
 * for non-blocking, reactive data fetching.</p>
 *
 * <p><b>Features:</b></p>
 * <ul>
 *   <li>Reactive pagination with Uni</li>
 *   <li>Parallel data fetching (content + count)</li>
 *   <li>Automatic entity-to-DTO mapping</li>
 *   <li>HATEOAS link generation</li>
 *   <li>Full metadata calculation</li>
 *   <li>Error handling for reactive streams</li>
 * </ul>
 *
 * <p><b>Thread Safety:</b> This class is stateless and thread-safe.</p>
 *
 * <p><b>Usage Example:</b></p>
 * <pre>{@code
 * @GET
 * public Uni<PageResponse<ProductDTO>> list(
 *     @QueryParam("page") Integer page,
 *     @QueryParam("size") Integer size,
 *     @QueryParam("sort") String sort
 * ) {
 *     PageRequest pageRequest = PageRequestParser.from(page, size, sort, validator);
 *
 *     PanacheQuery<Product> query = Product.findAll(pageRequest.toPanacheSort());
 *
 *     return ReactivePaginationHelper.paginate(
 *         query,
 *         pageRequest,
 *         this::toDTO,
 *         uriInfo.getRequestUri().toString()
 *     );
 * }
 * }</pre>
 *
 * @author Commons Pagination Library
 * @version 1.0.0
 */
public final class ReactivePaginationHelper {

    /**
     * Private constructor to prevent instantiation.
     */
    private ReactivePaginationHelper() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    /**
     * Paginates a Panache reactive query with automatic DTO mapping.
     *
     * <p>This method performs the following operations reactively:</p>
     * <ol>
     *   <li>Applies pagination (page + size) to the query</li>
     *   <li>Fetches the page content (reactive)</li>
     *   <li>Counts total elements (reactive, in parallel)</li>
     *   <li>Maps entities to DTOs using the provided mapper</li>
     *   <li>Generates metadata and HATEOAS links</li>
     *   <li>Returns a PageResponse wrapped in Uni</li>
     * </ol>
     *
     * @param query the Panache query to paginate (not null)
     * @param pageRequest the page request parameters (not null)
     * @param mapper the function to convert entities to DTOs (not null)
     * @param baseUrl the base URL for link generation (not null)
     * @param <E> the entity type
     * @param <D> the DTO type
     * @return a Uni containing the PageResponse
     */
    public static <E, D> Uni<PageResponse<D>> paginate(
        PanacheQuery<E> query,
        PageRequest pageRequest,
        Function<E, D> mapper,
        String baseUrl
    ) {
        Objects.requireNonNull(query, "Query cannot be null");
        Objects.requireNonNull(pageRequest, "PageRequest cannot be null");
        Objects.requireNonNull(mapper, "Mapper function cannot be null");
        Objects.requireNonNull(baseUrl, "Base URL cannot be null");

        // Apply pagination to the query
        Page page = pageRequest.toPanachePage();
        query.page(page);

        // Fetch content and count in parallel
        Uni<List<E>> contentUni = query.list();
        Uni<Long> countUni = query.count();

        // Combine results reactively
        return Uni.combine()
            .all()
            .unis(contentUni, countUni)
            .asTuple()
            .map(tuple -> {
                List<E> entities = tuple.getItem1();
                Long totalElements = tuple.getItem2();

                // Map entities to DTOs
                List<D> dtos = entities.stream()
                    .map(mapper)
                    .toList();

                // Build PageResponse
                return PageResponse.of(
                    dtos,
                    pageRequest.page(),
                    pageRequest.size(),
                    totalElements,
                    baseUrl,
                    pageRequest
                );
            });
    }

    /**
     * Paginates a Panache reactive query without DTO mapping.
     *
     * <p>Use this method when you want to return entities directly
     * without converting them to DTOs.</p>
     *
     * @param query the Panache query to paginate (not null)
     * @param pageRequest the page request parameters (not null)
     * @param baseUrl the base URL for link generation (not null)
     * @param <E> the entity type
     * @return a Uni containing the PageResponse of entities
     */
    public static <E> Uni<PageResponse<E>> paginateEntities(
        PanacheQuery<E> query,
        PageRequest pageRequest,
        String baseUrl
    ) {
        return paginate(query, pageRequest, Function.identity(), baseUrl);
    }

    /**
     * Paginates a pre-fetched list with known total count.
     *
     * <p>Use this method when you already have the data and just need
     * to wrap it in a PageResponse with metadata and links.</p>
     *
     * @param content the list of items (not null)
     * @param pageRequest the page request parameters (not null)
     * @param totalElements the total number of elements
     * @param baseUrl the base URL for link generation (not null)
     * @param <T> the content type
     * @return a Uni containing the PageResponse
     */
    public static <T> Uni<PageResponse<T>> paginateList(
        List<T> content,
        PageRequest pageRequest,
        long totalElements,
        String baseUrl
    ) {
        Objects.requireNonNull(content, "Content cannot be null");
        Objects.requireNonNull(pageRequest, "PageRequest cannot be null");
        Objects.requireNonNull(baseUrl, "Base URL cannot be null");

        PageResponse<T> response = PageResponse.of(
            content,
            pageRequest.page(),
            pageRequest.size(),
            totalElements,
            baseUrl,
            pageRequest
        );

        return Uni.createFrom().item(response);
    }

    /**
     * Creates an empty paginated response.
     *
     * <p>Use this method when the query returns no results.</p>
     *
     * @param pageRequest the page request parameters (not null)
     * @param baseUrl the base URL for link generation (not null)
     * @param <T> the content type
     * @return a Uni containing an empty PageResponse
     */
    public static <T> Uni<PageResponse<T>> emptyPage(
        PageRequest pageRequest,
        String baseUrl
    ) {
        Objects.requireNonNull(pageRequest, "PageRequest cannot be null");
        Objects.requireNonNull(baseUrl, "Base URL cannot be null");

        PageResponse<T> response = PageResponse.empty(
            pageRequest.size(),
            baseUrl,
            pageRequest
        );

        return Uni.createFrom().item(response);
    }

    /**
     * Paginates with custom query execution.
     *
     * <p>This method allows you to provide custom Uni suppliers for
     * fetching content and count, useful for complex queries or
     * custom data sources.</p>
     *
     * @param contentSupplier supplier for fetching page content (not null)
     * @param countSupplier supplier for fetching total count (not null)
     * @param pageRequest the page request parameters (not null)
     * @param mapper the function to convert entities to DTOs (not null)
     * @param baseUrl the base URL for link generation (not null)
     * @param <E> the entity type
     * @param <D> the DTO type
     * @return a Uni containing the PageResponse
     */
    public static <E, D> Uni<PageResponse<D>> paginateCustom(
        Uni<List<E>> contentSupplier,
        Uni<Long> countSupplier,
        PageRequest pageRequest,
        Function<E, D> mapper,
        String baseUrl
    ) {
        Objects.requireNonNull(contentSupplier, "Content supplier cannot be null");
        Objects.requireNonNull(countSupplier, "Count supplier cannot be null");
        Objects.requireNonNull(pageRequest, "PageRequest cannot be null");
        Objects.requireNonNull(mapper, "Mapper function cannot be null");
        Objects.requireNonNull(baseUrl, "Base URL cannot be null");

        return Uni.combine()
            .all()
            .unis(contentSupplier, countSupplier)
            .asTuple()
            .map(tuple -> {
                List<E> entities = tuple.getItem1();
                Long totalElements = tuple.getItem2();

                // Map entities to DTOs
                List<D> dtos = entities.stream()
                    .map(mapper)
                    .toList();

                // Build PageResponse
                return PageResponse.of(
                    dtos,
                    pageRequest.page(),
                    pageRequest.size(),
                    totalElements,
                    baseUrl,
                    pageRequest
                );
            });
    }
}
