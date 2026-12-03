
package com.devflow.githubintegration.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record GitHubPullRequestResponse(
        Long id,
        @JsonProperty("number") Integer number,
        String title,
        String state,
        @JsonProperty("html_url") String htmlUrl,
        @JsonProperty("created_at") String createdAt,
        @JsonProperty("updated_at") String updatedAt,
        @JsonProperty("user") User user,
        @JsonProperty("head") Branch head,
        @JsonProperty("base") Branch base
) {
    public record User(
            String login,
            @JsonProperty("avatar_url") String avatarUrl
    ) {}

    public record Branch(
            String ref,
            String sha
    ) {}
}
