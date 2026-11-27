
package com.devflow.auth.dto;

import java.util.UUID;

public class LoginResponse {

    private String accessToken;
    private String tokenType;
    private long expiresIn;

    private UUID userId;
    private String email;
    private String firstName;
    private String role;

    public LoginResponse(
            String accessToken,
            long expiresIn,
            UUID userId,
            String email,
            String firstName,
            String role) {

        this.accessToken = accessToken;
        this.tokenType = "Bearer";
        this.expiresIn = expiresIn;
        this.userId = userId;
        this.email = email;
        this.firstName = firstName;
        this.role = role;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public String getTokenType() {
        return tokenType;
    }

    public long getExpiresIn() {
        return expiresIn;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getEmail() {
        return email;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getRole() {
        return role;
    }
}
