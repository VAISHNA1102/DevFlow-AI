package com.devflow.aireview.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.devflow.aireview.entity.AiReview;
import com.devflow.aireview.enums.ReviewStatus;

public interface AiReviewRepository extends JpaRepository<AiReview, UUID> {

    Optional<AiReview> findByRepositoryFullNameAndPullRequestNumberAndHeadCommitSha(
            String repositoryFullName,
            Integer pullRequestNumber,
            String headCommitSha);

    List<AiReview> findByRepositoryFullNameAndPullRequestNumberOrderByCreatedAtDesc(
            String repositoryFullName,
            Integer pullRequestNumber);

    List<AiReview> findByStatus(ReviewStatus status);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE AiReview r
            SET r.status = :inProgress,
                r.provider = :provider,
                r.model = :model,
                r.summary = null,
                r.errorMessage = null,
                r.completedAt = null
            WHERE r.id = :reviewId
              AND r.status = :failed
            """)
    int claimFailedReview(
            @Param("reviewId") UUID reviewId,
            @Param("failed") ReviewStatus failed,
            @Param("inProgress") ReviewStatus inProgress,
            @Param("provider") String provider,
            @Param("model") String model);
}