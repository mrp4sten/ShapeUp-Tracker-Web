package com.mrp4sten.shapeup.domain.model;

/** What a request wants to do with a project. Each role allows a set of these. */
public enum Permission {
    /** See the project and everything in it, and export it. */
    READ,
    /** Change the project's content: pitch, use cases, tasks and ADRs. */
    EDIT,
    /** Manage who belongs to the project, and delete it. */
    MANAGE
}
