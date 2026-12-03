package com.devflow.aireview.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.devflow.aireview.dto.AiReviewResultDto;
import com.devflow.aireview.dto.PullRequestReviewRequestDto;
import com.devflow.aireview.dto.ReviewFindingDto;
import com.devflow.aireview.entity.AiReview;
import com.devflow.aireview.entity.AiReviewFinding;
import com.devflow.aireview.enums.ReviewStatus;
import com.devflow.aireview.repository.AiReviewFindingRepository;
import com.devflow.aireview.repository.AiReviewRepository;

@Service
public class AiReviewPersistenceService {

    private final AiReviewRepository reviewRepository;
    private final AiReviewFindingRepository findingRepository;

    public AiReviewPersistenceService(
            AiReviewRepository reviewRepository,
            AiReviewFindingRepository findingRepository) {
        this.reviewRepository = reviewRepository;
        this.findingRepository = findingRepository;
    }

    @Transactional
    public AiReview createReview(
            PullRequestReviewRequestDto request,
            String provider,
            String model) {
        AiReview review = new AiReview();

        review.setRepositoryFullName(request.getRepositoryFullName());
        review.setPullRequestNumber(request.getPullRequestNumber());
        review.setPullRequestTitle(request.getPullRequestTitle());
        review.setPullRequestUrl(request.getPullRequestUrl());
        review.setHeadCommitSha(request.getHeadCommitSha());
        review.setBaseCommitSha(request.getBaseCommitSha());
        review.setSourceBranch(request.getSourceBranch());
        review.setTargetBranch(request.getTargetBranch());

        review.setProvider(provider);
        review.setModel(model);
        review.setStatus(ReviewStatus.IN_PROGRESS);

        return reviewRepository.save(review);
    }

    @Transactional
    public AiReview completeReview(
            UUID reviewId,
            AiReviewResultDto result) {
        AiReview review = getReview(reviewId);

        review.setSummary(result.getSummary());
        review.setStatus(ReviewStatus.COMPLETED);
        review.setCompletedAt(Instant.now());

        List<AiReviewFinding> findings = new ArrayList<>();

        for (ReviewFindingDto findingDto : result.getFindings()) {
            AiReviewFinding finding = new AiReviewFinding();

            finding.setReview(review);
            finding.setFilePath(findingDto.getFilePath());
            finding.setLineStart(findingDto.getLineStart());
            finding.setLineEnd(findingDto.getLineEnd());
            finding.setSeverity(findingDto.getSeverity());
            finding.setCategory(findingDto.getCategory());
            finding.setTitle(findingDto.getTitle());
            finding.setDescription(findingDto.getDescription());
            finding.setSuggestion(findingDto.getSuggestion());
            finding.setCodeSnippet(findingDto.getCodeSnippet());

            findings.add(finding);
        }

        findingRepository.saveAll(findings);

        return reviewRepository.save(review);
    }

    @Transactional
    public void failReview(UUID reviewId, String errorMessage) {
        AiReview review = getReview(reviewId);

        review.setStatus(ReviewStatus.FAILED);
        review.setErrorMessage(errorMessage);

        reviewRepository.save(review);
    }

    @Transactional(readOnly = true)
    public Optional<AiReview> findExistingReview(
            String repositoryFullName,
            Integer pullRequestNumber,
            String headCommitSha) {
        return reviewRepository
                .findByRepositoryFullNameAndPullRequestNumberAndHeadCommitSha(
                        repositoryFullName,
                        pullRequestNumber,
                        headCommitSha);
    }

    @Transactional(readOnly = true)
    public List<AiReviewFinding> getFindings(UUID reviewId) {
        return findingRepository.findByReview_IdOrderByCreatedAtAsc(reviewId);
    }

    @Transactional
    public AiReview retryFailedReview(
            UUID reviewId,
            String provider,
            String model) {
        int updatedRows = reviewRepository.claimFailedReview(
                reviewId,
                ReviewStatus.FAILED,
                ReviewStatus.IN_PROGRESS,
                provider,
                model);

        if (updatedRows != 1) {
            throw new IllegalStateException(
                    "Review is no longer in FAILED status and cannot be retried");
        }

        List<AiReviewFinding> existingFindings = findingRepository.findByReview_IdOrderByCreatedAtAsc(reviewId);

        findingRepository.deleteAll(existingFindings);

        return getReview(reviewId);
    }

    @Transactional(readOnly = true)
    public AiReview getReview(UUID reviewId) {
        return reviewRepository.findById(reviewId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "AI review not found: " + reviewId));
    }
}