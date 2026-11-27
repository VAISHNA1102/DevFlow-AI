package com.devflow.organization.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public class OrganizationResponse {

    private UUID id;
    private String name;
    private String description;
    private UUID createdBy;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public OrganizationResponse(
            UUID id,
            String name,
            String description,
            UUID createdBy,
            String status,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {

        this.id = id;
        this.name = name;
        this.description = description;
        this.createdBy = createdBy;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public UUID getCreatedBy() {
        return createdBy;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}