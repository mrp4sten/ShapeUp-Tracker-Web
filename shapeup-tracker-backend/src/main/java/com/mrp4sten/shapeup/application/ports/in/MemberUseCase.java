package com.mrp4sten.shapeup.application.ports.in;

import com.mrp4sten.shapeup.domain.model.ProjectMember;
import com.mrp4sten.shapeup.domain.model.ProjectRole;
import java.util.List;

public interface MemberUseCase {

    List<ProjectMember> list(Integer projectId);

    /** Adds a user who has signed in at least once, found by email. Only owners may add members. */
    ProjectMember add(Integer projectId, String email, ProjectRole role);

    /** Only owners may change roles, and a project always keeps at least one owner. */
    ProjectMember changeRole(Integer projectId, String userId, ProjectRole role);

    /**
     * Owners may remove anyone; any member may remove themselves (leave). The last owner cannot leave. The
     * person's tasks in the project become unassigned.
     */
    void remove(Integer projectId, String userId);
}
