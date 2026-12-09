package com.nexus.backend.qr.entity;

import com.nexus.backend.entity.User;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * JPA Entity for persisting safe QR security assessment metadata.
 * PRIVACY GUARANTEE: Never stores uploaded image files, binary bytes, or raw decoded content.
 */
@Entity
@Table(name = "qr_analyses", indexes = {
        @Index(name = "idx_qr_user_analyzed", columnList = "user_id, analyzed_at"),
        @Index(name = "idx_qr_user_risk", columnList = "user_id, risk_level")
})
public class QrAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "risk_score", nullable = false)
    private int riskScore;

    @Column(name = "risk_level", nullable = false, length = 20)
    private String riskLevel;

    @Column(name = "decoded_content_type", nullable = false, length = 50)
    private String decodedContentType;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "qr_analysis_reasons", joinColumns = @JoinColumn(name = "analysis_id"))
    @Column(name = "reason", length = 500)
    private List<String> reasons = new ArrayList<>();

    @Column(nullable = false, length = 500)
    private String recommendation;

    @Column(name = "analyzed_at", nullable = false)
    private Instant analyzedAt;

    public QrAnalysis() {
    }

    public QrAnalysis(User user, int riskScore, String riskLevel, String decodedContentType, List<String> reasons, String recommendation) {
        this.user = user;
        this.riskScore = riskScore;
        this.riskLevel = riskLevel;
        this.decodedContentType = decodedContentType;
        this.reasons = reasons != null ? reasons : new ArrayList<>();
        this.recommendation = recommendation;
        this.analyzedAt = Instant.now();
    }

    @PrePersist
    protected void onCreate() {
        if (this.analyzedAt == null) {
            this.analyzedAt = Instant.now();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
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
