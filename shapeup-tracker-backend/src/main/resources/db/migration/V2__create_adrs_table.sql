-- IF NOT EXISTS: some databases got this table by hand before Flyway was introduced
-- =====================================================
-- ARCHITECTURE DECISION RECORDS
-- =====================================================
CREATE TABLE IF NOT EXISTS objects.adrs (
    id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    project_id INTEGER NOT NULL,
    -- Position inside the project: ADR-001, ADR-002...
    number INTEGER NOT NULL,

    title VARCHAR(150) NOT NULL,
    status VARCHAR(20) NOT NULL,
    decided_on DATE NOT NULL,
    context TEXT NOT NULL,
    decision TEXT NOT NULL,
    consequences TEXT NOT NULL,
    superseded_by_id INTEGER,

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_adr_project
        FOREIGN KEY (project_id)
        REFERENCES objects.projects (id)
        ON DELETE CASCADE,

    CONSTRAINT fk_adr_superseded_by
        FOREIGN KEY (superseded_by_id)
        REFERENCES objects.adrs (id)
        ON DELETE SET NULL,

    -- Also serves as the index for listing a project's ADRs
    CONSTRAINT uq_adr_number
        UNIQUE (project_id, number),

    CONSTRAINT chk_adr_status
        CHECK (status IN ('PROPOSED', 'ACCEPTED', 'REJECTED', 'DEPRECATED', 'SUPERSEDED'))
);
