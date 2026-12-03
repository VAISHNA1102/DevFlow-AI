package com.devflow.aireview.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.devflow.aireview.dto.AiReviewResultDto;
import com.devflow.aireview.dto.PullRequestReviewRequestDto;
import com.devflow.aireview.dto.PullRequestReviewResponseDto;
import com.devflow.aireview.entity.AiReview;
import com.devflow.aireview.enums.ReviewStatus;
import com.devflow.aireview.exception.ReviewAlreadyInProgressException;
import com.devflow.aireview.service.provider.AiReviewProvider;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class AiReviewOrchestrationServiceTest {

    @Mock
    private AiReviewProvider aiReviewProvider;

    @Mock
    private AiReviewPersistenceService persistenceService;

    @InjectMocks
    private AiReviewOrchestrationService orchestrationService;

    private PullRequestReviewRequestDto request;

    @BeforeEach
    void setUp() {
        request = new PullRequestReviewRequestDto();
        request.setRepositoryFullName("VAISHNA1102/DevFlow-AI");
        request.setPullRequestNumber(2);
        request.setHeadCommitSha("test-commit-sha");
    }

    @Test
    void shouldCreateAndCompleteNewReview() {
        UUID reviewId = UUID.randomUUID();

        AiReview inProgressReview = createReview(reviewId, ReviewStatus.IN_PROGRESS);
        AiReview completedReview = createReview(reviewId, ReviewStatus.COMPLETED);

        AiReviewResultDto result = createResult();

        when(persistenceService.findExistingReview(
                request.getRepositoryFullName(),
                request.getPullRequestNumber(),
                request.getHeadCommitSha()))
                .thenReturn(Optional.empty());

        when(aiReviewProvider.getProviderName()).thenReturn("openai");
        when(aiReviewProvider.getModelName()).thenReturn("gpt-4o-mini");

        when(persistenceService.createReview(request, "openai", "gpt-4o-mini"))
                .thenReturn(inProgressReview);

        when(aiReviewProvider.reviewPullRequest(request)).thenReturn(result);

        when(persistenceService.completeReview(reviewId, result))
                .thenReturn(completedReview);

        PullRequestReviewResponseDto response =
                orchestrationService.reviewPullRequest(request);

        assertEquals(reviewId, response.getReviewId());
        assertEquals(ReviewStatus.COMPLETED, response.getStatus());

        verify(aiReviewProvider).reviewPullRequest(request);
    }

    @Test
    void shouldReturnExistingCompletedReviewWithoutCallingProvider() {
        UUID reviewId = UUID.randomUUID();
        AiReview completedReview = createReview(reviewId, ReviewStatus.COMPLETED);

        when(persistenceService.findExistingReview(
                request.getRepositoryFullName(),
                request.getPullRequestNumber(),
                request.getHeadCommitSha()))
                .thenReturn(Optional.of(completedReview));

        when(persistenceService.getFindings(reviewId)).thenReturn(List.of());

        PullRequestReviewResponseDto response =
                orchestrationService.reviewPullRequest(request);

        assertEquals(reviewId, response.getReviewId());
        assertEquals(ReviewStatus.COMPLETED, response.getStatus());

        verify(aiReviewProvider, never()).reviewPullRequest(any());
    }

    @Test
    void shouldRejectReviewAlreadyInProgress() {
        AiReview inProgressReview =
                createReview(UUID.randomUUID(), ReviewStatus.IN_PROGRESS);

        when(persistenceService.findExistingReview(
                request.getRepositoryFullName(),
                request.getPullRequestNumber(),
                request.getHeadCommitSha()))
                .thenReturn(Optional.of(inProgressReview));

        assertThrows(
                ReviewAlreadyInProgressException.class,
                () -> orchestrationService.reviewPullRequest(request));

        verify(aiReviewProvider, never()).reviewPullRequest(any());
    }

    @Test
    void shouldRetryFailedReviewAndCompleteIt() {
        UUID reviewId = UUID.randomUUID();

        AiReview failedReview = createReview(reviewId, ReviewStatus.FAILED);
        AiReview retriedReview = createReview(reviewId, ReviewStatus.IN_PROGRESS);
        AiReview completedReview = createReview(reviewId, ReviewStatus.COMPLETED);

        AiReviewResultDto result = createResult();

        when(persistenceService.findExistingReview(
                request.getRepositoryFullName(),
                request.getPullRequestNumber(),
                request.getHeadCommitSha()))
                .thenReturn(Optional.of(failedReview));

        when(aiReviewProvider.getProviderName()).thenReturn("openai");
        when(aiReviewProvider.getModelName()).thenReturn("gpt-4o-mini");

        when(persistenceService.retryFailedReview(
                reviewId, "openai", "gpt-4o-mini"))
                .thenReturn(retriedReview);

        when(aiReviewProvider.reviewPullRequest(request)).thenReturn(result);

        when(persistenceService.completeReview(reviewId, result))
                .thenReturn(completedReview);

        PullRequestReviewResponseDto response =
                orchestrationService.reviewPullRequest(request);

        assertEquals(reviewId, response.getReviewId());
        assertEquals(ReviewStatus.COMPLETED, response.getStatus());

        verify(persistenceService).retryFailedReview(
                reviewId, "openai", "gpt-4o-mini");
        verify(aiReviewProvider).reviewPullRequest(request);
    }

    @Test
    void shouldMarkReviewAsFailedWhenProviderThrowsException() {
        UUID reviewId = UUID.randomUUID();

        AiReview inProgressReview =
                createReview(reviewId, ReviewStatus.IN_PROGRESS);

        when(persistenceService.findExistingReview(
                request.getRepositoryFullName(),
                request.getPullRequestNumber(),
                request.getHeadCommitSha()))
                .thenReturn(Optional.empty());

        when(aiReviewProvider.getProviderName()).thenReturn("openai");
        when(aiReviewProvider.getModelName()).thenReturn("gpt-4o-mini");

        when(persistenceService.createReview(request, "openai", "gpt-4o-mini"))
                .thenReturn(inProgressReview);

        when(aiReviewProvider.reviewPullRequest(request))
                .thenThrow(new RuntimeException("Provider unavailable"));

        assertThrows(
                IllegalStateException.class,
                () -> orchestrationService.reviewPullRequest(request));

        verify(persistenceService).failReview(
                reviewId, "AI review processing failed");
    }

    private AiReview createReview(UUID id, ReviewStatus status) {
        AiReview review = new AiReview();

        ReflectionTestUtils.setField(review, "id", id);

        review.setRepositoryFullName("VAISHNA1102/DevFlow-AI");
        review.setPullRequestNumber(2);
        review.setHeadCommitSha("test-commit-sha");
        review.setStatus(status);
        review.setProvider("openai");
        review.setModel("gpt-4o-mini");

        return review;
    }

    private AiReviewResultDto createResult() {
        AiReviewResultDto result = new AiReviewResultDto();
        result.setSummary("No significant issues found.");
        result.setFindings(List.of());
        return result;
    }
}
