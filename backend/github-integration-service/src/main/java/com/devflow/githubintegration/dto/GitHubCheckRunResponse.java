package com.devflow.githubintegration.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record GitHubCheckRunResponse(
        Long id,
        String name,
        String status,
        String conclusion,

        @JsonProperty("html_url")
        String htmlUrl,

        @JsonProperty("head_sha")
        String headSha
) {}
