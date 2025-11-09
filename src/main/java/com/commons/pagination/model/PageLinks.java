package com.commons.pagination.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

/**
 * HATEOAS navigation links for paginated responses.
 *
 * <p>This class provides hypermedia links (following HATEOAS principles)
 * to navigate through paginated results. Links include self, first, prev,
 * next, and last page references.</p>
 *
 * <p><b>JSON Example:</b></p>
 * <pre>{@code
 * {
 *   "self": "/api/products?page=1&size=10&sort=name,asc",
 *   "first": "/api/products?page=0&size=10&sort=name,asc",
 *   "prev": "/api/products?page=0&size=10&sort=name,asc",
 *   "next": "/api/products?page=2&size=10&sort=name,asc",
 *   "last": "/api/products?page=15&size=10&sort=name,asc"
 * }
 * }</pre>
 *
 * <p><b>Thread Safety:</b> This class is immutable and thread-safe.</p>
 *
 * @author Commons Pagination Library
 * @version 1.0.0
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class PageLinks {

    @JsonProperty("self")
    private final String self;

    @JsonProperty("first")
    private final String first;

    @JsonProperty("prev")
    private final String prev;

    @JsonProperty("next")
    private final String next;

    @JsonProperty("last")
    private final String last;

    /**
     * Private constructor. Use builder or static factory methods.
     */
    private PageLinks(String self, String first, String prev, String next, String last) {
        this.self = self;
        this.first = first;
        this.prev = prev;
        this.next = next;
        this.last = last;
    }

    /**
     * Creates PageLinks from a PageRequest and pagination metadata.
     *
     * <p>This method automatically generates all appropriate links based on
     * the current page position and total available pages.</p>
     *
     * @param baseUrl the base URL (e.g., "/api/v1/products")
     * @param request the page request containing page, size, and sort
     * @param totalElements the total number of elements
     * @return a new PageLinks instance
     */
    public static PageLinks of(String baseUrl, PageRequest request, long totalElements) {
        Objects.requireNonNull(baseUrl, "Base URL cannot be null");
        Objects.requireNonNull(request, "PageRequest cannot be null");

        int currentPage = request.page();
        int size = request.size();
        int totalPages = (int) Math.ceil((double) totalElements / size);

        // Clean base URL (remove query params if present)
        String cleanBaseUrl = baseUrl.split("\\?")[0];

        String sortParam = buildSortParam(request);

        String self = buildUrl(cleanBaseUrl, currentPage, size, sortParam);
        String first = buildUrl(cleanBaseUrl, 0, size, sortParam);
        String prev = currentPage > 0
            ? buildUrl(cleanBaseUrl, currentPage - 1, size, sortParam)
            : null;
        String next = currentPage < totalPages - 1
            ? buildUrl(cleanBaseUrl, currentPage + 1, size, sortParam)
            : null;
        String last = totalPages > 0
            ? buildUrl(cleanBaseUrl, totalPages - 1, size, sortParam)
            : buildUrl(cleanBaseUrl, 0, size, sortParam);

        return new PageLinks(self, first, prev, next, last);
    }

    /**
     * Creates a builder for constructing PageLinks.
     *
     * @return a new Builder instance
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builds a sort parameter string from a PageRequest.
     */
    private static String buildSortParam(PageRequest request) {
        if (request.sort() == null || request.sort().isEmpty()) {
            return null;
        }

        return request.sort().stream()
            .map(sf -> sf.getField() + "," + sf.getDirection().toString())
            .reduce((a, b) -> a + ";" + b)
            .orElse(null);
    }

    /**
     * Builds a complete URL with query parameters.
     */
    private static String buildUrl(String baseUrl, int page, int size, String sortParam) {
        StringBuilder url = new StringBuilder(baseUrl);
        url.append("?page=").append(page);
        url.append("&size=").append(size);

        if (sortParam != null && !sortParam.isEmpty()) {
            try {
                url.append("&sort=").append(URLEncoder.encode(sortParam, StandardCharsets.UTF_8.name()));
            } catch (UnsupportedEncodingException e) {
                // UTF-8 is always supported
                url.append("&sort=").append(sortParam);
            }
        }

        return url.toString();
    }

    // Getters

    public String getSelf() {
        return self;
    }

    public String getFirst() {
        return first;
    }

    public String getPrev() {
        return prev;
    }

    public String getNext() {
        return next;
    }

    public String getLast() {
        return last;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PageLinks pageLinks = (PageLinks) o;
        return Objects.equals(self, pageLinks.self) &&
               Objects.equals(first, pageLinks.first) &&
               Objects.equals(prev, pageLinks.prev) &&
               Objects.equals(next, pageLinks.next) &&
               Objects.equals(last, pageLinks.last);
    }

    @Override
    public int hashCode() {
        return Objects.hash(self, first, prev, next, last);
    }

    @Override
    public String toString() {
        return "PageLinks{" +
               "self='" + self + '\'' +
               ", first='" + first + '\'' +
               ", prev='" + prev + '\'' +
               ", next='" + next + '\'' +
               ", last='" + last + '\'' +
               '}';
    }

    /**
     * Builder for constructing PageLinks instances.
     */
    public static final class Builder {
        private String self;
        private String first;
        private String prev;
        private String next;
        private String last;

        private Builder() {
        }

        public Builder self(String self) {
            this.self = self;
            return this;
        }

        public Builder first(String first) {
            this.first = first;
            return this;
        }

        public Builder prev(String prev) {
            this.prev = prev;
            return this;
        }

        public Builder next(String next) {
            this.next = next;
            return this;
        }

        public Builder last(String last) {
            this.last = last;
            return this;
        }

        public PageLinks build() {
            return new PageLinks(self, first, prev, next, last);
        }
    }
}
