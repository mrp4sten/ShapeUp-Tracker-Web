package com.mrp4sten.shapeup.domain.exception;

/**
 * The user belongs to the project but their role does not allow the action. Mapped to HTTP 403.
 * Non-members get a 404 instead, so they cannot even learn that the project exists.
 */
public class AccessDeniedException extends DomainException {

    public AccessDeniedException(String message) {
        super(message);
    }
}
