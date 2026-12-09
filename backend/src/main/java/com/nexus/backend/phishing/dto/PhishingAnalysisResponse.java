package com.nexus.backend.phishing.dto;

import com.nexus.backend.phishing.model.PhishingSignal;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.List;

@Schema(description = "Phishing message risk analysis response")
public class PhishingAnalysisResponse {

    @Schema(description = "Unique scan record identifier", example = "1")
    private Long id;

    @Schema(description = "Calculated phishing risk score (0 = Safe, 100 = High Risk Phish)", example = "90")
    private int riskScore;

    @Schema(description = "Risk level classification (LOW, MODERATE, HIGH, CRITICAL)", example = "CRITICAL")
    private String riskLevel;

    @Schema(description = "Structured list of detected heuristic phishing signals and weights")
    private List<PhishingSignal> signals;

    @Schema(description = "Human-readable explanation of detected risk indicators",
            example = "[\"High urgency pressure tactic detected\", \"Explicit credential/password request\", \"Threat of account suspension\"]")
    private List<String> reasons;

    @Schema(description = "Actionable security recommendation for the recipient",
            example = "CRITICAL: Do NOT click any links, enter credentials, or reply to this message.")
    private String recommendation;

    @Schema(description = "UTC timestamp when the analysis was performed", example = "2026-10-08T18:36:00Z")
    private Instant analyzedAt;

    public PhishingAnalysisResponse() {
    }

    public PhishingAnalysisResponse(int riskScore, String riskLevel, List<PhishingSignal> signals, List<String> reasons, String recommendation, Instant analyzedAt) {
        this.riskScore = riskScore;
        this.riskLevel = riskLevel;
        this.signals = signals;
        this.reasons = reasons;
        this.recommendation = recommendation;
        this.analyzedAt = analyzedAt;
    }

    public PhishingAnalysisResponse(Long id, int riskScore, String riskLevel, List<PhishingSignal> signals, List<String> reasons, String recommendation, Instant analyzedAt) {
        this.id = id;
        this.riskScore = riskScore;
        this.riskLevel = riskLevel;
        this.signals = signals;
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

    public List<PhishingSignal> getSignals() {
        return signals;
    }

    public void setSignals(List<PhishingSignal> signals) {
        this.signals = signals;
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
