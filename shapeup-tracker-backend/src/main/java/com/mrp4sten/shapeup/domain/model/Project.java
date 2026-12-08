package com.mrp4sten.shapeup.domain.model;

import com.mrp4sten.shapeup.domain.exception.InvalidProjectException;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Project {

    public static final int DEFAULT_APPETITE_WEEKS = 6;
    public static final int MIN_APPETITE_WEEKS = 1;
    public static final int MAX_APPETITE_WEEKS = 52;
    public static final int MAX_NAME_LENGTH = 100;

    private final Integer id;
    private final String ownerId;
    private String name;
    private int appetiteWeeks;
    private Pitch pitch;
    private final Instant createdAt;
    private final Instant updatedAt;

    /** Creates a new project owned by {@code ownerId}. A null appetite falls back to the default. */
    public static Project create(String ownerId, String name, Integer appetiteWeeks) {
        int weeks = appetiteWeeks == null ? DEFAULT_APPETITE_WEEKS : appetiteWeeks;
        return new Project(null, validOwner(ownerId), validName(name), validAppetite(weeks), Pitch.EMPTY, null, null);
    }

    /** Rebuilds a project that is already stored, so the rules are not applied again. */
    public static Project restore(
            Integer id,
            String ownerId,
            String name,
            int appetiteWeeks,
            Pitch pitch,
            Instant createdAt,
            Instant updatedAt) {
        return new Project(id, ownerId, name, appetiteWeeks, pitch, createdAt, updatedAt);
    }

    public boolean isOwnedBy(String userId) {
        return ownerId.equals(userId);
    }

    /** Replaces the editable fields. Both values are required. */
    public void update(String name, Integer appetiteWeeks) {
        if (appetiteWeeks == null) {
            throw new InvalidProjectException("appetiteWeeks is required");
        }
        String validatedName = validName(name);
        this.appetiteWeeks = validAppetite(appetiteWeeks);
        this.name = validatedName;
    }

    public void writePitch(Pitch pitch) {
        this.pitch = pitch;
    }

    private static String validOwner(String ownerId) {
        if (ownerId == null || ownerId.isBlank()) {
            throw new InvalidProjectException("owner is required");
        }
        return ownerId;
    }

    private static String validName(String name) {
        if (name == null || name.isBlank()) {
            throw new InvalidProjectException("name is required");
        }
        String trimmed = name.trim();
        if (trimmed.length() > MAX_NAME_LENGTH) {
            throw new InvalidProjectException("name must be at most " + MAX_NAME_LENGTH + " characters");
        }
        return trimmed;
    }

    private static int validAppetite(int weeks) {
        if (weeks < MIN_APPETITE_WEEKS || weeks > MAX_APPETITE_WEEKS) {
            throw new InvalidProjectException(
                    "appetiteWeeks must be between " + MIN_APPETITE_WEEKS + " and " + MAX_APPETITE_WEEKS);
        }
        return weeks;
    }
}
