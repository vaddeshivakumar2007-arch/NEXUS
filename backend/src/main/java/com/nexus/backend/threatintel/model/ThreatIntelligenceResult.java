package com.nexus.backend.threatintel.model;

import java.time.Instant;

/**
 * Provider-neutral normalized threat intelligence result model.
 * Carries threat statistics, status, vendor consensus, and human-readable analysis messages.
 */
public class ThreatIntelligenceResult {

    private String provider;
    private ThreatIntelStatus status;
    private boolean available;
    private boolean malicious;
    private boolean suspicious;
    private int maliciousCount;
    private int suspiciousCount;
    private int harmlessCount;
    private int undetectedCount;
    private int totalVendors;
    private int reputationScore;
    private String message;
    private Instant checkedAt;
    private boolean cached;

    public ThreatIntelligenceResult() {
        this.checkedAt = Instant.now();
        this.status = ThreatIntelStatus.UNCONFIGURED;
    }

    public ThreatIntelligenceResult(String provider, ThreatIntelStatus status, boolean available,
                                    boolean malicious, boolean suspicious, int maliciousCount,
                                    int suspiciousCount, int harmlessCount, int undetectedCount,
                                    int totalVendors, int reputationScore, String message,
                                    Instant checkedAt, boolean cached) {
        this.provider = provider;
        this.status = status;
        this.available = available;
        this.malicious = malicious;
        this.suspicious = suspicious;
        this.maliciousCount = maliciousCount;
        this.suspiciousCount = suspiciousCount;
        this.harmlessCount = harmlessCount;
        this.undetectedCount = undetectedCount;
        this.totalVendors = totalVendors;
        this.reputationScore = reputationScore;
        this.message = message;
        this.checkedAt = checkedAt != null ? checkedAt : Instant.now();
        this.cached = cached;
    }

    public ThreatIntelligenceResult(String provider, boolean available, boolean malicious, boolean suspicious,
                                    int maliciousCount, int suspiciousCount, int totalVendors, int reputationScore, String message) {
        this(
                provider,
                available ? ThreatIntelStatus.AVAILABLE : ThreatIntelStatus.UNAVAILABLE,
                available,
                malicious,
                suspicious,
                maliciousCount,
                suspiciousCount,
                0,
                0,
                totalVendors,
                reputationScore,
                message,
                Instant.now(),
                false
        );
    }

    // Factory methods for standardized state creation

    public static ThreatIntelligenceResult available(String provider, boolean malicious, boolean suspicious,
                                                     int maliciousCount, int suspiciousCount, int harmlessCount,
                                                     int undetectedCount, int totalVendors, int reputationScore,
                                                     String message) {
        return new ThreatIntelligenceResult(
                provider,
                ThreatIntelStatus.AVAILABLE,
                true,
                malicious,
                suspicious,
                maliciousCount,
                suspiciousCount,
                harmlessCount,
                undetectedCount,
                totalVendors,
                reputationScore,
                message,
                Instant.now(),
                false
        );
    }

    public static ThreatIntelligenceResult notFound(String provider, String message) {
        return new ThreatIntelligenceResult(
                provider,
                ThreatIntelStatus.NOT_FOUND,
                false,
                false,
                false,
                0,
                0,
                0,
                0,
                0,
                0,
                message,
                Instant.now(),
                false
        );
    }

    public static ThreatIntelligenceResult rateLimited(String provider, String message) {
        return new ThreatIntelligenceResult(
                provider,
                ThreatIntelStatus.RATE_LIMITED,
                false,
                false,
                false,
                0,
                0,
                0,
                0,
                0,
                0,
                message,
                Instant.now(),
                false
        );
    }

    public static ThreatIntelligenceResult unavailable(String provider, String message) {
        return new ThreatIntelligenceResult(
                provider,
                ThreatIntelStatus.UNAVAILABLE,
                false,
                false,
                false,
                0,
                0,
                0,
                0,
                0,
                0,
                message,
                Instant.now(),
                false
        );
    }

    public static ThreatIntelligenceResult unconfigured(String provider, String message) {
        return new ThreatIntelligenceResult(
                provider,
                ThreatIntelStatus.UNCONFIGURED,
                false,
                false,
                false,
                0,
                0,
                0,
                0,
                0,
                0,
                message,
                Instant.now(),
                false
        );
    }

    public static ThreatIntelligenceResult error(String provider, String message) {
        return new ThreatIntelligenceResult(
                provider,
                ThreatIntelStatus.ERROR,
                false,
                false,
                false,
                0,
                0,
                0,
                0,
                0,
                0,
                message,
                Instant.now(),
                false
        );
    }

    // Getters and Setters

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public ThreatIntelStatus getStatus() {
        return status;
    }

    public void setStatus(ThreatIntelStatus status) {
        this.status = status;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public boolean isMalicious() {
        return malicious;
    }

    public void setMalicious(boolean malicious) {
        this.malicious = malicious;
    }

    public boolean isSuspicious() {
        return suspicious;
    }

    public void setSuspicious(boolean suspicious) {
        this.suspicious = suspicious;
    }

    public int getMaliciousCount() {
        return maliciousCount;
    }

    public void setMaliciousCount(int maliciousCount) {
        this.maliciousCount = maliciousCount;
    }

    public int getSuspiciousCount() {
        return suspiciousCount;
    }

    public void setSuspiciousCount(int suspiciousCount) {
        this.suspiciousCount = suspiciousCount;
    }

    public int getHarmlessCount() {
        return harmlessCount;
    }

    public void setHarmlessCount(int harmlessCount) {
        this.harmlessCount = harmlessCount;
    }

    public int getUndetectedCount() {
        return undetectedCount;
    }

    public void setUndetectedCount(int undetectedCount) {
        this.undetectedCount = undetectedCount;
    }

    public int getTotalVendors() {
        return totalVendors;
    }

    public void setTotalVendors(int totalVendors) {
        this.totalVendors = totalVendors;
    }

    public int getReputationScore() {
        return reputationScore;
    }

    public void setReputationScore(int reputationScore) {
        this.reputationScore = reputationScore;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Instant getCheckedAt() {
        return checkedAt;
    }

    public void setCheckedAt(Instant checkedAt) {
        this.checkedAt = checkedAt;
    }

    public boolean isCached() {
        return cached;
    }

    public void setCached(boolean cached) {
        this.cached = cached;
    }
}
