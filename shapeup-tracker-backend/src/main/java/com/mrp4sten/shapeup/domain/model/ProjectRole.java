package com.mrp4sten.shapeup.domain.model;

import java.util.EnumSet;
import java.util.Set;

/**
 * A member's role in one project. The role is per project (you can own one project and only read another),
 * which is why it lives in this application's database and not in Keycloak, whose roles are global.
 */
public enum ProjectRole {
    OWNER(EnumSet.allOf(Permission.class)),
    EDITOR(EnumSet.of(Permission.READ, Permission.EDIT)),
    VIEWER(EnumSet.of(Permission.READ));

    private final Set<Permission> permissions;

    ProjectRole(Set<Permission> permissions) {
        this.permissions = permissions;
    }

    public boolean allows(Permission permission) {
        return permissions.contains(permission);
    }
}
