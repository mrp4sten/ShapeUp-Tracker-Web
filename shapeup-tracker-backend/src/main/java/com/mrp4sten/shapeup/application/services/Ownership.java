package com.mrp4sten.shapeup.application.services;

import com.mrp4sten.shapeup.application.ports.out.CurrentUserPort;
import com.mrp4sten.shapeup.application.ports.out.ProjectRepositoryPort;
import com.mrp4sten.shapeup.application.ports.out.UseCaseRepositoryPort;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.RequiredArgsConstructor;

/**
 * Answers whether the current user owns a project, or the project a use case belongs to.
 * Services treat "not mine" exactly like "does not exist", so ids of other users never leak.
 */
@ApplicationScoped
@RequiredArgsConstructor
public class Ownership {

    private final ProjectRepositoryPort projects;
    private final UseCaseRepositoryPort useCases;
    private final CurrentUserPort currentUser;

    public boolean ownsProject(Integer projectId) {
        return projects.findById(projectId).filter(project -> project.isOwnedBy(currentUser.id())).isPresent();
    }

    public boolean ownsUseCase(Integer useCaseId) {
        return useCases.findById(useCaseId).filter(useCase -> ownsProject(useCase.getProjectId())).isPresent();
    }
}
