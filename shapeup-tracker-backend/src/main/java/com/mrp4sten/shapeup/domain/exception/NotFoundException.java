package com.mrp4sten.shapeup.domain.exception;

/** The requested object does not exist. Mapped to HTTP 404. */
public abstract class NotFoundException extends DomainException {

    protected NotFoundException(String message) {
        super(message);
    }
}
