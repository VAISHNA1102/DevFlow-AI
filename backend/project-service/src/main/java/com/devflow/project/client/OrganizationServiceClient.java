package com.devflow.project.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

@FeignClient(name = "organization-service")
public interface OrganizationServiceClient {

    @GetMapping("/api/v1/organizations/{organizationId}/access")
    OrganizationAccessResponse checkOrganizationAccess(
            @PathVariable("organizationId") UUID organizationId
    );
}