package com.commons.pagination.sort;

import com.commons.pagination.exception.InvalidSortException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Utility class for parsing sort parameter strings into SortField objects.
 *
 * <p>This parser supports multiple formats for expressing sort criteria:</p>
 * <ul>
 *   <li>Single field with direction: "name,asc" or "price,desc"</li>
 *   <li>Single field with minus prefix: "-price" (descending)</li>
 *   <li>Multiple fields separated by semicolon: "name,asc;price,desc"</li>
 *   <li>Default direction (ASC) if not specified: "name"</li>
 * </ul>
 *
 * <p><b>Thread Safety:</b> This class is stateless and thread-safe.</p>
 *
 * <p><b>Usage Example:</b></p>
 * <pre>{@code
 * List<SortField> sorts = SortParser.parse("name,asc;price,desc");
 * // Returns: [SortField(name, ASC), SortField(price, DESC)]
 * }</pre>
 *
 * @author Commons Pagination Library
 * @version 1.0.0
 */
public final class SortParser {

    /**
     * Separator for multiple sort fields (semicolon).
     */
    private static final String FIELD_SEPARATOR = ";";

    /**
     * Private constructor to prevent instantiation.
     */
    private SortParser() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    /**
     * Parses a sort parameter string into a list of SortField objects.
     *
     * <p>Supported formats:</p>
     * <ul>
     *   <li>"name,asc" → [SortField(name, ASC)]</li>
     *   <li>"name,desc" → [SortField(name, DESC)]</li>
     *   <li>"-price" → [SortField(price, DESC)]</li>
     *   <li>"name,asc;price,desc" → [SortField(name, ASC), SortField(price, DESC)]</li>
     *   <li>"" or null → [] (empty list)</li>
     * </ul>
     *
     * @param sortParam the sort parameter string to parse (may be null or blank)
     * @return an immutable list of SortField objects (empty if sortParam is null/blank)
     * @throws InvalidSortException if the format is invalid
     */
    public static List<SortField> parse(String sortParam) {
        if (sortParam == null || sortParam.isBlank()) {
            return Collections.emptyList();
        }

        try {
            String[] fieldStrings = sortParam.split(FIELD_SEPARATOR);
            List<SortField> sortFields = new ArrayList<>(fieldStrings.length);

            for (String fieldString : fieldStrings) {
                String trimmed = fieldString.trim();
                if (!trimmed.isEmpty()) {
                    sortFields.add(SortField.parse(trimmed));
                }
            }

            return Collections.unmodifiableList(sortFields);

        } catch (IllegalArgumentException e) {
            throw new InvalidSortException(
                "Invalid sort parameter format: " + sortParam,
                e,
                sortParam
            );
        }
    }

    /**
     * Parses a sort parameter string and validates all fields.
     *
     * @param sortParam the sort parameter string to parse
     * @param validator the validator to check if fields are allowed
     * @return an immutable list of validated SortField objects
     * @throws InvalidSortException if the format is invalid or a field is not allowed
     */
    public static List<SortField> parseAndValidate(String sortParam, SortValidator validator) {
        List<SortField> sortFields = parse(sortParam);

        for (SortField sortField : sortFields) {
            if (!validator.isValidField(sortField.getField())) {
                validator.validateOrThrow(sortField.getField());
            }
        }

        return sortFields;
    }
}
