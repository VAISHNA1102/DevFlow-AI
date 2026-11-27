package com.devflow.auth.service;

import com.devflow.auth.dto.RegisterRequest;
import com.devflow.auth.dto.RegisterResponse;
import com.devflow.auth.entity.User;
import com.devflow.auth.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.devflow.auth.exception.EmailAlreadyRegisteredException;

import com.devflow.auth.dto.LoginRequest;
import com.devflow.auth.dto.LoginResponse;
import com.devflow.auth.exception.InvalidCredentialsException;
import com.devflow.auth.service.JwtService;
import java.util.Locale;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
        UserRepository userRepository,
        PasswordEncoder passwordEncoder,
        JwtService jwtService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public RegisterResponse register(RegisterRequest request) {

        // Check whether email already exists
        String normalizedEmail = request.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new EmailAlreadyRegisteredException(
                "Email is already registered"
            );
        }

        // Create a new user
        User user = new User();

        // Public registrations always receive DEVELOPER role
        user.setRole("DEVELOPER");

        user.setEmail(normalizedEmail);
        user.setFirstName(request.getFirstName().trim());
        user.setLastName(
                request.getLastName() == null
                        ? null
                        : request.getLastName().trim()
        );

        // Hash password before storing it
        user.setPasswordHash(
                passwordEncoder.encode(request.getPassword())
        );

        // Save user in PostgreSQL
        User savedUser = userRepository.save(user);

        // Return safe response without password
        return new RegisterResponse(
                savedUser.getId(),
                savedUser.getEmail(),
                savedUser.getFirstName(),
                savedUser.getLastName(),
                savedUser.getRole(),
                savedUser.getStatus()
        );
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {

        String normalizedEmail = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new InvalidCredentialsException(
                        "Invalid email or password"
                ));

        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPasswordHash())) {

            throw new InvalidCredentialsException(
                    "Invalid email or password"
            );
        }

        if (!"ACTIVE".equals(user.getStatus())) {
            throw new InvalidCredentialsException(
                    "Invalid email or password"
            );
        }

        String accessToken = jwtService.generateToken(user);

        return new LoginResponse(
                accessToken,
                jwtService.getExpirationMs() / 1000,
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getRole()
        );
    }
}
