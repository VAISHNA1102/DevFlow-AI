package com.devflow.githubintegration.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record GitHubCommitResponse(
        String sha,

        @JsonProperty("html_url")
        String htmlUrl,

        CommitDetails commit,
        Author author
) {
    public record CommitDetails(
            String message,
            AuthorDetails author
    ) {}

    public record AuthorDetails(
            String name,
            String email,
            String date
    ) {}

    public record Author(
            String login,

            @JsonProperty("avatar_url")
            String avatarUrl
    ) {}
}
