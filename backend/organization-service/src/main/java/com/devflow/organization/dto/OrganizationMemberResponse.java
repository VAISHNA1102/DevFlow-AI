
package com.devflow.organization.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public class OrganizationMemberResponse {

    private UUID id;
    private UUID organizationId;
    private UUID userId;
    private String status;
    private UUID addedBy;
    private LocalDateTime createdAt;

    public OrganizationMemberResponse(
            UUID id,
            UUID organizationId,
            UUID userId,
            String status,
            UUID addedBy,
            LocalDateTime createdAt) {

        this.id = id;
        this.organizationId = organizationId;
        this.userId = userId;
        this.status = status;
        this.addedBy = addedBy;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrganizationId() {
        return organizationId;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getStatus() {
        return status;
    }

    public UUID getAddedBy() {
        return addedBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
