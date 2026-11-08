-- Adds progress (0-100) and a colour to existing tasks.
-- Safe to run once on a database created from an older db/shapeup.sql.
-- Existing tasks start at 0% and get a random colour from the same palette the backend uses.
\connect shapeup

BEGIN;

ALTER TABLE objects.tasks
    ADD COLUMN progress SMALLINT NOT NULL DEFAULT 0,
    ADD COLUMN color VARCHAR(7);

UPDATE objects.tasks
SET color = (ARRAY[
    '#3987e5', '#e8743b', '#1fb58a', '#d9a21b', '#e06c9f', '#9a8cf0',
    '#ef6f6c', '#4cb8e0', '#8cc152', '#b66dd9', '#5fd3b0', '#f0903c'
])[1 + floor(random() * 12)::int];

ALTER TABLE objects.tasks
    ALTER COLUMN color SET NOT NULL,
    ADD CONSTRAINT chk_task_progress CHECK (progress BETWEEN 0 AND 100),
    ADD CONSTRAINT chk_task_color CHECK (color ~ '^#[0-9a-fA-F]{6}$');

COMMIT;
