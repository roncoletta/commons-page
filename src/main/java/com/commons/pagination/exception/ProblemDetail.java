package com.commons.pagination.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * RFC 7807 Problem Details for HTTP APIs.
 *
 * <p>This class represents a structured error response following the
 * <a href="https://tools.ietf.org/html/rfc7807">RFC 7807</a> specification.
 * It provides a standard way to carry machine-readable details of errors
 * in HTTP response bodies.</p>
 *
 * <p><b>JSON Example:</b></p>
 * <pre>{@code
 * {
 *   "type": "https://commons.pagination/problems/invalid-page",
 *   "title": "Invalid Page Number",
 *   "status": 400,
 *   "detail": "Page number cannot be negative: -1",
 *   "instance": "/api/v1/products?page=-1",
 *   "requestedPage": -1,
 *   "constraint": "Page must be >= 0"
 * }
 * }</pre>
 *
 * <p><b>Thread Safety:</b> This class is immutable and thread-safe.</p>
 *
 * @author Commons Pagination Library
 * @version 1.0.0
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class ProblemDetail {

    private static final String TYPE_BASE_URI = "https://commons.pagination/problems/";

    @JsonProperty("type")
    private final String type;

    @JsonProperty("title")
    private final String title;

    @JsonProperty("status")
    private final int status;

    @JsonProperty("detail")
    private final String detail;

    @JsonProperty("instance")
    private final String instance;

    // Additional extension fields (flattened into the JSON)
    private final Map<String, Object> extensions;

    /**
     * Private constructor. Use static factory methods or builder.
     */
    private ProblemDetail(
        String type,
        String title,
        int status,
        String detail,
        String instance,
        Map<String, Object> extensions
    ) {
        this.type = Objects.requireNonNull(type, "Type cannot be null");
        this.title = Objects.requireNonNull(title, "Title cannot be null");
        this.status = status;
        this.detail = detail;
        this.instance = instance;
        this.extensions = extensions == null
            ? Collections.emptyMap()
            : Collections.unmodifiableMap(new HashMap<>(extensions));
    }

    /**
     * Creates a ProblemDetail from a PaginationException.
     *
     * @param exception the exception to convert
     * @param instance the URI of the request that caused the error
     * @return a new ProblemDetail instance
     */
    public static ProblemDetail fromException(PaginationException exception, String instance) {
        String type = TYPE_BASE_URI + exception.getErrorCode().toLowerCase().replace("_", "-");
        String title = formatTitle(exception.getErrorCode());

        return new ProblemDetail(
            type,
            title,
            exception.getHttpStatus(),
            exception.getMessage(),
            instance,
            exception.getDetails()
        );
    }

    /**
     * Creates a builder for constructing ProblemDetail instances.
     *
     * @return a new Builder instance
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Converts an error code to a human-readable title.
     *
     * <p>Examples:</p>
     * <ul>
     *   <li>INVALID_PAGE → Invalid Page</li>
     *   <li>PAGE_NOT_FOUND → Page Not Found</li>
     * </ul>
     *
     * @param errorCode the error code
     * @return a formatted title
     */
    private static String formatTitle(String errorCode) {
        if (errorCode == null || errorCode.isEmpty()) {
            return "Error";
        }

        String[] words = errorCode.split("_");
        StringBuilder title = new StringBuilder();

        for (String word : words) {
            if (title.length() > 0) {
                title.append(" ");
            }
            title.append(word.substring(0, 1).toUpperCase())
                 .append(word.substring(1).toLowerCase());
        }

        return title.toString();
    }

    // Getters

    public String getType() {
        return type;
    }

    public String getTitle() {
        return title;
    }

    public int getStatus() {
        return status;
    }

    public String getDetail() {
        return detail;
    }

    public String getInstance() {
        return instance;
    }

    /**
     * Gets the extension fields (additional custom properties).
     *
     * <p>These fields are serialized at the same level as the standard fields.</p>
     *
     * @return an unmodifiable map of extension fields
     */
    @com.fasterxml.jackson.annotation.JsonAnyGetter
    public Map<String, Object> getExtensions() {
        return extensions;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProblemDetail that = (ProblemDetail) o;
        return status == that.status &&
               type.equals(that.type) &&
               title.equals(that.title) &&
               Objects.equals(detail, that.detail) &&
               Objects.equals(instance, that.instance) &&
               extensions.equals(that.extensions);
    }

    @Override
    public int hashCode() {
        return Objects.hash(type, title, status, detail, instance, extensions);
    }

    @Override
    public String toString() {
        return "ProblemDetail{" +
               "type='" + type + '\'' +
               ", title='" + title + '\'' +
               ", status=" + status +
               ", detail='" + detail + '\'' +
               ", instance='" + instance + '\'' +
               ", extensions=" + extensions +
               '}';
    }

    /**
     * Builder for constructing ProblemDetail instances.
     */
    public static final class Builder {
        private String type;
        private String title;
        private int status;
        private String detail;
        private String instance;
        private Map<String, Object> extensions = new HashMap<>();

        private Builder() {
        }

        public Builder type(String type) {
            this.type = type;
            return this;
        }

        public Builder typeFromErrorCode(String errorCode) {
            this.type = TYPE_BASE_URI + errorCode.toLowerCase().replace("_", "-");
            this.title = formatTitle(errorCode);
            return this;
        }

        public Builder title(String title) {
            this.title = title;
            return this;
        }

        public Builder status(int status) {
            this.status = status;
            return this;
        }

        public Builder detail(String detail) {
            this.detail = detail;
            return this;
        }

        public Builder instance(String instance) {
            this.instance = instance;
            return this;
        }

        public Builder extension(String key, Object value) {
            this.extensions.put(key, value);
            return this;
        }

        public Builder extensions(Map<String, Object> extensions) {
            if (extensions != null) {
                this.extensions.putAll(extensions);
            }
            return this;
        }

        public ProblemDetail build() {
            return new ProblemDetail(type, title, status, detail, instance, extensions);
        }
    }
}
