package com.nexus.backend.qr.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.List;

/**
 * DTO representing an item in the user's QR code analysis history.
 * Contains only safe classification & risk assessment metrics; never contains image bytes or raw decoded content.
 */
@Schema(description = "Historical QR code analysis record (privacy-preserving, zero image byte persistence)")
public class QrHistoryResponse {

    @Schema(description = "Unique history record identifier", example = "1")
    private Long id;

    @Schema(description = "Calculated risk score (0-100)", example = "25")
    private int riskScore;

    @Schema(description = "Risk level classification (LOW, MODERATE, HIGH, CRITICAL)", example = "LOW")
    private String riskLevel;

    @Schema(description = "Payload category identified from the QR code (URL, WIFI, SMS, etc.)", example = "URL")
    private String decodedContentType;

    @Schema(description = "Summary list of identified security risk factors",
            example = "[\"HTTPS encryption verified\", \"Known legitimate top-level domain\"]")
    private List<String> reasons;

    @Schema(description = "Actionable security recommendation for the user",
            example = "SAFE: Destination URL conforms to standard trusted patterns.")
    private String recommendation;

    @Schema(description = "UTC timestamp when the analysis was performed", example = "2026-10-08T18:37:00Z")
    private Instant analyzedAt;

    public QrHistoryResponse() {
    }

    public QrHistoryResponse(Long id, int riskScore, String riskLevel, String decodedContentType, List<String> reasons, String recommendation, Instant analyzedAt) {
        this.id = id;
        this.riskScore = riskScore;
        this.riskLevel = riskLevel;
        this.decodedContentType = decodedContentType;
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

    public String getDecodedContentType() {
        return decodedContentType;
    }

    public void setDecodedContentType(String decodedContentType) {
        this.decodedContentType = decodedContentType;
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
