
package com.devflow.auth.controller;

import com.devflow.auth.dto.AuthenticatedUserResponse;
import com.devflow.auth.dto.LoginRequest;
import com.devflow.auth.dto.LoginResponse;
import com.devflow.auth.dto.RegisterRequest;
import com.devflow.auth.dto.RegisterResponse;
import com.devflow.auth.dto.UserValidationResponse;
import com.devflow.auth.service.AuthService;
// import com.devflow.auth.entity.User;
import com.devflow.auth.repository.UserRepository;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;
    private final UserRepository userRepository;

    public AuthController(
            AuthService authService,
            UserRepository userRepository) {
        this.authService = authService;
        this.userRepository = userRepository;
    }

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(
            @Valid @RequestBody RegisterRequest request) {

        RegisterResponse response = authService.register(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request) {

        LoginResponse response = authService.login(request);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    public ResponseEntity<AuthenticatedUserResponse> getCurrentUser(
            @AuthenticationPrincipal Jwt jwt) {

        AuthenticatedUserResponse response =
                new AuthenticatedUserResponse(
                        UUID.fromString(jwt.getSubject()),
                        jwt.getClaimAsString("email"),
                        jwt.getClaimAsString("role")
                );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/internal/users/{userId}")
    public ResponseEntity<UserValidationResponse> validateUser(
            @PathVariable UUID userId) {

        return userRepository.findById(userId)
                .map(user -> ResponseEntity.ok(
                        new UserValidationResponse(
                                user.getId(),
                                user.getEmail(),
                                user.getRole(),
                                user.getStatus()
                        )
                ))
                .orElse(ResponseEntity.notFound().build());
    }
}
