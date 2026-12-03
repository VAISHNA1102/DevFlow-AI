package com.devflow.githubintegration.service;

import com.devflow.githubintegration.dto.GitHubRepositoriesResponse;
import com.devflow.githubintegration.dto.GitHubPullRequestResponse;
import com.devflow.githubintegration.dto.InstallationTokenResponse;
import com.devflow.githubintegration.dto.GitHubPullRequestDetailsResponse;
import com.devflow.githubintegration.dto.GitHubPullRequestFileResponse;
import com.devflow.githubintegration.dto.GitHubPullRequestReviewResponse;
import com.devflow.githubintegration.dto.GitHubPullRequestCommentResponse;
import com.devflow.githubintegration.dto.GitHubCheckRunRequest;
import com.devflow.githubintegration.dto.GitHubCheckRunResponse;
import com.devflow.githubintegration.dto.GitHubCheckRunUpdateRequest;

import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class GitHubRepositoryService {

    private final GitHubInstallationTokenService tokenService;
    private final RestClient restClient;

    public GitHubRepositoryService(
            GitHubInstallationTokenService tokenService,
            RestClient.Builder restClientBuilder) {

        this.tokenService = tokenService;
        this.restClient = restClientBuilder.build();
    }

    public GitHubRepositoriesResponse getInstalledRepositories()
            throws java.io.IOException {

        InstallationTokenResponse token =
                tokenService.createInstallationToken();

        return restClient.get()
                .uri("https://api.github.com/installation/repositories")
                .headers(headers -> {
                    headers.setBearerAuth(token.token());
                    headers.setAccept(
                            java.util.List.of(
                                    MediaType.valueOf(
                                            "application/vnd.github+json"
                                    )
                            )
                    );
                    headers.set(
                            "X-GitHub-Api-Version",
                            "2022-11-28"
                    );
                })
                .retrieve()
                .body(GitHubRepositoriesResponse.class);
    }

    public java.util.List<com.devflow.githubintegration.dto.GitHubBranchResponse>
            getRepositoryBranches(String owner, String repository)
            throws java.io.IOException {

        var token = tokenService.createInstallationToken();

        var branches = restClient.get()
                .uri(
                    "https://api.github.com/repos/{owner}/{repo}/branches?per_page=100",
                    owner,
                    repository
                )
                .headers(headers -> {
                    headers.setBearerAuth(token.token());
                    headers.set(
                        "Accept",
                        "application/vnd.github+json"
                    );
                    headers.set(
                        "X-GitHub-Api-Version",
                        "2022-11-28"
                    );
                })
                .retrieve()
                .body(
                    new org.springframework.core.ParameterizedTypeReference<
                        java.util.List<com.devflow.githubintegration.dto.GitHubBranchResponse>
                    >() {}
                );

        return branches == null ? java.util.List.of() : branches;
    }

    public java.util.List<com.devflow.githubintegration.dto.GitHubCommitResponse>
            getRepositoryCommits(String owner, String repository)
            throws java.io.IOException {

        var token = tokenService.createInstallationToken();

        var commits = restClient.get()
                .uri(
                    "https://api.github.com/repos/{owner}/{repo}/commits?per_page=100",
                    owner,
                    repository
                )
                .headers(headers -> {
                    headers.setBearerAuth(token.token());
                    headers.set(
                        "Accept",
                        "application/vnd.github+json"
                    );
                    headers.set(
                        "X-GitHub-Api-Version",
                        "2022-11-28"
                    );
                })
                .retrieve()
                .body(
                    new org.springframework.core.ParameterizedTypeReference<
                        java.util.List<com.devflow.githubintegration.dto.GitHubCommitResponse>
                    >() {}
                );

        return commits == null ? java.util.List.of() : commits;
    }
    
    public List<GitHubPullRequestResponse> getRepositoryPullRequests(
            String owner,
            String repository
    ) throws java.io.IOException {

        var token = tokenService.createInstallationToken();

        var pullRequests = restClient.get()
                .uri(
                    "https://api.github.com/repos/{owner}/{repo}/pulls?state=all&per_page=100",
                    owner,
                    repository
                )
                .headers(headers -> {
                    headers.setBearerAuth(token.token());
                    headers.set(
                        "Accept",
                        "application/vnd.github+json"
                    );
                    headers.set(
                        "X-GitHub-Api-Version",
                        "2022-11-28"
                    );
                })
                .retrieve()
                .body(
                    new org.springframework.core.ParameterizedTypeReference<
                        List<GitHubPullRequestResponse>
                    >() {}
                );

        return pullRequests == null ? List.of() : pullRequests;
    }

    public GitHubPullRequestDetailsResponse getPullRequestDetails(
            String owner,
            String repository,
            int pullNumber
    ) throws java.io.IOException {

        var token = tokenService.createInstallationToken();

        return restClient.get()
                .uri(
                    "https://api.github.com/repos/{owner}/{repo}/pulls/{pullNumber}",
                    owner,
                    repository,
                    pullNumber
                )
                .headers(headers -> {
                    headers.setBearerAuth(token.token());
                    headers.set(
                        "Accept",
                        "application/vnd.github+json"
                    );
                    headers.set(
                        "X-GitHub-Api-Version",
                        "2022-11-28"
                    );
                })
                .retrieve()
                .body(GitHubPullRequestDetailsResponse.class);
    }

    public List<GitHubPullRequestFileResponse> getPullRequestFiles(
            String owner,
            String repository,
            int pullNumber
    ) throws java.io.IOException {

        var token = tokenService.createInstallationToken();

        var files = restClient.get()
                .uri(
                    "https://api.github.com/repos/{owner}/{repo}/pulls/{pullNumber}/files?per_page=100",
                    owner,
                    repository,
                    pullNumber
                )
                .headers(headers -> {
                    headers.setBearerAuth(token.token());
                    headers.set(
                        "Accept",
                        "application/vnd.github+json"
                    );
                    headers.set(
                        "X-GitHub-Api-Version",
                        "2022-11-28"
                    );
                })
                .retrieve()
                .body(
                    new org.springframework.core.ParameterizedTypeReference<
                        List<GitHubPullRequestFileResponse>
                    >() {}
                );

        return files == null ? List.of() : files;
    }

    public List<GitHubPullRequestReviewResponse> getPullRequestReviews(
            String owner,
            String repository,
            int pullNumber
    ) throws java.io.IOException {

        var token = tokenService.createInstallationToken();

        var reviews = restClient.get()
                .uri(
                    "https://api.github.com/repos/{owner}/{repo}/pulls/{pullNumber}/reviews?per_page=100",
                    owner,
                    repository,
                    pullNumber
                )
                .headers(headers -> {
                    headers.setBearerAuth(token.token());
                    headers.set(
                        "Accept",
                        "application/vnd.github+json"
                    );
                    headers.set(
                        "X-GitHub-Api-Version",
                        "2022-11-28"
                    );
                })
                .retrieve()
                .body(
                    new org.springframework.core.ParameterizedTypeReference<
                        List<GitHubPullRequestReviewResponse>
                    >() {}
                );

        return reviews == null ? List.of() : reviews;
    }

    public List<GitHubPullRequestCommentResponse> getPullRequestComments(
            String owner,
            String repository,
            int pullNumber
    ) throws java.io.IOException {

        var token = tokenService.createInstallationToken();

        var comments = restClient.get()
                .uri(
                    "https://api.github.com/repos/{owner}/{repo}/pulls/{pullNumber}/comments?per_page=100",
                    owner,
                    repository,
                    pullNumber
                )
                .headers(headers -> {
                    headers.setBearerAuth(token.token());
                    headers.set(
                        "Accept",
                        "application/vnd.github+json"
                    );
                    headers.set(
                        "X-GitHub-Api-Version",
                        "2022-11-28"
                    );
                })
                .retrieve()
                .body(
                    new org.springframework.core.ParameterizedTypeReference<
                        List<GitHubPullRequestCommentResponse>
                    >() {}
                );

        return comments == null ? List.of() : comments;
    }

    public GitHubCheckRunResponse createCheckRun(
            String owner,
            String repository,
            GitHubCheckRunRequest request
    ) throws java.io.IOException {

        var token = tokenService.createInstallationToken();

        return restClient.post()
                .uri(
                    "https://api.github.com/repos/{owner}/{repo}/check-runs",
                    owner,
                    repository
                )
                .headers(headers -> {
                    headers.setBearerAuth(token.token());
                    headers.set(
                        "Accept",
                        "application/vnd.github+json"
                    );
                    headers.set(
                        "X-GitHub-Api-Version",
                        "2022-11-28"
                    );
                })
                .body(request)
                .retrieve()
                .body(GitHubCheckRunResponse.class);
    }

    public GitHubCheckRunResponse updateCheckRun(
            String owner,
            String repository,
            long checkRunId,
            GitHubCheckRunUpdateRequest request
    ) throws java.io.IOException {

        var token = tokenService.createInstallationToken();

        return restClient.patch()
                .uri(
                    "https://api.github.com/repos/{owner}/{repo}/check-runs/{checkRunId}",
                    owner,
                    repository,
                    checkRunId
                )
                .headers(headers -> {
                    headers.setBearerAuth(token.token());
                    headers.set(
                        "Accept",
                        "application/vnd.github+json"
                    );
                    headers.set(
                        "X-GitHub-Api-Version",
                        "2022-11-28"
                    );
                })
                .body(request)
                .retrieve()
                .body(GitHubCheckRunResponse.class);
    }

}
