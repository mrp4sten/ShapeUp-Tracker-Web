-- Shape Up pitch. The appetite already exists; empty text means "not written yet".
ALTER TABLE objects.projects
    ADD COLUMN problem TEXT NOT NULL DEFAULT '',
    ADD COLUMN solution TEXT NOT NULL DEFAULT '',
    ADD COLUMN rabbit_holes TEXT NOT NULL DEFAULT '',
    ADD COLUMN no_gos TEXT NOT NULL DEFAULT '';
