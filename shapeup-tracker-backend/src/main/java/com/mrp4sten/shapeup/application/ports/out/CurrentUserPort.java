package com.mrp4sten.shapeup.application.ports.out;

/** Who is making the current request. The identity comes from the identity provider, never from the client. */
public interface CurrentUserPort {

    /** Stable id of the authenticated user (the token's {@code sub}). */
    String id();

    /** The user's email as the identity provider knows it, or null if the token does not carry one. */
    String email();

    /** The user's display name, or null if the token does not carry one. */
    String name();
}
