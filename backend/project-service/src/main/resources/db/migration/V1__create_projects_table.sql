
CREATE TABLE projects (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    organization_id UUID NOT NULL,

    name VARCHAR(150) NOT NULL,
    description VARCHAR(2000),

    created_by UUID NOT NULL,

    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uk_projects_organization_name
        UNIQUE (organization_id, name)
);

CREATE INDEX idx_projects_organization_id
ON projects(organization_id);

CREATE INDEX idx_projects_created_by
ON projects(created_by);
