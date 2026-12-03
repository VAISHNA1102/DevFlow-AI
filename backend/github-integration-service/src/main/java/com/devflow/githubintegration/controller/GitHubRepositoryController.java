package com.devflow.githubintegration.controller;

import com.devflow.githubintegration.dto.GitHubRepositoriesResponse;
import com.devflow.githubintegration.dto.GitHubPullRequestResponse;
import com.devflow.githubintegration.dto.GitHubPullRequestDetailsResponse;
import com.devflow.githubintegration.service.GitHubRepositoryService;
import com.devflow.githubintegration.dto.GitHubPullRequestReviewResponse;
import com.devflow.githubintegration.dto.GitHubPullRequestFileResponse;
import com.devflow.githubintegration.dto.GitHubPullRequestCommentResponse;
import com.devflow.githubintegration.dto.GitHubCheckRunRequest;
import com.devflow.githubintegration.dto.GitHubCheckRunResponse;
import com.devflow.githubintegration.dto.GitHubCheckRunUpdateRequest;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PatchMapping;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/v1/github")
public class GitHubRepositoryController {

    private final GitHubRepositoryService repositoryService;

    public GitHubRepositoryController(
            GitHubRepositoryService repositoryService) {
        this.repositoryService = repositoryService;
    }

    @GetMapping("/repositories")
    public ResponseEntity<GitHubRepositoriesResponse> getRepositories()
            throws IOException {

        return ResponseEntity.ok(
                repositoryService.getInstalledRepositories()
        );
    }

    @GetMapping("/repositories/{owner}/{repository}/branches")
    public ResponseEntity<java.util.List<com.devflow.githubintegration.dto.GitHubBranchResponse>>
            getRepositoryBranches(
                    @PathVariable String owner,
                    @PathVariable String repository)
            throws IOException {

        return ResponseEntity.ok(
                repositoryService.getRepositoryBranches(owner, repository)
        );
    }

    @GetMapping("/repositories/{owner}/{repository}/commits")
    public ResponseEntity<java.util.List<com.devflow.githubintegration.dto.GitHubCommitResponse>>
            getRepositoryCommits(
                    @PathVariable String owner,
                    @PathVariable String repository)
            throws IOException {

        return ResponseEntity.ok(
                repositoryService.getRepositoryCommits(owner, repository)
        );
    }

    @GetMapping("/repositories/{owner}/{repository}/pulls")
    public ResponseEntity<List<GitHubPullRequestResponse>> getRepositoryPullRequests(
            @PathVariable String owner,
            @PathVariable String repository
    ) throws IOException {

        return ResponseEntity.ok(
                repositoryService.getRepositoryPullRequests(owner, repository)
        );
    }

    @GetMapping("/repositories/{owner}/{repository}/pulls/{pullNumber}")
    public ResponseEntity<GitHubPullRequestDetailsResponse> getPullRequestDetails(
            @PathVariable String owner,
            @PathVariable String repository,
            @PathVariable int pullNumber
    ) throws IOException {

        return ResponseEntity.ok(
                repositoryService.getPullRequestDetails(
                        owner,
                        repository,
                        pullNumber
                )
        );
    }

    @GetMapping("/repositories/{owner}/{repository}/pulls/{pullNumber}/files")
    public ResponseEntity<List<GitHubPullRequestFileResponse>> getPullRequestFiles(
            @PathVariable String owner,
            @PathVariable String repository,
            @PathVariable int pullNumber
    ) throws IOException {

        return ResponseEntity.ok(
                repositoryService.getPullRequestFiles(
                        owner,
                        repository,
                        pullNumber
                )
        );
    }

    @GetMapping("/repositories/{owner}/{repository}/pulls/{pullNumber}/reviews")
    public ResponseEntity<List<GitHubPullRequestReviewResponse>> getPullRequestReviews(
            @PathVariable String owner,
            @PathVariable String repository,
            @PathVariable int pullNumber
    ) throws IOException {

        return ResponseEntity.ok(
                repositoryService.getPullRequestReviews(
                        owner,
                        repository,
                        pullNumber
                )
        );
    }

    @GetMapping("/repositories/{owner}/{repository}/pulls/{pullNumber}/comments")
    public ResponseEntity<List<GitHubPullRequestCommentResponse>> getPullRequestComments(
            @PathVariable String owner,
            @PathVariable String repository,
            @PathVariable int pullNumber
    ) throws IOException {

        return ResponseEntity.ok(
                repositoryService.getPullRequestComments(
                        owner,
                        repository,
                        pullNumber
                )
        );
    }

    @PostMapping("/repositories/{owner}/{repository}/check-runs")
    public ResponseEntity<GitHubCheckRunResponse> createCheckRun(
            @PathVariable String owner,
            @PathVariable String repository,
            @RequestBody GitHubCheckRunRequest request
    ) throws IOException {

        return ResponseEntity.ok(
                repositoryService.createCheckRun(
                        owner,
                        repository,
                        request
                )
        );
    }

    @PatchMapping("/repositories/{owner}/{repository}/check-runs/{checkRunId}")
    public ResponseEntity<GitHubCheckRunResponse> updateCheckRun(
            @PathVariable String owner,
            @PathVariable String repository,
            @PathVariable long checkRunId,
            @RequestBody GitHubCheckRunUpdateRequest request
    ) throws IOException {

        return ResponseEntity.ok(
                repositoryService.updateCheckRun(
                        owner,
                        repository,
                        checkRunId,
                        request
                )
        );
    }

}
