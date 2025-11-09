package com.commons.pagination.sort;

import io.quarkus.panache.common.Sort;

/**
 * Enum representing the direction of sorting (ascending or descending).
 *
 * <p>This enum provides conversion methods to/from string representations
 * and integration with Panache Sort.Direction.</p>
 *
 * <p><b>Thread Safety:</b> This enum is immutable and thread-safe.</p>
 *
 * <p><b>Usage Example:</b></p>
 * <pre>{@code
 * SortDirection direction = SortDirection.fromString("desc");
 * Sort.Direction panacheDir = direction.toPanache();
 * }</pre>
 *
 * @author Commons Pagination Library
 * @version 1.0.0
 */
public enum SortDirection {

    /**
     * Ascending order (A-Z, 0-9, oldest to newest).
     */
    ASC,

    /**
     * Descending order (Z-A, 9-0, newest to oldest).
     */
    DESC;

    /**
     * Converts a string representation to a SortDirection enum value.
     *
     * <p>Supported values (case-insensitive):</p>
     * <ul>
     *   <li>"asc" or "ascending" → ASC</li>
     *   <li>"desc" or "descending" → DESC</li>
     * </ul>
     *
     * @param value the string representation of the direction
     * @return the corresponding SortDirection
     * @throws IllegalArgumentException if the value is not recognized
     */
    public static SortDirection fromString(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Sort direction cannot be null or blank");
        }

        String normalized = value.trim().toLowerCase();

        return switch (normalized) {
            case "asc", "ascending" -> ASC;
            case "desc", "descending" -> DESC;
            default -> throw new IllegalArgumentException(
                "Invalid sort direction: " + value + ". Expected: asc, desc, ascending, or descending"
            );
        };
    }

    /**
     * Converts this SortDirection to a Panache Sort.Direction.
     *
     * @return the corresponding Panache Sort.Direction
     */
    public Sort.Direction toPanache() {
        return this == ASC ? Sort.Direction.Ascending : Sort.Direction.Descending;
    }

    /**
     * Returns the lowercase string representation of this direction.
     *
     * @return "asc" for ASC, "desc" for DESC
     */
    @Override
    public String toString() {
        return this.name().toLowerCase();
    }
}
