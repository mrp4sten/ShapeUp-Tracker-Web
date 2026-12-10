package com.mrp4sten.shapeup.application.services;

import com.mrp4sten.shapeup.application.ports.in.UserUseCase;
import com.mrp4sten.shapeup.application.ports.out.CurrentUserPort;
import com.mrp4sten.shapeup.application.ports.out.UserRepositoryPort;
import com.mrp4sten.shapeup.domain.model.User;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@ApplicationScoped
@RequiredArgsConstructor
public class UserService implements UserUseCase {

    private final UserRepositoryPort users;
    private final CurrentUserPort currentUser;

    @Override
    @Transactional
    public User me() {
        User fromToken = new User(currentUser.id(), currentUser.email(), currentUser.name());
        // Write only when something changed, so calling this on every page load costs one read
        return users.findById(fromToken.id())
                .filter(fromToken::equals)
                .orElseGet(() -> users.save(fromToken));
    }
}
