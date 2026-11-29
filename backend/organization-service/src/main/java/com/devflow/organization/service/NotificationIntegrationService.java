package com.devflow.organization.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.devflow.organization.client.NotificationClient;
import com.devflow.organization.dto.CreateNotificationRequest;

@Service
public class NotificationIntegrationService {

    private static final Logger logger =
            LoggerFactory.getLogger(NotificationIntegrationService.class);

    private final NotificationClient notificationClient;

    @Value("${internal.api-key}")
    private String internalApiKey;

    public NotificationIntegrationService(
            NotificationClient notificationClient) {
        this.notificationClient = notificationClient;
    }

    public void sendNotification(CreateNotificationRequest request) {
        try {
            notificationClient.createNotification(
                    internalApiKey,
                    request
            );
        } catch (Exception exception) {
            logger.error(
                    "Failed to send notification to Notification Service",
                    exception
            );
        }
    }
}