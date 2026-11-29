package com.devflow.notification.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import com.devflow.notification.entity.NotificationType;

public record NotificationResponse(
        UUID id,
        UUID recipientId,
        UUID actorId,
        NotificationType type,
        String title,
        String message,
        UUID organizationId,
        UUID projectId,
        UUID taskId,
        boolean read,
        LocalDateTime readAt,
        LocalDateTime createdAt
) {
}