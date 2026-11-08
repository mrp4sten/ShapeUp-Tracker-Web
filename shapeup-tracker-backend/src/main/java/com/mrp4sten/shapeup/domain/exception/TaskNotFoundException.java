package com.mrp4sten.shapeup.domain.exception;

public class TaskNotFoundException extends NotFoundException {

    public TaskNotFoundException(Integer id) {
        super("Task " + id + " not found");
    }
}
