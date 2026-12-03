
package com.devflow.githubintegration.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record GitHubPullRequestFileResponse(
        String sha,
        String filename,
        String status,

        @JsonProperty("additions")
        int additions,

        @JsonProperty("deletions")
        int deletions,

        @JsonProperty("changes")
        int changes,

        @JsonProperty("blob_url")
        String blobUrl,

        @JsonProperty("raw_url")
        String rawUrl,

        @JsonProperty("contents_url")
        String contentsUrl,

        String patch
) {}
