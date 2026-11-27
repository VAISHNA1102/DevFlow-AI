package com.devflow.auth.dto;

import java.util.UUID;

public class RegisterResponse {

    private UUID id;
    private String email;
    private String firstName;
    private String lastName;
    private String role;
    private String status;

    public RegisterResponse(UUID id, String email, String firstName,
                            String lastName, String role, String status) {
        this.id = id;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.role = role;
        this.status = status;
    }

    public UUID getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getRole() {
        return role;
    }

    public String getStatus() {
        return status;
    }
}
