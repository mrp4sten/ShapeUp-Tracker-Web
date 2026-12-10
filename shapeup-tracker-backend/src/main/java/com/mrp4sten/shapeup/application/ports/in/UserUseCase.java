package com.mrp4sten.shapeup.application.ports.in;

import com.mrp4sten.shapeup.domain.model.User;

public interface UserUseCase {

    /**
     * The signed-in user. Also stores or refreshes their local copy, so teammates can add them by email and see
     * their name ("just-in-time provisioning": nobody has to create users here by hand).
     */
    User me();
}
