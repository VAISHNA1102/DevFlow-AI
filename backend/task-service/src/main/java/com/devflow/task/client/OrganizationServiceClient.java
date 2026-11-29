package com.devflow.task.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

@FeignClient(name = "organization-service")
public interface OrganizationServiceClient {

    @GetMapping(
        "/api/v1/organizations/{organizationId}/members/internal/validate/{userId}"
    )
    Boolean validateMembership(
            @PathVariable("organizationId") UUID organizationId,
            @PathVariable("userId") UUID userId
    );
}