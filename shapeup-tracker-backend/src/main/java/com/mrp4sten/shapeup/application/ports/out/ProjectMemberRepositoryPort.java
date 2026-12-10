package com.mrp4sten.shapeup.application.ports.out;

import com.mrp4sten.shapeup.domain.model.ProjectMember;
import com.mrp4sten.shapeup.domain.model.ProjectRole;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface ProjectMemberRepositoryPort {

    /** The user's role in the project, or empty if they are not a member. */
    Optional<ProjectRole> findRole(Integer projectId, String userId);

    /** Every project the user belongs to, with their role in it. */
    Map<Integer, ProjectRole> findRolesOfUser(String userId);

    /** Members ordered by role (owners first), then by name. */
    List<ProjectMember> findAllByProjectId(Integer projectId);

    /** Adds the member, or changes their role if they already are one. */
    void save(Integer projectId, String userId, ProjectRole role);

    /** Returns true if a member was removed. */
    boolean delete(Integer projectId, String userId);

    long countWithRole(Integer projectId, ProjectRole role);
}
