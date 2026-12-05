-- Projects now belong to a user (the Keycloak `sub`).
-- Existing projects need an owner. Pass the id of the user that should get them:
--   psql -v owner_id="'<keycloak-user-id>'" -f db/migrations/002_project_owner.sql
-- Find the id in Keycloak: Users > your user > ID.
\connect shapeup

BEGIN;

ALTER TABLE objects.projects ADD COLUMN owner_id VARCHAR(64);

UPDATE objects.projects SET owner_id = :owner_id;

ALTER TABLE objects.projects ALTER COLUMN owner_id SET NOT NULL;

CREATE INDEX idx_projects_owner_id ON objects.projects (owner_id);

COMMIT;
