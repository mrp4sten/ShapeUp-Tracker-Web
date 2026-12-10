package com.mrp4sten.shapeup.domain.model;

/** A user's membership in a project. */
public record ProjectMember(Integer projectId, User user, ProjectRole role) {
}
