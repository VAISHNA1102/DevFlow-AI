package com.devflow.notification.service;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.devflow.notification.dto.NotificationResponse;
import com.devflow.notification.dto.CreateNotificationRequest;
import com.devflow.notification.entity.Notification;
import com.devflow.notification.repository.NotificationRepository;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Transactional(readOnly = true)
    public Page<NotificationResponse> getNotifications(
            UUID recipientId,
            Pageable pageable) {

        return notificationRepository
                .findByRecipientIdOrderByCreatedAtDesc(recipientId, pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(UUID recipientId) {
        return notificationRepository.countByRecipientIdAndReadFalse(recipientId);
    }

    @Transactional
    public NotificationResponse markAsRead(UUID notificationId, UUID recipientId) {

        Notification notification = notificationRepository
                .findByIdAndRecipientId(notificationId, recipientId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Notification not found"
                ));

        if (!notification.isRead()) {
            notification.setRead(true);
            notification.setReadAt(LocalDateTime.now());
        }

        return toResponse(notificationRepository.save(notification));
    }

    private NotificationResponse toResponse(Notification notification) {
        return new NotificationResponse(
                notification.getId(),
                notification.getRecipientId(),
                notification.getActorId(),
                notification.getType(),
                notification.getTitle(),
                notification.getMessage(),
                notification.getOrganizationId(),
                notification.getProjectId(),
                notification.getTaskId(),
                notification.isRead(),
                notification.getReadAt(),
                notification.getCreatedAt()
        );
    }

    @Transactional
    public int markAllAsRead(UUID recipientId) {
        return notificationRepository.markAllAsRead(
                recipientId,
                LocalDateTime.now()
        );
    }

    @Transactional
    public NotificationResponse createNotification(
            CreateNotificationRequest request) {

        Notification notification = new Notification();

        notification.setRecipientId(request.recipientId());
        notification.setActorId(request.actorId());
        notification.setType(request.type());
        notification.setTitle(request.title());
        notification.setMessage(request.message());
        notification.setOrganizationId(request.organizationId());
        notification.setProjectId(request.projectId());
        notification.setTaskId(request.taskId());

        Notification savedNotification =
                notificationRepository.save(notification);

        return toResponse(savedNotification);
    }
}