package com.nexus.backend.dashboard.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

/**
 * Unified recent activity feed item aggregating scans across URL, Phishing, and QR analyzers.
 * PRIVACY: Never exposes raw message bodies, image bytes, or sensitive decoded strings.
 */
@Schema(description = "Unified recent security event feed item")
public class RecentActivityDto {

    @Schema(description = "Scan record unique identifier", example = "1")
    private Long id;

    @Schema(description = "Module type that performed the scan (URL, PHISHING, QR)", example = "URL")
    private String type;

    @Schema(description = "Calculated risk score (0-100)", example = "85")
    private int riskScore;

    @Schema(description = "Risk level classification (LOW, MODERATE, HIGH, CRITICAL)", example = "HIGH")
    private String riskLevel;

    @Schema(description = "Privacy-safe summary descriptor of the scan target", example = "http://secure-login.paypal-update.xyz...")
    private String summary;

    @Schema(description = "UTC timestamp when the scan occurred", example = "2026-10-08T18:35:00Z")
    private Instant analyzedAt;

    public RecentActivityDto() {
    }

    public RecentActivityDto(Long id, String type, int riskScore, String riskLevel, String summary, Instant analyzedAt) {
        this.id = id;
        this.type = type;
        this.riskScore = riskScore;
        this.riskLevel = riskLevel;
        this.summary = summary;
        this.analyzedAt = analyzedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public int getRiskScore() {
        return riskScore;
    }

    public void setRiskScore(int riskScore) {
        this.riskScore = riskScore;
    }

    public String getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(String riskLevel) {
        this.riskLevel = riskLevel;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public Instant getAnalyzedAt() {
        return analyzedAt;
    }

    public void setAnalyzedAt(Instant analyzedAt) {
        this.analyzedAt = analyzedAt;
    }
}
