package com.commons.pagination.sort;

import com.commons.pagination.exception.InvalidSortException;

/**
 * Functional interface for validating sortable field names.
 *
 * <p>Implementations of this interface determine whether a given field name
 * is allowed for sorting operations. This provides a security mechanism to
 * prevent sorting on sensitive or non-indexed fields.</p>
 *
 * <p><b>Thread Safety:</b> Implementations should be thread-safe.</p>
 *
 * <p><b>Usage Example:</b></p>
 * <pre>{@code
 * SortValidator validator = new WhitelistSortValidator(Set.of("name", "price"));
 * boolean isValid = validator.isValidField("name"); // true
 * validator.validateOrThrow("invalidField"); // throws InvalidSortException
 * }</pre>
 *
 * @author Commons Pagination Library
 * @version 1.0.0
 */
@FunctionalInterface
public interface SortValidator {

    /**
     * Checks if the given field name is valid for sorting.
     *
     * @param field the field name to validate
     * @return true if the field is valid for sorting, false otherwise
     */
    boolean isValidField(String field);

    /**
     * Validates a field name and throws an exception if invalid.
     *
     * <p>Default implementation that uses {@link #isValidField(String)}
     * and throws InvalidSortException if the field is not valid.</p>
     *
     * @param field the field name to validate
     * @throws InvalidSortException if the field is not valid
     */
    default void validateOrThrow(String field) {
        if (!isValidField(field)) {
            throw new InvalidSortException(
                "Field '" + field + "' is not a valid sortable field",
                field
            );
        }
    }
}
