package com.devflow.aireview.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.devflow.aireview.dto.PullRequestReviewRequestDto;
import com.devflow.aireview.dto.PullRequestReviewResponseDto;
import com.devflow.aireview.service.AiReviewOrchestrationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/ai-reviews")
public class AiReviewController {

    private final AiReviewOrchestrationService orchestrationService;

    public AiReviewController(
            AiReviewOrchestrationService orchestrationService
    ) {
        this.orchestrationService = orchestrationService;
    }

    @PostMapping("/pull-request")
    public ResponseEntity<PullRequestReviewResponseDto> reviewPullRequest(
            @Valid @RequestBody PullRequestReviewRequestDto request
    ) {
        PullRequestReviewResponseDto response =
                orchestrationService.reviewPullRequest(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
}