package com.nexus.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "Authenticated user profile response")
public class UserProfileResponse {

    @Schema(description = "User unique identifier", example = "1")
    private Long id;

    @Schema(description = "Username", example = "security_analyst")
    private String username;

    @Schema(description = "User email address", example = "analyst@nexus-defense.io")
    private String email;

    @Schema(description = "Security role", example = "ROLE_USER")
    private String role;

    @Schema(description = "Account registration timestamp", example = "2026-10-08T18:30:00Z")
    private Instant createdAt;

    public UserProfileResponse() {
    }

    public UserProfileResponse(Long id, String username, String email, String role, Instant createdAt) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.role = role;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
