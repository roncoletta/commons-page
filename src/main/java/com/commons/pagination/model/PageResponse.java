package com.commons.pagination.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Generic paginated response wrapper.
 *
 * <p>This class wraps paginated data along with metadata and HATEOAS navigation
 * links. It follows industry best practices for RESTful API pagination responses.</p>
 *
 * <p><b>JSON Example:</b></p>
 * <pre>{@code
 * {
 *   "content": [
 *     {"id": 1, "name": "Product A"},
 *     {"id": 2, "name": "Product B"}
 *   ],
 *   "page": {
 *     "number": 0,
 *     "size": 10,
 *     "totalElements": 156,
 *     "totalPages": 16,
 *     "first": true,
 *     "last": false,
 *     "empty": false,
 *     "numberOfElements": 2
 *   },
 *   "links": {
 *     "self": "/api/products?page=0&size=10",
 *     "first": "/api/products?page=0&size=10",
 *     "next": "/api/products?page=1&size=10",
 *     "last": "/api/products?page=15&size=10"
 *   }
 * }
 * }</pre>
 *
 * <p><b>Thread Safety:</b> This class is immutable and thread-safe.</p>
 *
 * <p><b>Usage Example:</b></p>
 * <pre>{@code
 * List<ProductDTO> products = ...;
 * PageResponse<ProductDTO> response = PageResponse.of(
 *     products,
 *     0,      // page number
 *     10,     // page size
 *     156,    // total elements
 *     "/api/v1/products",
 *     PageRequest.of(0, 10)
 * );
 * }</pre>
 *
 * @param <T> the type of content in the page
 *
 * @author Commons Pagination Library
 * @version 1.0.0
 */
public final class PageResponse<T> {

    @JsonProperty("content")
    private final List<T> content;

    @JsonProperty("page")
    private final PageMetadata page;

    @JsonProperty("links")
    private final PageLinks links;

    /**
     * Private constructor. Use static factory methods or builder.
     */
    private PageResponse(List<T> content, PageMetadata page, PageLinks links) {
        this.content = Objects.requireNonNull(content, "Content cannot be null");
        this.page = Objects.requireNonNull(page, "Page metadata cannot be null");
        this.links = Objects.requireNonNull(links, "Links cannot be null");
    }

    /**
     * Creates a PageResponse with automatic metadata and link generation.
     *
     * @param content the list of items in this page
     * @param pageNumber the current page number (zero-based)
     * @param pageSize the page size
     * @param totalElements the total number of elements
     * @param baseUrl the base URL for link generation
     * @param pageRequest the original page request
     * @param <T> the type of content
     * @return a new PageResponse instance
     */
    public static <T> PageResponse<T> of(
        List<T> content,
        int pageNumber,
        int pageSize,
        long totalElements,
        String baseUrl,
        PageRequest pageRequest
    ) {
        Objects.requireNonNull(content, "Content cannot be null");
        Objects.requireNonNull(baseUrl, "Base URL cannot be null");
        Objects.requireNonNull(pageRequest, "PageRequest cannot be null");

        List<T> immutableContent = Collections.unmodifiableList(content);

        PageMetadata metadata = PageMetadata.of(
            pageNumber,
            pageSize,
            totalElements,
            immutableContent.size()
        );

        PageLinks links = PageLinks.of(baseUrl, pageRequest, totalElements);

        return new PageResponse<>(immutableContent, metadata, links);
    }

    /**
     * Creates a PageResponse with explicit metadata and links.
     *
     * @param content the list of items in this page
     * @param metadata the page metadata
     * @param links the navigation links
     * @param <T> the type of content
     * @return a new PageResponse instance
     */
    public static <T> PageResponse<T> of(List<T> content, PageMetadata metadata, PageLinks links) {
        Objects.requireNonNull(content, "Content cannot be null");
        List<T> immutableContent = Collections.unmodifiableList(content);
        return new PageResponse<>(immutableContent, metadata, links);
    }

    /**
     * Creates an empty PageResponse (no content).
     *
     * @param pageSize the page size
     * @param baseUrl the base URL for link generation
     * @param pageRequest the original page request
     * @param <T> the type of content
     * @return a new empty PageResponse instance
     */
    public static <T> PageResponse<T> empty(int pageSize, String baseUrl, PageRequest pageRequest) {
        PageMetadata metadata = PageMetadata.of(0, pageSize, 0, 0);
        PageLinks links = PageLinks.of(baseUrl, pageRequest, 0);
        return new PageResponse<>(Collections.emptyList(), metadata, links);
    }

    /**
     * Creates a builder for constructing PageResponse instances.
     *
     * @param <T> the type of content
     * @return a new Builder instance
     */
    public static <T> Builder<T> builder() {
        return new Builder<>();
    }

    // Getters

    /**
     * Gets the content (list of items) in this page.
     *
     * @return an unmodifiable list of items (never null)
     */
    public List<T> getContent() {
        return content;
    }

    /**
     * Gets the pagination metadata.
     *
     * @return the page metadata (never null)
     */
    public PageMetadata getPage() {
        return page;
    }

    /**
     * Gets the HATEOAS navigation links.
     *
     * @return the navigation links (never null)
     */
    public PageLinks getLinks() {
        return links;
    }

    /**
     * Checks if this page is empty.
     *
     * @return true if the page has no content
     */
    public boolean isEmpty() {
        return content.isEmpty();
    }

    /**
     * Gets the number of elements in this page.
     *
     * @return the number of elements
     */
    public int getNumberOfElements() {
        return content.size();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PageResponse<?> that = (PageResponse<?>) o;
        return content.equals(that.content) &&
               page.equals(that.page) &&
               links.equals(that.links);
    }

    @Override
    public int hashCode() {
        return Objects.hash(content, page, links);
    }

    @Override
    public String toString() {
        return "PageResponse{" +
               "content size=" + content.size() +
               ", page=" + page +
               ", links=" + links +
               '}';
    }

    /**
     * Builder for constructing PageResponse instances.
     *
     * @param <T> the type of content
     */
    public static final class Builder<T> {
        private List<T> content;
        private int page;
        private int size;
        private long totalElements;
        private String baseUrl;
        private PageRequest pageRequest;

        private Builder() {
        }

        public Builder<T> content(List<T> content) {
            this.content = content;
            return this;
        }

        public Builder<T> page(int page) {
            this.page = page;
            return this;
        }

        public Builder<T> size(int size) {
            this.size = size;
            return this;
        }

        public Builder<T> totalElements(long totalElements) {
            this.totalElements = totalElements;
            return this;
        }

        public Builder<T> baseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
            return this;
        }

        public Builder<T> pageRequest(PageRequest pageRequest) {
            this.pageRequest = pageRequest;
            return this;
        }

        /**
         * Builds the PageResponse with validation.
         *
         * @return a new PageResponse instance
         * @throws NullPointerException if required fields are null
         * @throws IllegalArgumentException if numeric fields are invalid
         */
        public PageResponse<T> build() {
            Objects.requireNonNull(content, "Content cannot be null");
            Objects.requireNonNull(baseUrl, "Base URL cannot be null");
            Objects.requireNonNull(pageRequest, "PageRequest cannot be null");

            if (page < 0) {
                throw new IllegalArgumentException("Page must be >= 0");
            }
            if (size < 1) {
                throw new IllegalArgumentException("Size must be >= 1");
            }
            if (totalElements < 0) {
                throw new IllegalArgumentException("Total elements must be >= 0");
            }

            return PageResponse.of(content, page, size, totalElements, baseUrl, pageRequest);
        }
    }
}
