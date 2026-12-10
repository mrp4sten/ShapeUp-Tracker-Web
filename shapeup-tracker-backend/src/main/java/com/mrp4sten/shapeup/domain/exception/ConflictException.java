package com.mrp4sten.shapeup.domain.exception;

/** The request is valid but clashes with the current state, e.g. removing the last owner. Mapped to HTTP 409. */
public class ConflictException extends DomainException {

    public ConflictException(String message) {
        super(message);
    }
}
