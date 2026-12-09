package com.nexus.backend.controller;

import com.nexus.backend.dto.ApiErrorResponse;
import com.nexus.backend.dto.AuthResponse;
import com.nexus.backend.dto.LoginRequest;
import com.nexus.backend.dto.RegisterRequest;
import com.nexus.backend.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "1. Authentication", description = "User registration, authentication, and JWT token issuance")
public class AuthController {

    private final AuthService authService;

    // Constructor-based Dependency Injection
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * User Registration Endpoint.
     * Maps to POST /api/auth/register
     */
    @PostMapping("/register")
    @Operation(summary = "Register a new user account", 
               description = "Creates a new user profile with BCrypt hashed credentials and returns an authenticated JWT access token.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "User registered successfully and JWT returned",
                     content = @Content(schema = @Schema(implementation = AuthResponse.class))),
        @ApiResponse(responseCode = "400", description = "Validation failed for email, username, or password",
                     content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
        @ApiResponse(responseCode = "409", description = "Duplicate email or username already registered",
                     content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * User Login Endpoint.
     * Maps to POST /api/auth/login
     */
    @PostMapping("/login")
    @Operation(summary = "Authenticate user credentials", 
               description = "Validates user email/password combination and returns a signed JWT access token.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Authentication successful and JWT returned",
                     content = @Content(schema = @Schema(implementation = AuthResponse.class))),
        @ApiResponse(responseCode = "400", description = "Validation failed for missing email or password",
                     content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Invalid credentials or user not found",
                     content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }
}
