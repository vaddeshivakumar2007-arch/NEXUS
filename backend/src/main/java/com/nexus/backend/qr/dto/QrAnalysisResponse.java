package com.nexus.backend.qr.dto;

import com.nexus.backend.qr.model.QrContentType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.List;

@Schema(description = "QR code decode and security analysis response")
public class QrAnalysisResponse {

    @Schema(description = "Unique scan record identifier", example = "1")
    private Long id;

    @Schema(description = "Decoded payload category (URL, WIFI, SMS, PHONE, EMAIL, TEXT, UNKNOWN)", example = "URL")
    private QrContentType contentType;

    @Schema(description = "Decoded textual content extracted from QR image", example = "https://nexus-security.io/login")
    private String decodedContent;

    @Schema(description = "Calculated risk score (0-100)", example = "25")
    private int riskScore;

    @Schema(description = "Risk level classification (LOW, MODERATE, HIGH, CRITICAL)", example = "LOW")
    private String riskLevel;

    @Schema(description = "Granular security risk factors identified in decoded payload",
            example = "[\"HTTPS encryption verified\", \"Known legitimate top-level domain\"]")
    private List<String> reasons;

    @Schema(description = "Actionable security recommendation for the user",
            example = "SAFE: Destination URL conforms to standard trusted patterns.")
    private String recommendation;

    @Schema(description = "UTC timestamp when the analysis was performed", example = "2026-10-08T18:37:00Z")
    private Instant analyzedAt;

    public QrAnalysisResponse() {
    }

    public QrAnalysisResponse(QrContentType contentType, String decodedContent, int riskScore, String riskLevel,
                              List<String> reasons, String recommendation, Instant analyzedAt) {
        this.contentType = contentType;
        this.decodedContent = decodedContent;
        this.riskScore = riskScore;
        this.riskLevel = riskLevel;
        this.reasons = reasons;
        this.recommendation = recommendation;
        this.analyzedAt = analyzedAt;
    }

    public QrAnalysisResponse(Long id, QrContentType contentType, String decodedContent, int riskScore, String riskLevel,
                              List<String> reasons, String recommendation, Instant analyzedAt) {
        this.id = id;
        this.contentType = contentType;
        this.decodedContent = decodedContent;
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

    public QrContentType getContentType() {
        return contentType;
    }

    public void setContentType(QrContentType contentType) {
        this.contentType = contentType;
    }

    public String getDecodedContent() {
        return decodedContent;
    }

    public void setDecodedContent(String decodedContent) {
        this.decodedContent = decodedContent;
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
