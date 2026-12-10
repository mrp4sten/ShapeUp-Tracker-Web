package com.mrp4sten.shapeup.domain.model;

/** A project as the current user sees it: the project plus their role in it, so clients know what to offer. */
public record ProjectWithRole(Project project, ProjectRole role) {
}
