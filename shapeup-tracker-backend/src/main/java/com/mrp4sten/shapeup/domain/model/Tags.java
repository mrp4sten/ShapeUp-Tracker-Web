package com.mrp4sten.shapeup.domain.model;

import com.mrp4sten.shapeup.domain.exception.InvalidDataException;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/** Free labels for use cases and tasks. Written in any case, stored in lower case so that they group together. */
public final class Tags {

    public static final int MAX_TAGS = 10;
    public static final int MAX_TAG_LENGTH = 30;

    private Tags() {
    }

    /** Trims, lowers and removes blanks and repeats, keeping the order. A null list means no tags. */
    public static List<String> normalize(List<String> tags) {
        if (tags == null) {
            return List.of();
        }
        List<String> clean = tags.stream()
                .filter(Objects::nonNull)
                .map(tag -> tag.strip().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT))
                .filter(tag -> !tag.isEmpty())
                .distinct()
                .toList();
        if (clean.size() > MAX_TAGS) {
            throw new InvalidDataException("at most " + MAX_TAGS + " tags are allowed");
        }
        if (clean.stream().anyMatch(tag -> tag.length() > MAX_TAG_LENGTH)) {
            throw new InvalidDataException("a tag must be at most " + MAX_TAG_LENGTH + " characters");
        }
        return clean;
    }
}
