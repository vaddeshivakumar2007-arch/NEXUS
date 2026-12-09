package com.nexus.backend.phishing.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.List;

/**
 * DTO representing an item in the user's phishing analysis history.
 * Contains only safe risk assessment metrics; never contains raw message content.
 */
@Schema(description = "Historical phishing scan entry (privacy-preserving, zero raw text persistence)")
public class PhishingHistoryResponse {

    @Schema(description = "Unique history record identifier", example = "1")
    private Long id;

    @Schema(description = "Calculated phishing risk score (0-100)", example = "90")
    private int riskScore;

    @Schema(description = "Risk level classification (LOW, MODERATE, HIGH, CRITICAL)", example = "CRITICAL")
    private String riskLevel;

    @Schema(description = "Summary list of detected security risk signals",
            example = "[\"High urgency pressure tactic detected\", \"Explicit credential/password request\"]")
    private List<String> reasons;

    @Schema(description = "Recommended user mitigation advice",
            example = "CRITICAL: Do NOT click any links, enter credentials, or reply to this message.")
    private String recommendation;

    @Schema(description = "UTC timestamp when the analysis was performed", example = "2026-10-08T18:36:00Z")
    private Instant analyzedAt;

    public PhishingHistoryResponse() {
    }

    public PhishingHistoryResponse(Long id, int riskScore, String riskLevel, List<String> reasons, String recommendation, Instant analyzedAt) {
        this.id = id;
        this.riskScore = riskScore;
        this.riskLevel = riskLevel;
        this.reasons = reasons;
        this.recommendation = recommendation;
        this.analyzedAt = analyzedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public List<String> getReasons() {
        return reasons;
    }

    public void setReasons(List<String> reasons) {
        this.reasons = reasons;
    }

    public String getRecommendation() {
        return recommendation;
    }

    public void setRecommendation(String recommendation) {
        this.recommendation = recommendation;
    }

    public Instant getAnalyzedAt() {
        return analyzedAt;
    }

    public void setAnalyzedAt(Instant analyzedAt) {
        this.analyzedAt = analyzedAt;
    }
}
