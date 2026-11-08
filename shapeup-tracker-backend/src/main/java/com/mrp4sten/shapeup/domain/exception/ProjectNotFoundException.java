package com.mrp4sten.shapeup.domain.exception;

public class ProjectNotFoundException extends NotFoundException {

    public ProjectNotFoundException(Integer id) {
        super("Project " + id + " not found");
    }
}
