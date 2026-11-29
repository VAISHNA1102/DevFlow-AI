package com.devflow.organization.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import com.devflow.organization.dto.CreateNotificationRequest;

@FeignClient(name = "notification-service")
public interface NotificationClient {

    @PostMapping("/api/v1/internal/notifications")
    void createNotification(
            @RequestHeader("X-Internal-Api-Key") String apiKey,
            @RequestBody CreateNotificationRequest request
    );
}