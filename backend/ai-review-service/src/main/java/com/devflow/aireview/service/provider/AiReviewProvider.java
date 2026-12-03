package com.devflow.aireview.service.provider;

import com.devflow.aireview.dto.AiReviewResultDto;
import com.devflow.aireview.dto.PullRequestReviewRequestDto;

public interface AiReviewProvider {

    AiReviewResultDto reviewPullRequest(
            PullRequestReviewRequestDto request
    );

    String getProviderName();

    String getModelName();
}