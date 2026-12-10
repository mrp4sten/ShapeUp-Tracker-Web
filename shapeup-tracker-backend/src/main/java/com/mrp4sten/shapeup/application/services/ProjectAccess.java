package com.mrp4sten.shapeup.application.services;

import com.mrp4sten.shapeup.application.ports.out.CurrentUserPort;
import com.mrp4sten.shapeup.application.ports.out.ProjectMemberRepositoryPort;
import com.mrp4sten.shapeup.application.ports.out.UseCaseRepositoryPort;
import com.mrp4sten.shapeup.domain.exception.AccessDeniedException;
import com.mrp4sten.shapeup.domain.exception.ProjectNotFoundException;
import com.mrp4sten.shapeup.domain.exception.UseCaseNotFoundException;
import com.mrp4sten.shapeup.domain.model.Permission;
import com.mrp4sten.shapeup.domain.model.ProjectRole;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.Optional;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;

/**
 * The single place that decides what the current user may do in a project. Every service asks here, so the
 * rules cannot drift apart between projects, use cases, tasks, ADRs and exports.
 *
 * <ul>
 *   <li>Not a member: the project "does not exist" (404), so ids of other people's projects never leak.</li>
 *   <li>A member whose role lacks the permission: 403, because they already know the project exists.</li>
 * </ul>
 */
@ApplicationScoped
@RequiredArgsConstructor
public class ProjectAccess {

    private final ProjectMemberRepositoryPort members;
    private final UseCaseRepositoryPort useCases;
    private final CurrentUserPort currentUser;

    /** The current user's role in the project, or empty if they are not a member. */
    public Optional<ProjectRole> roleIn(Integer projectId) {
        return members.findRole(projectId, currentUser.id());
    }

    /** Checks the permission and returns the role. */
    public ProjectRole require(Integer projectId, Permission permission) {
        return require(projectId, permission, () -> new ProjectNotFoundException(projectId));
    }

    /**
     * Checks the permission on the project that owns some object, e.g. an ADR. A non-member gets
     * {@code hidden}, the "not found" error of that object, rather than one about the project.
     */
    public ProjectRole require(Integer projectId, Permission permission, Supplier<? extends RuntimeException> hidden) {
        return check(roleIn(projectId).orElseThrow(hidden), permission);
    }

    /** Same as {@link #require}, for the project a use case belongs to; a hidden use case answers 404. */
    public ProjectRole requireForUseCase(Integer useCaseId, Permission permission) {
        ProjectRole role = useCases.findById(useCaseId)
                .flatMap(useCase -> roleIn(useCase.getProjectId()))
                .orElseThrow(() -> new UseCaseNotFoundException(useCaseId));
        return check(role, permission);
    }

    private static ProjectRole check(ProjectRole role, Permission permission) {
        if (!role.allows(permission)) {
            throw new AccessDeniedException(
                    "Your role (" + role + ") does not allow " + permission + " in this project");
        }
        return role;
    }
}
