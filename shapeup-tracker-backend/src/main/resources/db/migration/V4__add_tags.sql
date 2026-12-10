ALTER TABLE objects.use_cases
    ADD COLUMN tags TEXT[] NOT NULL DEFAULT '{}';

ALTER TABLE objects.tasks
    ADD COLUMN tags TEXT[] NOT NULL DEFAULT '{}';
