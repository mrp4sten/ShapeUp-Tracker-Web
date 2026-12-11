package com.mrp4sten.shapeup.application.services;

import com.mrp4sten.shapeup.application.ports.in.MemberUseCase;
import com.mrp4sten.shapeup.application.ports.out.CurrentUserPort;
import com.mrp4sten.shapeup.application.ports.out.ProjectMemberRepositoryPort;
import com.mrp4sten.shapeup.application.ports.out.TaskRepositoryPort;
import com.mrp4sten.shapeup.application.ports.out.UserRepositoryPort;
import com.mrp4sten.shapeup.domain.exception.ConflictException;
import com.mrp4sten.shapeup.domain.exception.InvalidDataException;
import com.mrp4sten.shapeup.domain.exception.MemberNotFoundException;
import com.mrp4sten.shapeup.domain.exception.UserNotFoundException;
import com.mrp4sten.shapeup.domain.model.Permission;
import com.mrp4sten.shapeup.domain.model.ProjectMember;
import com.mrp4sten.shapeup.domain.model.ProjectRole;
import com.mrp4sten.shapeup.domain.model.User;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.util.List;
import lombok.RequiredArgsConstructor;

@ApplicationScoped
@RequiredArgsConstructor
public class MemberService implements MemberUseCase {

    private final ProjectMemberRepositoryPort members;
    private final UserRepositoryPort users;
    private final ProjectAccess access;
    private final CurrentUserPort currentUser;
    private final TaskRepositoryPort tasks;

    @Override
    public List<ProjectMember> list(Integer projectId) {
        access.require(projectId, Permission.READ);
        return members.findAllByProjectId(projectId);
    }

    @Override
    @Transactional
    public ProjectMember add(Integer projectId, String email, ProjectRole role) {
        access.require(projectId, Permission.MANAGE);
        requireRole(role);
        String normalized = User.normalizeEmail(email);
        if (normalized == null) {
            throw new InvalidDataException("email is required");
        }
        User user = users.findByEmail(normalized).orElseThrow(() -> new UserNotFoundException(normalized));
        if (members.findRole(projectId, user.id()).isPresent()) {
            throw new ConflictException(normalized + " is already a member of this project");
        }
        members.save(projectId, user.id(), role);
        return new ProjectMember(projectId, user, role);
    }

    @Override
    @Transactional
    public ProjectMember changeRole(Integer projectId, String userId, ProjectRole role) {
        access.require(projectId, Permission.MANAGE);
        requireRole(role);
        ProjectRole current = members.findRole(projectId, userId).orElseThrow(() -> new MemberNotFoundException(userId));
        if (current == ProjectRole.OWNER && role != ProjectRole.OWNER) {
            keepAnOwner(projectId);
        }
        members.save(projectId, userId, role);
        User user = users.findById(userId).orElseThrow(() -> new MemberNotFoundException(userId));
        return new ProjectMember(projectId, user, role);
    }

    @Override
    @Transactional
    public void remove(Integer projectId, String userId) {
        boolean leaving = userId.equals(currentUser.id());
        access.require(projectId, leaving ? Permission.READ : Permission.MANAGE);
        ProjectRole current = members.findRole(projectId, userId).orElseThrow(() -> new MemberNotFoundException(userId));
        if (current == ProjectRole.OWNER) {
            keepAnOwner(projectId);
        }
        members.delete(projectId, userId);
        // Someone who can no longer open the project cannot keep its tasks
        tasks.unassignInProject(projectId, userId);
    }

    /** Without an owner nobody could manage members or delete the project, so it would be stuck forever. */
    private void keepAnOwner(Integer projectId) {
        if (members.countWithRole(projectId, ProjectRole.OWNER) <= 1) {
            throw new ConflictException("A project needs at least one owner. Make someone else owner first.");
        }
    }

    private static void requireRole(ProjectRole role) {
        if (role == null) {
            throw new InvalidDataException("role is required");
        }
    }
}
