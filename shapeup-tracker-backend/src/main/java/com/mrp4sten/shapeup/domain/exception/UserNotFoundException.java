package com.mrp4sten.shapeup.domain.exception;

public class UserNotFoundException extends NotFoundException {

    public UserNotFoundException(String email) {
        super("No user with email " + email + " has signed in yet. Ask them to sign in once, then add them.");
    }
}
