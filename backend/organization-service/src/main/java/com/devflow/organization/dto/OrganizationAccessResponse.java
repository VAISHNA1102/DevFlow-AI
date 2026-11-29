package com.devflow.organization.dto;

import java.util.UUID;

public class OrganizationAccessResponse {

    private UUID organizationId;
    private UUID userId;
    private String role;
    private boolean accessAllowed;

    public OrganizationAccessResponse(
            UUID organizationId,
            UUID userId,
            String role,
            boolean accessAllowed) {
        this.organizationId = organizationId;
        this.userId = userId;
        this.role = role;
        this.accessAllowed = accessAllowed;
    }

    public UUID getOrganizationId() {
        return organizationId;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getRole() {
        return role;
    }

    public boolean isAccessAllowed() {
        return accessAllowed;
    }
}