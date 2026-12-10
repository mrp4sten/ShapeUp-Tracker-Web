package com.mrp4sten.shapeup.application.ports.out;

import com.mrp4sten.shapeup.domain.model.User;
import java.util.Optional;

public interface UserRepositoryPort {

    Optional<User> findById(String id);

    /** The email must already be normalized (see {@link User#normalizeEmail}). */
    Optional<User> findByEmail(String email);

    /** Inserts the user, or updates the email and name of an existing one. */
    User save(User user);
}
