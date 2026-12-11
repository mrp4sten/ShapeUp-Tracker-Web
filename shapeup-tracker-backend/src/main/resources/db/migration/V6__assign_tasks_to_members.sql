-- =====================================================
-- TASK ASSIGNEES
-- =====================================================
-- "Assigned to" used to be free text. It becomes a reference to a user, who must be a member of the
-- task's project. If that user is deleted, the task simply becomes unassigned.
ALTER TABLE objects.tasks
    ADD COLUMN assignee_id VARCHAR(64),
    ADD CONSTRAINT fk_task_assignee
        FOREIGN KEY (assignee_id)
        REFERENCES objects.users (id)
        ON DELETE SET NULL;

-- Serves "tasks of this person", e.g. unassigning someone who leaves a project
CREATE INDEX idx_tasks_assignee_id
    ON objects.tasks (assignee_id);

-- Keep the old text where it can be matched: a member of the project whose email or name is that text
UPDATE objects.tasks t
SET assignee_id = u.id
FROM objects.use_cases uc
    JOIN objects.project_members m ON m.project_id = uc.project_id
    JOIN objects.users u ON u.id = m.user_id
WHERE uc.id = t.use_case_id
  AND t.assigned_to IS NOT NULL
  AND LOWER(TRIM(t.assigned_to)) IN (u.email, LOWER(u.name));

-- Text that matches nobody is not lost: it moves to the end of the description
UPDATE objects.tasks
SET description = CONCAT_WS(E'\n\n', NULLIF(description, ''), 'Previously assigned to: ' || TRIM(assigned_to))
WHERE assigned_to IS NOT NULL
  AND TRIM(assigned_to) <> ''
  AND assignee_id IS NULL;

ALTER TABLE objects.tasks DROP COLUMN assigned_to;
