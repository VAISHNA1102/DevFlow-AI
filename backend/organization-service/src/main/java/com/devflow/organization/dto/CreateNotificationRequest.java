package com.devflow.organization.dto;

import java.util.UUID;

public record CreateNotificationRequest(
        UUID recipientId,
        UUID actorId,
        String type,
        String title,
        String message,
        UUID organizationId,
        UUID projectId,
        UUID taskId
) {
}