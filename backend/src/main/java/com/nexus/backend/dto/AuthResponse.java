package com.nexus.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Authentication token and user identity response")
public class AuthResponse {

    @Schema(description = "Signed JWT access token", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
    private String token;

    @Schema(description = "Token type", example = "Bearer")
    private String type = "Bearer";

    @Schema(description = "User unique identifier", example = "1")
    private Long id;

    @Schema(description = "Username", example = "security_analyst")
    private String username;

    @Schema(description = "User email address", example = "analyst@nexus-defense.io")
    private String email;

    @Schema(description = "Assigned security role", example = "ROLE_USER")
    private String role;

    @Schema(description = "Status or welcome message", example = "Authentication successful.")
    private String message;

    public AuthResponse() {
    }

    public AuthResponse(String token, Long id, String username, String email, String role, String message) {
        this.token = token;
        this.type = "Bearer";
        this.id = id;
        this.username = username;
        this.email = email;
        this.role = role;
        this.message = message;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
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

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
