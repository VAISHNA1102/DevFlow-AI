package com.devflow.githubintegration.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.devflow.githubintegration.entity.GitHubWebhookEvent;

public interface GitHubWebhookEventRepository
        extends JpaRepository<GitHubWebhookEvent, UUID> {

    Optional<GitHubWebhookEvent> findByDeliveryId(String deliveryId);

    boolean existsByDeliveryId(String deliveryId);
}
