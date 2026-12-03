package com.devflow.aireview.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.devflow.aireview.enums.ReviewStatus;

public class PullRequestReviewResponseDto {

    private UUID reviewId;

    private String repositoryFullName;

    private Integer pullRequestNumber;

    private String headCommitSha;

    private ReviewStatus status;

    private String provider;

    private String model;

    private String summary;

    private List<ReviewFindingDto> findings;

    private Instant createdAt;

    private Instant completedAt;

    public PullRequestReviewResponseDto() {
    }

    public UUID getReviewId() {
        return reviewId;
    }

    public void setReviewId(UUID reviewId) {
        this.reviewId = reviewId;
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

    public String getHeadCommitSha() {
        return headCommitSha;
    }

    public void setHeadCommitSha(String headCommitSha) {
        this.headCommitSha = headCommitSha;
    }

    public ReviewStatus getStatus() {
        return status;
    }

    public void setStatus(ReviewStatus status) {
        this.status = status;
    }

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public List<ReviewFindingDto> getFindings() {
        return findings;
    }

    public void setFindings(List<ReviewFindingDto> findings) {
        this.findings = findings;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(Instant completedAt) {
        this.completedAt = completedAt;
    }
}