
package com.devflow.notification.dto;

import java.util.UUID;

import com.devflow.notification.entity.NotificationType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateNotificationRequest(

        @NotNull
        UUID recipientId,

        UUID actorId,

        @NotNull
        NotificationType type,

        @NotBlank
        @Size(max = 200)
        String title,

        @NotBlank
        @Size(max = 1000)
        String message,

        UUID organizationId,

        UUID projectId,

        UUID taskId
) {
}
