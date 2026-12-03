package com.devflow.githubintegration.dto;

import java.time.Instant;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonProperty;

public record InstallationTokenResponse(

        String token,

        @JsonProperty("expires_at")
        Instant expiresAt,

        Map<String, String> permissions,

        @JsonProperty("repository_selection")
        String repositorySelection
) {
}
