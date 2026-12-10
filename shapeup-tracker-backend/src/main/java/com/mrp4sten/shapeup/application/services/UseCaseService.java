package com.mrp4sten.shapeup.application.services;

import com.mrp4sten.shapeup.application.ports.in.UseCaseUseCase;
import com.mrp4sten.shapeup.application.ports.out.UseCaseRepositoryPort;
import com.mrp4sten.shapeup.domain.exception.UseCaseNotFoundException;
import com.mrp4sten.shapeup.domain.model.Permission;
import com.mrp4sten.shapeup.domain.model.UseCase;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.util.List;
import lombok.RequiredArgsConstructor;

@ApplicationScoped
@RequiredArgsConstructor
public class UseCaseService implements UseCaseUseCase {

    private final UseCaseRepositoryPort repository;
    private final ProjectAccess access;

    @Override
    @Transactional
    public UseCase create(Integer projectId, UseCase.Details details) {
        access.require(projectId, Permission.EDIT);
        return repository.save(UseCase.create(projectId, details));
    }

    @Override
    public UseCase getById(Integer id) {
        return find(id, Permission.READ);
    }

    @Override
    public List<UseCase> getAllByProject(Integer projectId) {
        access.require(projectId, Permission.READ);
        return repository.findAllByProjectId(projectId);
    }

    @Override
    @Transactional
    public UseCase update(Integer id, UseCase.Details details) {
        UseCase useCase = find(id, Permission.EDIT);
        useCase.update(details);
        return repository.save(useCase);
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        find(id, Permission.EDIT);
        repository.deleteById(id);
    }

    private UseCase find(Integer id, Permission permission) {
        UseCase useCase = repository.findById(id).orElseThrow(() -> new UseCaseNotFoundException(id));
        access.require(useCase.getProjectId(), permission, () -> new UseCaseNotFoundException(id));
        return useCase;
    }
}
