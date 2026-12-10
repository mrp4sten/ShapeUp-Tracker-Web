package com.mrp4sten.shapeup.framework.adapters.in.rest.mapper;

import com.mrp4sten.shapeup.domain.model.ProjectMember;
import com.mrp4sten.shapeup.domain.model.ProjectRole;
import com.mrp4sten.shapeup.domain.model.User;
import com.mrp4sten.shapeup.framework.adapters.in.rest.model.MemberResponse;
import com.mrp4sten.shapeup.framework.adapters.in.rest.model.MemberRole;
import com.mrp4sten.shapeup.framework.adapters.in.rest.model.UserResponse;
import lombok.experimental.UtilityClass;

/** The contract's MemberRole and the domain's ProjectRole share their names, so they convert by name. */
@UtilityClass
public class MemberRestMapper {

    public static MemberResponse toResponse(ProjectMember member) {
        return new MemberResponse(toResponse(member.user()), toContract(member.role()));
    }

    public static UserResponse toResponse(User user) {
        return new UserResponse(user.id(), user.name()).email(user.email());
    }

    public static MemberRole toContract(ProjectRole role) {
        return MemberRole.valueOf(role.name());
    }

    public static ProjectRole toDomain(MemberRole role) {
        return role == null ? null : ProjectRole.valueOf(role.name());
    }
}
