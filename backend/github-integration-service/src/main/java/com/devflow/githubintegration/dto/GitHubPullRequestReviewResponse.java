
package com.devflow.githubintegration.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record GitHubPullRequestReviewResponse(
        Long id,
        String state,
        String body,

        @JsonProperty("submitted_at")
        String submittedAt,

        @JsonProperty("html_url")
        String htmlUrl,

        User user
) {
    public record User(
            String login,

            @JsonProperty("avatar_url")
            String avatarUrl
    ) {}
}
