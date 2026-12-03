package com.devflow.githubintegration.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record GitHubCheckRunUpdateRequest(
        String status,
        String conclusion,

        @JsonProperty("completed_at")
        String completedAt,

        GitHubCheckRunRequest.Output output
) {}
