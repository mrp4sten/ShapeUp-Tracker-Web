package com.mrp4sten.shapeup.domain.exception;

/** Base type for every business-rule failure raised by the domain. */
public abstract class DomainException extends RuntimeException {

    protected DomainException(String message) {
        super(message);
    }
}
