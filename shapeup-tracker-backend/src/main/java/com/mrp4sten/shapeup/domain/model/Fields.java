package com.mrp4sten.shapeup.domain.model;

import com.mrp4sten.shapeup.domain.exception.InvalidDataException;
import lombok.experimental.UtilityClass;

/** Validation shared by the domain models. Every check trims its text. */
@UtilityClass
class Fields {

    /** A required, non-blank text of at most {@code maxLength} characters. */
    static String required(String field, String value, int maxLength) {
        if (value == null || value.isBlank()) {
            throw new InvalidDataException(field + " is required");
        }
        return limited(field, value.trim(), maxLength);
    }

    /** A required, non-blank text with no length limit. */
    static String required(String field, String value) {
        return required(field, value, Integer.MAX_VALUE);
    }

    /** An optional text. Blank becomes null. */
    static String optional(String field, String value, int maxLength) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return limited(field, value.trim(), maxLength);
    }

    private static String limited(String field, String trimmed, int maxLength) {
        if (trimmed.length() > maxLength) {
            throw new InvalidDataException(field + " must be at most " + maxLength + " characters");
        }
        return trimmed;
    }
}
