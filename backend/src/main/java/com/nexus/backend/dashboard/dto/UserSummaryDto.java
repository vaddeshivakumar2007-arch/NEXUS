package com.nexus.backend.dashboard.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Safe summary profile of the authenticated user.
 */
@Schema(description = "Summary profile of the authenticated user")
public class UserSummaryDto {

    @Schema(description = "Username", example = "security_analyst")
    private String username;

    @Schema(description = "Email address", example = "analyst@nexus-defense.io")
    private String email;

    @Schema(description = "Security role", example = "ROLE_USER")
    private String role;

    public UserSummaryDto() {
    }

    public UserSummaryDto(String username, String email, String role) {
        this.username = username;
        this.email = email;
        this.role = role;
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
}
