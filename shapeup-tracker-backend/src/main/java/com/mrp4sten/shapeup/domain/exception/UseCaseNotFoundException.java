package com.mrp4sten.shapeup.domain.exception;

public class UseCaseNotFoundException extends NotFoundException {

    public UseCaseNotFoundException(Integer id) {
        super("Use case " + id + " not found");
    }
}
