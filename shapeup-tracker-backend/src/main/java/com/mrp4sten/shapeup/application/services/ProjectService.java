package com.mrp4sten.shapeup.application.services;

import java.util.List;

import com.mrp4sten.shapeup.application.ports.in.ProjectUseCase;
import com.mrp4sten.shapeup.application.ports.out.CurrentUserPort;
import com.mrp4sten.shapeup.application.ports.out.ProjectRepositoryPort;
import com.mrp4sten.shapeup.domain.exception.ProjectNotFoundException;
import com.mrp4sten.shapeup.domain.model.Pitch;
import com.mrp4sten.shapeup.domain.model.Project;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@ApplicationScoped
@RequiredArgsConstructor
public class ProjectService implements ProjectUseCase {

    private final ProjectRepositoryPort repository;
    private final CurrentUserPort currentUser;

    @Override
    @Transactional
    public Project create(String name, Integer appetiteWeeks) {
        return repository.save(Project.create(currentUser.id(), name, appetiteWeeks));
    }

    @Override
    public Project getById(Integer id) {
        return repository.findById(id)
                .filter(project -> project.isOwnedBy(currentUser.id()))
                .orElseThrow(() -> new ProjectNotFoundException(id));
    }

    @Override
    public List<Project> getAll() {
        return repository.findAllByOwnerId(currentUser.id());
    }

    @Override
    @Transactional
    public Project update(Integer id, String name, Integer appetiteWeeks) {
        Project project = getById(id);
        project.update(name, appetiteWeeks);
        return repository.save(project);
    }

    @Override
    @Transactional
    public Project updatePitch(Integer id, Pitch pitch) {
        Project project = getById(id);
        project.writePitch(pitch);
        return repository.save(project);
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        getById(id);
        repository.deleteById(id);
    }
}
