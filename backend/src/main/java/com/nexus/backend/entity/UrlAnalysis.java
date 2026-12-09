package com.nexus.backend.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "url_analyses", indexes = {
        @Index(name = "idx_url_user_analyzed", columnList = "user_id, analyzed_at"),
        @Index(name = "idx_url_user_risk", columnList = "user_id, risk_level")
})
public class UrlAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 2048)
    private String url;

    @Column(name = "risk_score", nullable = false)
    private int riskScore;

    @Column(name = "risk_level", nullable = false, length = 20)
    private String riskLevel;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "url_analysis_reasons", joinColumns = @JoinColumn(name = "analysis_id"))
    @Column(name = "reason", length = 500)
    private List<String> reasons = new ArrayList<>();

    @Column(nullable = false, length = 500)
    private String recommendation;

    @Column(name = "analyzed_at", nullable = false)
    private Instant analyzedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    public UrlAnalysis() {
    }

    public UrlAnalysis(String url, int riskScore, String riskLevel, List<String> reasons, String recommendation, User user) {
        this.url = url;
        this.riskScore = riskScore;
        this.riskLevel = riskLevel;
        this.reasons = reasons != null ? reasons : new ArrayList<>();
        this.recommendation = recommendation;
        this.analyzedAt = Instant.now();
        this.user = user;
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

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
}
