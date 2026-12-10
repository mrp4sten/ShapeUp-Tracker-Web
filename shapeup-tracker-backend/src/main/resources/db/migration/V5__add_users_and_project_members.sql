-- =====================================================
-- USERS
-- =====================================================
-- A local copy of the people Keycloak knows, filled in when they sign in ("just-in-time provisioning").
-- Keycloak stays the source of truth for identity; this table only exists so projects can reference people
-- and show their names. The id is the token's `sub`, which never changes.
CREATE TABLE objects.users (
    id VARCHAR(64) PRIMARY KEY,
    -- Null until the user signs in: rows copied from older projects only know the id
    email VARCHAR(254),
    name VARCHAR(200) NOT NULL DEFAULT '',

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_user_email_lower_case
        CHECK (email = LOWER(email))
);

-- Members are added by email, so look-ups by email must be fast and unambiguous
CREATE UNIQUE INDEX uq_users_email
    ON objects.users (email);

-- =====================================================
-- PROJECT MEMBERS
-- =====================================================
-- Who can see a project and what they can do in it. A user's role is per project, so it lives here
-- and not in Keycloak, whose roles apply to the whole application.
CREATE TABLE objects.project_members (
    project_id INTEGER NOT NULL,
    user_id VARCHAR(64) NOT NULL,
    role VARCHAR(10) NOT NULL,

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    PRIMARY KEY (project_id, user_id),

    CONSTRAINT fk_member_project
        FOREIGN KEY (project_id)
        REFERENCES objects.projects (id)
        ON DELETE CASCADE,

    CONSTRAINT fk_member_user
        FOREIGN KEY (user_id)
        REFERENCES objects.users (id)
        ON DELETE CASCADE,

    CONSTRAINT chk_member_role
        CHECK (role IN ('OWNER', 'EDITOR', 'VIEWER'))
);

-- The primary key already serves "members of a project"; this one serves "projects of a user"
CREATE INDEX idx_project_members_user_id
    ON objects.project_members (user_id);

-- =====================================================
-- MOVE OWNERSHIP INTO MEMBERSHIP
-- =====================================================
-- Every existing owner becomes a user (name and email arrive at their next sign-in) and the OWNER member
-- of their projects. After that the membership table is the only source of truth, so owner_id goes away.
INSERT INTO objects.users (id)
SELECT DISTINCT owner_id FROM objects.projects;

INSERT INTO objects.project_members (project_id, user_id, role)
SELECT id, owner_id, 'OWNER' FROM objects.projects;

DROP INDEX objects.idx_projects_owner_id;
ALTER TABLE objects.projects DROP COLUMN owner_id;
