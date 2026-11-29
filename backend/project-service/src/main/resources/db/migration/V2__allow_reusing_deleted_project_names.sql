
-- Remove the old constraint that includes deleted projects.
ALTER TABLE projects
DROP CONSTRAINT uk_projects_organization_name;

-- Enforce case-insensitive unique names only for active projects.
CREATE UNIQUE INDEX uk_projects_active_organization_name
ON projects (organization_id, LOWER(name))
WHERE status = 'ACTIVE';