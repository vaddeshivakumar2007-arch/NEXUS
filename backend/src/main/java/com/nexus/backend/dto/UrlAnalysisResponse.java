package com.nexus.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.List;

@Schema(description = "URL risk analysis evaluation response")
public class UrlAnalysisResponse {

    @Schema(description = "Unique scan record identifier", example = "1")
    private Long id;

    @Schema(description = "Analyzed URL destination string", example = "http://secure-login.paypal-update.xyz/verify.php")
    private String url;

    @Schema(description = "Calculated risk score (0 = Safe, 100 = Critical)", example = "85")
    private int riskScore;

    @Schema(description = "Risk level classification (LOW, MODERATE, HIGH, CRITICAL)", example = "HIGH")
    private String riskLevel;

    @Schema(description = "Granular security risk factors and heuristic triggers detected",
            example = "[\"Suspicious TLD: .xyz\", \"Deceptive keyword detected: verify\", \"Unencrypted HTTP protocol\"]")
    private List<String> reasons;

    @Schema(description = "Actionable mitigation recommendation for the user",
            example = "CRITICAL: Do NOT navigate to this URL or provide personal credentials.")
    private String recommendation;

    @Schema(description = "UTC timestamp when the analysis was performed", example = "2026-10-08T18:35:00Z")
    private Instant analyzedAt;

    public UrlAnalysisResponse() {
    }

    public UrlAnalysisResponse(Long id, String url, int riskScore, String riskLevel, List<String> reasons, String recommendation, Instant analyzedAt) {
        this.id = id;
        this.url = url;
        this.riskScore = riskScore;
        this.riskLevel = riskLevel;
        this.reasons = reasons;
        this.recommendation = recommendation;
        this.analyzedAt = analyzedAt;
    }

    public UrlAnalysisResponse(String url, int riskScore, String riskLevel, List<String> reasons, String recommendation, Instant analyzedAt) {
        this(null, url, riskScore, riskLevel, reasons, recommendation, analyzedAt);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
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
