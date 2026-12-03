
package com.devflow.githubintegration.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record GitHubPullRequestCommentResponse(
        Long id,
        String body,
        String path,
        Integer line,

        @JsonProperty("original_line")
        Integer originalLine,

        @JsonProperty("diff_hunk")
        String diffHunk,

        @JsonProperty("created_at")
        String createdAt,

        @JsonProperty("updated_at")
        String updatedAt,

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
