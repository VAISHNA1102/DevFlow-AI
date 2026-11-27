package com.devflow.auth.dto;

import java.util.UUID;

public class UserValidationResponse {

    private UUID id;
    private String email;
    private String role;
    private String status;

    public UserValidationResponse(
            UUID id,
            String email,
            String role,
            String status) {
        this.id = id;
        this.email = email;
        this.role = role;
        this.status = status;
    }

    public UUID getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getRole() {
        return role;
    }

    public String getStatus() {
        return status;
    }
}