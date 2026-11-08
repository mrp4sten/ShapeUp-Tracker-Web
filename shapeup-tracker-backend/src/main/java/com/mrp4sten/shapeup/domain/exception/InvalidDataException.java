package com.mrp4sten.shapeup.domain.exception;

/** A request broke a validation rule of the domain. Mapped to HTTP 400. */
public class InvalidDataException extends DomainException {

    public InvalidDataException(String message) {
        super(message);
    }
}
