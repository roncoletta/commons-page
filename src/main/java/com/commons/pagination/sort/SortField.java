package com.commons.pagination.sort;

import java.util.Objects;

/**
 * Represents a single sorting field with its direction.
 *
 * <p>This class encapsulates the field name and direction for sorting operations.
 * It is immutable and thread-safe.</p>
 *
 * <p><b>Thread Safety:</b> This class is immutable and thread-safe.</p>
 *
 * <p><b>Usage Example:</b></p>
 * <pre>{@code
 * SortField nameSort = SortField.of("name", SortDirection.ASC);
 * SortField priceSort = SortField.parse("price,desc");
 * SortField categorySort = SortField.parse("-category"); // minus prefix = DESC
 * }</pre>
 *
 * @author Commons Pagination Library
 * @version 1.0.0
 */
public final class SortField {

    private final String field;
    private final SortDirection direction;

    /**
     * Private constructor. Use static factory methods instead.
     *
     * @param field the field name to sort by
     * @param direction the sort direction
     */
    private SortField(String field, SortDirection direction) {
        this.field = Objects.requireNonNull(field, "Field cannot be null");
        this.direction = Objects.requireNonNull(direction, "Direction cannot be null");

        if (field.isBlank()) {
            throw new IllegalArgumentException("Field cannot be blank");
        }
    }

    /**
     * Creates a new SortField with the specified field and direction.
     *
     * @param field the field name to sort by (not null, not blank)
     * @param direction the sort direction (not null)
     * @return a new SortField instance
     * @throws NullPointerException if field or direction is null
     * @throws IllegalArgumentException if field is blank
     */
    public static SortField of(String field, SortDirection direction) {
        return new SortField(field, direction);
    }

    /**
     * Parses a string representation into a SortField.
     *
     * <p>Supported formats:</p>
     * <ul>
     *   <li>"name,asc" → field "name", direction ASC</li>
     *   <li>"price,desc" → field "price", direction DESC</li>
     *   <li>"-price" → field "price", direction DESC (minus prefix)</li>
     *   <li>"name" → field "name", direction ASC (default)</li>
     * </ul>
     *
     * @param sortParam the string to parse
     * @return a new SortField instance
     * @throws IllegalArgumentException if the format is invalid
     */
    public static SortField parse(String sortParam) {
        if (sortParam == null || sortParam.isBlank()) {
            throw new IllegalArgumentException("Sort parameter cannot be null or blank");
        }

        String trimmed = sortParam.trim();

        // Handle minus prefix (e.g., "-price" means DESC)
        if (trimmed.startsWith("-")) {
            String fieldName = trimmed.substring(1).trim();
            if (fieldName.isEmpty()) {
                throw new IllegalArgumentException("Invalid sort parameter: " + sortParam);
            }
            return new SortField(fieldName, SortDirection.DESC);
        }

        // Handle comma-separated format (e.g., "name,asc")
        if (trimmed.contains(",")) {
            String[] parts = trimmed.split(",", 2);
            String fieldName = parts[0].trim();
            String directionStr = parts[1].trim();

            if (fieldName.isEmpty()) {
                throw new IllegalArgumentException("Invalid sort parameter: " + sortParam);
            }

            SortDirection direction = SortDirection.fromString(directionStr);
            return new SortField(fieldName, direction);
        }

        // Default to ASC if no direction specified
        return new SortField(trimmed, SortDirection.ASC);
    }

    /**
     * Gets the field name.
     *
     * @return the field name (never null or blank)
     */
    public String getField() {
        return field;
    }

    /**
     * Gets the sort direction.
     *
     * @return the sort direction (never null)
     */
    public SortDirection getDirection() {
        return direction;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SortField sortField = (SortField) o;
        return field.equals(sortField.field) && direction == sortField.direction;
    }

    @Override
    public int hashCode() {
        return Objects.hash(field, direction);
    }

    @Override
    public String toString() {
        return field + "," + direction.toString();
    }
}
