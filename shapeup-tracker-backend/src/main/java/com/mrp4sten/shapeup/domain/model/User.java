package com.mrp4sten.shapeup.domain.model;

import java.util.Locale;

/**
 * A person who has signed in at least once. Keycloak owns the identity; this is a local copy of the parts the
 * application shows. The id is the token's {@code sub}. The email may be null for users copied from data
 * that predates this table, until they sign in again.
 */
public record User(String id, String email, String name) {

    public User {
        email = normalizeEmail(email);
        name = name == null ? "" : name.trim();
    }

    /** How to show the user: their name, else their email, else their id. */
    public String displayName() {
        return !name.isBlank() ? name : email != null ? email : id;
    }

    /** Emails are compared without case, so they are always stored in lower case. */
    public static String normalizeEmail(String email) {
        return email == null || email.isBlank() ? null : email.trim().toLowerCase(Locale.ROOT);
    }
}
