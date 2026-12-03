package com.devflow.githubintegration.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record GitHubBranchResponse(
        String name,
        Commit commit,

        @JsonProperty("protected")
        boolean isProtected
) {

    public record Commit(
            String sha,
            String url
    ) {
    }
}