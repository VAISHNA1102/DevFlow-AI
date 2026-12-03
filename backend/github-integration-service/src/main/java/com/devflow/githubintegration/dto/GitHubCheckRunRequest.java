package com.devflow.githubintegration.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record GitHubCheckRunRequest(
        String name,
        @JsonProperty("head_sha") String headSha,
        String status,
        @JsonProperty("details_url") String detailsUrl,
        Output output
) {
    public record Output(
            String title,
            String summary,
            String text
    ) {}
}