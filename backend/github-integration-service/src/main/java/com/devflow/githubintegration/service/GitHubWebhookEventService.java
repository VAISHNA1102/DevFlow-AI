
package com.devflow.githubintegration.service;

import org.springframework.stereotype.Service;
import com.devflow.githubintegration.entity.GitHubWebhookEvent;
import com.devflow.githubintegration.repository.GitHubWebhookEventRepository;
import com.fasterxml.jackson.databind.JsonNode;

@Service
public class GitHubWebhookEventService {

    private final GitHubWebhookEventRepository eventRepository;

    public GitHubWebhookEventService(
            GitHubWebhookEventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    public boolean saveWebhookEvent(
            String deliveryId,
            String eventType,
            JsonNode payload) {
        // Prevent duplicate webhook deliveries
        if (eventRepository.existsByDeliveryId(deliveryId)) {
            return false;
        }

        GitHubWebhookEvent event = new GitHubWebhookEvent();

        event.setDeliveryId(deliveryId);
        event.setEventType(eventType);
        event.setAction(payload.path("action").asText(null));
        event.setPayload(payload);

        // Extract repository details
        JsonNode repository = payload.path("repository");

        if (!repository.isMissingNode()) {
            event.setRepositoryFullName(
                    repository.path("full_name").asText(null));
        }

        // Extract sender details
        JsonNode sender = payload.path("sender");

        if (!sender.isMissingNode()) {
            event.setSenderLogin(
                    sender.path("login").asText(null));
        }

        // Extract Pull Request details when applicable
        if ("pull_request".equals(eventType)) {

            JsonNode pullRequest = payload.path("pull_request");

            if (!pullRequest.isMissingNode()) {
                event.setPullRequestNumber(
                        pullRequest.path("number").isNumber()
                                ? pullRequest.path("number").asInt()
                                : null);

                event.setPullRequestTitle(
                        pullRequest.path("title").asText(null));

                event.setPullRequestUrl(
                        pullRequest.path("html_url").asText(null));

                event.setSenderLogin(
                        pullRequest.path("user")
                                .path("login").asText(null));

                event.setSourceBranch(
                        pullRequest.path("head")
                                .path("ref").asText(null));

                event.setTargetBranch(
                        pullRequest.path("base")
                                .path("ref").asText(null));

                event.setHeadCommitSha(
                        pullRequest.path("head")
                                .path("sha").asText(null));
            }
        }

        try {
            eventRepository.save(event);
            return true;

        } catch (org.springframework.dao.DataIntegrityViolationException exception) {

            // Another request may have saved this delivery simultaneously.
            if (eventRepository.existsByDeliveryId(deliveryId)) {
                return false;
            }

            // Re-throw if the failure was caused by something else.
            throw exception;
        }
    }
}
