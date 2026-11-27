
package com.devflow.organization.client;

import com.devflow.organization.dto.UserValidationResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

@FeignClient(name = "auth-service")
public interface AuthServiceClient {

    @GetMapping("/api/v1/auth/internal/users/{userId}")
    UserValidationResponse validateUser(
            @PathVariable("userId") UUID userId
    );
}
