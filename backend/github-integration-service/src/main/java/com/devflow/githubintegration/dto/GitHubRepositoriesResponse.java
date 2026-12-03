package com.devflow.githubintegration.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public record GitHubRepositoriesResponse(

        @JsonProperty("total_count")
        int totalCount,

        List<GitHubRepository> repositories

) {

    public record GitHubRepository(
            Long id,
            String name,

            @JsonProperty("full_name")
            String fullName,

            @JsonProperty("private")
            boolean isPrivate,

            @JsonProperty("html_url")
            String htmlUrl,

            @JsonProperty("default_branch")
            String defaultBranch
    ) {
    }
}
