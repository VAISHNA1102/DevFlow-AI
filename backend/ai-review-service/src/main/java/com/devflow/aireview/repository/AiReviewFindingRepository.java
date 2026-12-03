package com.devflow.aireview.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.devflow.aireview.entity.AiReviewFinding;

public interface AiReviewFindingRepository
        extends JpaRepository<AiReviewFinding, UUID> {

    List<AiReviewFinding> findByReview_IdOrderByCreatedAtAsc(UUID reviewId);

    long countByReview_Id(UUID reviewId);
}