package com.mrp4sten.shapeup.application.services;

import com.mrp4sten.shapeup.application.ports.in.UseCaseUseCase;
import com.mrp4sten.shapeup.application.ports.out.ProjectRepositoryPort;
import com.mrp4sten.shapeup.application.ports.out.UseCaseRepositoryPort;
import com.mrp4sten.shapeup.domain.exception.ProjectNotFoundException;
import com.mrp4sten.shapeup.domain.exception.UseCaseNotFoundException;
import com.mrp4sten.shapeup.domain.model.UseCase;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.util.List;
import lombok.RequiredArgsConstructor;

@ApplicationScoped
@RequiredArgsConstructor
public class UseCaseService implements UseCaseUseCase {

    private final UseCaseRepositoryPort repository;
    private final ProjectRepositoryPort projects;

    @Override
    @Transactional
    public UseCase create(Integer projectId, UseCase.Details details) {
        requireProject(projectId);
        return repository.save(UseCase.create(projectId, details));
    }

    @Override
    public UseCase getById(Integer id) {
        return repository.findById(id).orElseThrow(() -> new UseCaseNotFoundException(id));
    }

    @Override
    public List<UseCase> getAllByProject(Integer projectId) {
        requireProject(projectId);
        return repository.findAllByProjectId(projectId);
    }

    @Override
    @Transactional
    public UseCase update(Integer id, UseCase.Details details) {
        UseCase useCase = getById(id);
        useCase.update(details);
        return repository.save(useCase);
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        if (!repository.deleteById(id)) {
            throw new UseCaseNotFoundException(id);
        }
    }

    private void requireProject(Integer projectId) {
        if (projects.findById(projectId).isEmpty()) {
            throw new ProjectNotFoundException(projectId);
        }
    }
}
