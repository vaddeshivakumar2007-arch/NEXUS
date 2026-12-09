package com.nexus.backend.password.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request payload for analyzing password security.
 * Implements strict zero-leakage policies (redacted toString and strict validation).
 */
@Schema(description = "Password strength evaluation payload (zero-persistence in-memory analysis)")
public class PasswordAnalysisRequest {

    @NotBlank(message = "Password is required and cannot be blank.")
    @Size(max = 256, message = "Password exceeds maximum allowable length of 256 characters.")
    @Schema(description = "Password string to evaluate for strength, entropy, and vulnerability patterns",
            example = "Tr0ub4dor&3", accessMode = Schema.AccessMode.WRITE_ONLY)
    private String password;

    public PasswordAnalysisRequest() {
    }

    public PasswordAnalysisRequest(String password) {
        this.password = password;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * Critical Security Measure: Masks password in toString() to prevent credential leakage in logs or debuggers.
     */
    @Override
    public String toString() {
        return "PasswordAnalysisRequest{password='[PROTECTED]'}";
    }
}
