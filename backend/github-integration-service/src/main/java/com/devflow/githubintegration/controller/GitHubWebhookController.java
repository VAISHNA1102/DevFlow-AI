
package com.devflow.githubintegration.controller;

import com.devflow.githubintegration.service.GitHubWebhookEventService;
import com.devflow.githubintegration.service.GitHubWebhookSignatureService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/github/webhooks")
public class GitHubWebhookController {

    private final GitHubWebhookSignatureService signatureService;
    private final GitHubWebhookEventService eventService;
    private final ObjectMapper objectMapper;

    public GitHubWebhookController(
            GitHubWebhookSignatureService signatureService,
            GitHubWebhookEventService eventService,
            ObjectMapper objectMapper
    ) {
        this.signatureService = signatureService;
        this.eventService = eventService;
        this.objectMapper = objectMapper;
    }

    @PostMapping
    public ResponseEntity<String> receiveWebhook(
            @RequestHeader(
                    value = "X-Hub-Signature-256",
                    required = false
            ) String signature,

            @RequestHeader(
                    value = "X-GitHub-Event",
                    required = false
            ) String event,

            @RequestHeader(
                    value = "X-GitHub-Delivery",
                    required = false
            ) String deliveryId,

            @RequestBody String payload
    ) {

        // Step 1: Verify webhook signature
        if (!signatureService.isValidSignature(payload, signature)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid webhook signature");
        }

        // Step 2: Validate required headers
        if (event == null || event.isBlank()) {
            return ResponseEntity.badRequest()
                    .body("Missing GitHub event header");
        }

        if (deliveryId == null || deliveryId.isBlank()) {
            return ResponseEntity.badRequest()
                    .body("Missing GitHub delivery ID");
        }

        try {
            // Step 3: Parse JSON payload
            JsonNode root = objectMapper.readTree(payload);

            if (root == null || !root.isObject()) {
                return ResponseEntity.badRequest()
                        .body("Invalid webhook JSON payload");
            }

            // Step 4: Validate Pull Request payload
            if ("pull_request".equals(event)) {

                JsonNode pullRequest = root.path("pull_request");
                JsonNode repository = root.path("repository");

                if (!pullRequest.isObject()
                        || !repository.isObject()
                        || !pullRequest.path("head").isObject()
                        || !pullRequest.path("base").isObject()) {

                    return ResponseEntity.badRequest()
                            .body("Invalid pull request payload");
                }
            }

            // Step 5: Save event in PostgreSQL
            boolean saved = eventService.saveWebhookEvent(
                    deliveryId,
                    event,
                    root
            );

            if (!saved) {
                return ResponseEntity.ok(
                        "Duplicate webhook delivery ignored"
                );
            }

            System.out.println("Webhook event saved successfully.");
            System.out.println("Event: " + event);
            System.out.println("Delivery ID: " + deliveryId);

            return ResponseEntity.ok(
                    "Webhook received and saved successfully"
            );

        } catch (Exception exception) {

            System.err.println(
                    "Failed to process webhook: "
                            + exception.getMessage()
            );

            return ResponseEntity.badRequest()
                    .body("Failed to process webhook payload");
        }
    }
}
