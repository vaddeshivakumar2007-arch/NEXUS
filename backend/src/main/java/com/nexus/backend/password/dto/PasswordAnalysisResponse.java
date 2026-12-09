package com.nexus.backend.password.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.List;

/**
 * Output payload containing the comprehensive, explainable password security evaluation.
 * Note: Never echoes or contains the analyzed password.
 */
@Schema(description = "Password strength and vulnerability assessment result (never echoes password)")
public class PasswordAnalysisResponse {

    @Schema(description = "Overall password strength score (0 = Very Weak, 100 = Exceptionally Strong)", example = "82")
    private int strengthScore;

    @Schema(description = "Qualitative strength rating (VERY_WEAK, WEAK, MODERATE, STRONG, VERY_STRONG)", example = "STRONG")
    private String strengthLevel;

    @Schema(description = "Detailed list of security strengths and vulnerability signals detected")
    private List<PasswordSignalResponse> signals;

    @Schema(description = "Specific recommendations to harden the analyzed password",
            example = "[\"Excellent length and entropy\", \"Consider avoiding common substitution patterns\"]")
    private List<String> recommendations;

    @Schema(description = "UTC timestamp when evaluation occurred", example = "2026-10-08T18:38:00Z")
    private Instant analyzedAt;

    public PasswordAnalysisResponse() {
        this.analyzedAt = Instant.now();
    }

    public PasswordAnalysisResponse(int strengthScore,
                                    String strengthLevel,
                                    List<PasswordSignalResponse> signals,
                                    List<String> recommendations) {
        this.strengthScore = strengthScore;
        this.strengthLevel = strengthLevel;
        this.signals = signals;
        this.recommendations = recommendations;
        this.analyzedAt = Instant.now();
    }

    public int getStrengthScore() {
        return strengthScore;
    }

    public void setStrengthScore(int strengthScore) {
        this.strengthScore = strengthScore;
    }

    public String getStrengthLevel() {
        return strengthLevel;
    }

    public void setStrengthLevel(String strengthLevel) {
        this.strengthLevel = strengthLevel;
    }

    public List<PasswordSignalResponse> getSignals() {
        return signals;
    }

    public void setSignals(List<PasswordSignalResponse> signals) {
        this.signals = signals;
    }

    public List<String> getRecommendations() {
        return recommendations;
    }

    public void setRecommendations(List<String> recommendations) {
        this.recommendations = recommendations;
    }

    public Instant getAnalyzedAt() {
        return analyzedAt;
    }

    public void setAnalyzedAt(Instant analyzedAt) {
        this.analyzedAt = analyzedAt;
    }
}
