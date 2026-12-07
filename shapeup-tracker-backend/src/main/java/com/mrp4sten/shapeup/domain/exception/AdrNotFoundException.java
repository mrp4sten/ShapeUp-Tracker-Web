package com.mrp4sten.shapeup.domain.exception;

public class AdrNotFoundException extends NotFoundException {

    public AdrNotFoundException(Integer id) {
        super("ADR " + id + " not found");
    }
}
