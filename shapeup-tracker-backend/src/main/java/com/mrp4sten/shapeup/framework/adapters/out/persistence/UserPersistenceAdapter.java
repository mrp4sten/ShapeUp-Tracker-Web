package com.mrp4sten.shapeup.framework.adapters.out.persistence;

import com.mrp4sten.shapeup.application.ports.out.UserRepositoryPort;
import com.mrp4sten.shapeup.domain.model.User;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.Optional;
import lombok.RequiredArgsConstructor;

@ApplicationScoped
@RequiredArgsConstructor
public class UserPersistenceAdapter implements UserRepositoryPort {

    private final UserPanacheRepository repository;

    @Override
    public Optional<User> findById(String id) {
        return repository.findByIdOptional(id).map(UserPersistenceAdapter::toDomain);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return repository.find("email", email).firstResultOptional().map(UserPersistenceAdapter::toDomain);
    }

    @Override
    public User save(User user) {
        UserEntity entity = repository.findByIdOptional(user.id()).orElseGet(UserEntity::new);
        entity.setId(user.id());
        entity.setEmail(user.email());
        entity.setName(user.name());
        // Hibernate checks NOT NULL columns when persisting, so the fields must be set first
        if (!repository.isPersistent(entity)) {
            repository.persist(entity);
        }
        repository.flush();
        return toDomain(entity);
    }

    static User toDomain(UserEntity entity) {
        return new User(entity.getId(), entity.getEmail(), entity.getName());
    }
}
