package com.commons.pagination.sort;

import com.commons.pagination.exception.InvalidSortException;

import java.util.Collections;
import java.util.Objects;
import java.util.Set;

/**
 * Whitelist-based implementation of SortValidator.
 *
 * <p>This validator only allows sorting on fields that are explicitly
 * listed in the whitelist. This is the recommended approach for production
 * systems to prevent sorting on sensitive or non-indexed fields.</p>
 *
 * <p><b>Thread Safety:</b> This class is immutable and thread-safe if the
 * provided Set is immutable.</p>
 *
 * <p><b>Usage Example:</b></p>
 * <pre>{@code
 * SortValidator validator = new WhitelistSortValidator(
 *     Set.of("name", "price", "createdAt", "category")
 * );
 *
 * boolean canSortByName = validator.isValidField("name"); // true
 * boolean canSortByPassword = validator.isValidField("password"); // false
 * }</pre>
 *
 * @author Commons Pagination Library
 * @version 1.0.0
 */
public final class WhitelistSortValidator implements SortValidator {

    private final Set<String> allowedFields;

    /**
     * Creates a new WhitelistSortValidator with the specified allowed fields.
     *
     * @param allowedFields the set of field names that are allowed for sorting (not null)
     * @throws NullPointerException if allowedFields is null
     */
    public WhitelistSortValidator(Set<String> allowedFields) {
        Objects.requireNonNull(allowedFields, "Allowed fields cannot be null");
        this.allowedFields = Collections.unmodifiableSet(allowedFields);
    }

    /**
     * Checks if the given field name is in the whitelist.
     *
     * @param field the field name to validate
     * @return true if the field is in the whitelist, false otherwise
     */
    @Override
    public boolean isValidField(String field) {
        if (field == null || field.isBlank()) {
            return false;
        }
        return allowedFields.contains(field.trim());
    }

    /**
     * Validates a field name and throws an exception with detailed information
     * about allowed fields.
     *
     * @param field the field name to validate
     * @throws InvalidSortException if the field is not in the whitelist
     */
    @Override
    public void validateOrThrow(String field) {
        if (!isValidField(field)) {
            throw InvalidSortException.withValidFields(
                "Field '" + field + "' is not a valid sortable field",
                field,
                allowedFields
            );
        }
    }

    /**
     * Gets an unmodifiable view of the allowed fields.
     *
     * @return the set of allowed field names
     */
    public Set<String> getAllowedFields() {
        return allowedFields;
    }
}
