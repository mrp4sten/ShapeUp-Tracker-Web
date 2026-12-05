-- =====================================================
-- DATABASE
-- =====================================================
CREATE DATABASE shapeup;
-- psql meta-command: the objects below must be created inside the new database
\connect shapeup

-- =====================================================
-- SCHEMA
-- =====================================================
CREATE SCHEMA IF NOT EXISTS objects;

-- =====================================================
-- PROJECTS
-- =====================================================
CREATE TABLE objects.projects (
    id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    -- Keycloak user id (the token's `sub`). Users live in Keycloak, not in this database.
    owner_id VARCHAR(64) NOT NULL,
    name VARCHAR(100) NOT NULL,
    appetite INTERVAL NOT NULL DEFAULT INTERVAL '6 weeks',

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_project_appetite
        CHECK (appetite > INTERVAL '0')
);

-- =====================================================
-- USE CASES
-- =====================================================
CREATE TABLE objects.use_cases (
    id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    name VARCHAR(100) NOT NULL,
    actors TEXT NOT NULL,
    scope TEXT NOT NULL,
    level VARCHAR(50) NOT NULL,

    flow_preconditions TEXT NOT NULL,
    flow_postconditions TEXT NOT NULL,
    flow_brief_course_action TEXT NOT NULL,

    effort_time_hours INTEGER NOT NULL,

    project_id INTEGER NOT NULL,

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_use_case_project
        FOREIGN KEY (project_id)
        REFERENCES objects.projects (id)
        ON DELETE CASCADE,

    CONSTRAINT chk_use_case_effort
        CHECK (effort_time_hours > 0)
);

-- =====================================================
-- TASKS
-- =====================================================
CREATE TABLE objects.tasks (
    id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    name VARCHAR(100) NOT NULL,
    description TEXT,
    assigned_to VARCHAR(100),

    progress SMALLINT NOT NULL DEFAULT 0,
    color VARCHAR(7) NOT NULL,

    use_case_id INTEGER NOT NULL,

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_task_use_case
        FOREIGN KEY (use_case_id)
        REFERENCES objects.use_cases (id)
        ON DELETE CASCADE,

    CONSTRAINT chk_task_progress
        CHECK (progress BETWEEN 0 AND 100),

    CONSTRAINT chk_task_color
        CHECK (color ~ '^#[0-9a-fA-F]{6}$')
);

-- =====================================================
-- INDEXES
-- =====================================================
CREATE INDEX idx_projects_owner_id
    ON objects.projects (owner_id);

CREATE INDEX idx_use_cases_project_id
    ON objects.use_cases (project_id);

CREATE INDEX idx_tasks_use_case_id
    ON objects.tasks (use_case_id);
