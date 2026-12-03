
package com.devflow.aireview.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.dao.DataIntegrityViolationException;

import com.devflow.aireview.dto.AiReviewResultDto;
import com.devflow.aireview.dto.PullRequestReviewRequestDto;
import com.devflow.aireview.dto.PullRequestReviewResponseDto;
import com.devflow.aireview.dto.ReviewFindingDto;
import com.devflow.aireview.entity.AiReview;
import com.devflow.aireview.entity.AiReviewFinding;
import com.devflow.aireview.enums.ReviewStatus;
import com.devflow.aireview.service.provider.AiReviewProvider;
import com.devflow.aireview.exception.ReviewAlreadyInProgressException;

@Service
public class AiReviewOrchestrationService {

    private final AiReviewProvider aiReviewProvider;
    private final AiReviewPersistenceService persistenceService;

    public AiReviewOrchestrationService(
            AiReviewProvider aiReviewProvider,
            AiReviewPersistenceService persistenceService) {
        this.aiReviewProvider = aiReviewProvider;
        this.persistenceService = persistenceService;
    }

    public PullRequestReviewResponseDto reviewPullRequest(
            PullRequestReviewRequestDto request) {
        AiReview review;
        boolean newlyCreated = false;

        Optional<AiReview> existingReview = persistenceService.findExistingReview(
                request.getRepositoryFullName(),
                request.getPullRequestNumber(),
                request.getHeadCommitSha());

        if (existingReview.isPresent()) {
            review = existingReview.get();
        } else {
            try {
                review = persistenceService.createReview(
                        request,
                        aiReviewProvider.getProviderName(),
                        aiReviewProvider.getModelName());

                newlyCreated = true;

            } catch (DataIntegrityViolationException exception) {
                // Another request may have created the same review concurrently.
                review = persistenceService.findExistingReview(
                        request.getRepositoryFullName(),
                        request.getPullRequestNumber(),
                        request.getHeadCommitSha()).orElseThrow(() -> exception);
            }
        }

        if (review.getStatus() == ReviewStatus.COMPLETED) {
            List<ReviewFindingDto> findings = persistenceService.getFindings(review.getId())
                    .stream()
                    .map(this::toFindingDto)
                    .toList();

            return buildResponse(review, findings);
        }

        if (review.getStatus() == ReviewStatus.IN_PROGRESS && !newlyCreated) {
            throw new ReviewAlreadyInProgressException(
                    "A review for this pull request commit is already in progress");
        }

        if (review.getStatus() == ReviewStatus.FAILED) {
            review = persistenceService.retryFailedReview(
                    review.getId(),
                    aiReviewProvider.getProviderName(),
                    aiReviewProvider.getModelName());
        }

        try {
            AiReviewResultDto result = aiReviewProvider.reviewPullRequest(request);

            AiReview completedReview = persistenceService.completeReview(
                    review.getId(),
                    result);

            return buildResponse(
                    completedReview,
                    result.getFindings());

        } catch (Exception exception) {
            persistenceService.failReview(
                    review.getId(),
                    "AI review processing failed");

            throw new IllegalStateException(
                    "Failed to process pull request review",
                    exception);
        }
    }

    private ReviewFindingDto toFindingDto(AiReviewFinding finding) {
        ReviewFindingDto dto = new ReviewFindingDto();

        dto.setFilePath(finding.getFilePath());
        dto.setLineStart(finding.getLineStart());
        dto.setLineEnd(finding.getLineEnd());
        dto.setSeverity(finding.getSeverity());
        dto.setCategory(finding.getCategory());
        dto.setTitle(finding.getTitle());
        dto.setDescription(finding.getDescription());
        dto.setSuggestion(finding.getSuggestion());
        dto.setCodeSnippet(finding.getCodeSnippet());

        return dto;
    }

    private PullRequestReviewResponseDto buildResponse(
            AiReview review,
            List<ReviewFindingDto> findings) {
        PullRequestReviewResponseDto response = new PullRequestReviewResponseDto();

        response.setReviewId(review.getId());
        response.setRepositoryFullName(review.getRepositoryFullName());
        response.setPullRequestNumber(review.getPullRequestNumber());
        response.setHeadCommitSha(review.getHeadCommitSha());
        response.setStatus(review.getStatus());
        response.setProvider(review.getProvider());
        response.setModel(review.getModel());
        response.setSummary(review.getSummary());
        response.setFindings(findings);
        response.setCreatedAt(review.getCreatedAt());
        response.setCompletedAt(review.getCompletedAt());

        return response;
    }
}
