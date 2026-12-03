package com.mrp4sten.shapeup.application.ports.out;

/** Who is making the current request. The identity comes from the identity provider, never from the client. */
public interface CurrentUserPort {

    /** Stable id of the authenticated user (the token's {@code sub}). */
    String id();
}
