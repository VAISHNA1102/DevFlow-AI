
package com.devflow.githubintegration.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record GitHubPullRequestDetailsResponse(
        Long id,
        Integer number,
        String title,
        String state,
        String body,

        @JsonProperty("html_url")
        String htmlUrl,

        @JsonProperty("created_at")
        String createdAt,

        @JsonProperty("updated_at")
        String updatedAt,

        @JsonProperty("closed_at")
        String closedAt,

        @JsonProperty("merged_at")
        String mergedAt,

        boolean merged,
        boolean draft,
        int additions,
        int deletions,

        @JsonProperty("changed_files")
        int changedFiles,

        int commits,
        int comments,

        @JsonProperty("review_comments")
        int reviewComments,

        User user,
        Branch head,
        Branch base
) {
    public record User(
            String login,

            @JsonProperty("avatar_url")
            String avatarUrl
    ) {}

    public record Branch(
            String ref,
            String sha
    ) {}
}
