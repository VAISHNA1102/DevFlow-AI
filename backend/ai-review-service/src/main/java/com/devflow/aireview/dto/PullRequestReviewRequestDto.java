package com.devflow.aireview.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class PullRequestReviewRequestDto {

    @NotBlank
    private String repositoryFullName;

    @NotNull
    @Positive
    private Integer pullRequestNumber;

    private String pullRequestTitle;

    private String pullRequestUrl;

    @NotBlank
    private String headCommitSha;

    private String baseCommitSha;

    private String sourceBranch;

    private String targetBranch;

    @NotEmpty
    @Size(max = 100, message = "A review cannot contain more than 100 changed files")
    private List<@NotNull @Valid ChangedFileDto> changedFiles;

    public PullRequestReviewRequestDto() {
    }

    public String getRepositoryFullName() {
        return repositoryFullName;
    }

    public void setRepositoryFullName(String repositoryFullName) {
        this.repositoryFullName = repositoryFullName;
    }

    public Integer getPullRequestNumber() {
        return pullRequestNumber;
    }

    public void setPullRequestNumber(Integer pullRequestNumber) {
        this.pullRequestNumber = pullRequestNumber;
    }

    public String getPullRequestTitle() {
        return pullRequestTitle;
    }

    public void setPullRequestTitle(String pullRequestTitle) {
        this.pullRequestTitle = pullRequestTitle;
    }

    public String getPullRequestUrl() {
        return pullRequestUrl;
    }

    public void setPullRequestUrl(String pullRequestUrl) {
        this.pullRequestUrl = pullRequestUrl;
    }

    public String getHeadCommitSha() {
        return headCommitSha;
    }

    public void setHeadCommitSha(String headCommitSha) {
        this.headCommitSha = headCommitSha;
    }

    public String getBaseCommitSha() {
        return baseCommitSha;
    }

    public void setBaseCommitSha(String baseCommitSha) {
        this.baseCommitSha = baseCommitSha;
    }

    public String getSourceBranch() {
        return sourceBranch;
    }

    public void setSourceBranch(String sourceBranch) {
        this.sourceBranch = sourceBranch;
    }

    public String getTargetBranch() {
        return targetBranch;
    }

    public void setTargetBranch(String targetBranch) {
        this.targetBranch = targetBranch;
    }

    public List<ChangedFileDto> getChangedFiles() {
        return changedFiles;
    }

    public void setChangedFiles(List<ChangedFileDto> changedFiles) {
        this.changedFiles = changedFiles;
    }
}