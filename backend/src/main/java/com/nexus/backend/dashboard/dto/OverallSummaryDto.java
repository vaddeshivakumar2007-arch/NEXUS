package com.nexus.backend.dashboard.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Aggregated risk summary metrics across all NEXUS defensive modules.
 */
@Schema(description = "High-level scan counts and risk tier aggregation")
public class OverallSummaryDto {

    @Schema(description = "Total number of security scans completed across all modules", example = "142")
    private long totalScans;

    @Schema(description = "Total scans evaluated as LOW risk", example = "85")
    private long lowRiskScans;

    @Schema(description = "Total scans evaluated as MODERATE risk", example = "35")
    private long mediumRiskScans;

    @Schema(description = "Total scans evaluated as HIGH risk", example = "18")
    private long highRiskScans;

    @Schema(description = "Total scans evaluated as CRITICAL risk", example = "4")
    private long criticalScans;

    public OverallSummaryDto() {
    }

    public OverallSummaryDto(long totalScans, long lowRiskScans, long mediumRiskScans, long highRiskScans, long criticalScans) {
        this.totalScans = totalScans;
        this.lowRiskScans = lowRiskScans;
        this.mediumRiskScans = mediumRiskScans;
        this.highRiskScans = highRiskScans;
        this.criticalScans = criticalScans;
    }

    public long getTotalScans() {
        return totalScans;
    }

    public void setTotalScans(long totalScans) {
        this.totalScans = totalScans;
    }

    public long getLowRiskScans() {
        return lowRiskScans;
    }

    public void setLowRiskScans(long lowRiskScans) {
        this.lowRiskScans = lowRiskScans;
    }

    public long getMediumRiskScans() {
        return mediumRiskScans;
    }

    public void setMediumRiskScans(long mediumRiskScans) {
        this.mediumRiskScans = mediumRiskScans;
    }

    public long getHighRiskScans() {
        return highRiskScans;
    }

    public void setHighRiskScans(long highRiskScans) {
        this.highRiskScans = highRiskScans;
    }

    public long getCriticalScans() {
        return criticalScans;
    }

    public void setCriticalScans(long criticalScans) {
        this.criticalScans = criticalScans;
    }
}
