package com.nexus.backend.password.model;

/**
 * Contextual security attributes of the authenticated user to detect personal information reuse.
 * This context is strictly transient and never persists password or user correlation data.
 */
public class UserSecurityContext {

    private final String username;
    private final String email;
    private final String emailPrefix;

    public UserSecurityContext(String username, String email) {
        this.username = username != null ? username.trim() : null;
        this.email = email != null ? email.trim() : null;
        if (this.email != null && this.email.contains("@")) {
            this.emailPrefix = this.email.substring(0, this.email.indexOf('@')).toLowerCase();
        } else {
            this.emailPrefix = null;
        }
    }

    public static UserSecurityContext anonymous() {
        return new UserSecurityContext(null, null);
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getEmailPrefix() {
        return emailPrefix;
    }

    public boolean hasUserContext() {
        return (username != null && !username.isBlank()) || (email != null && !email.isBlank());
    }
}
