package com.mrp4sten.shapeup.domain.exception;

public class MemberNotFoundException extends NotFoundException {

    public MemberNotFoundException(String userId) {
        super("User " + userId + " is not a member of this project");
    }
}
