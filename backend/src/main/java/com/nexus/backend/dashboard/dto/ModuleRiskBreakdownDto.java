package com.nexus.backend.dashboard.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Granular risk breakdown for an individual defensive module (URL, Phishing, QR).
 */
@Schema(description = "Individual analyzer module risk distribution statistics")
public class ModuleRiskBreakdownDto {

    @Schema(description = "Total scans performed by this module", example = "50")
    private long total;

    @Schema(description = "Total scans categorized as LOW risk", example = "30")
    private long low;

    @Schema(description = "Total scans categorized as MODERATE risk", example = "12")
    private long medium;

    @Schema(description = "Total scans categorized as HIGH risk", example = "6")
    private long high;

    @Schema(description = "Total scans categorized as CRITICAL risk", example = "2")
    private long critical;

    public ModuleRiskBreakdownDto() {
    }

    public ModuleRiskBreakdownDto(long total, long low, long medium, long high, long critical) {
        this.total = total;
        this.low = low;
        this.medium = medium;
        this.high = high;
        this.critical = critical;
    }

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }

    public long getLow() {
        return low;
    }

    public void setLow(long low) {
        this.low = low;
    }

    public long getMedium() {
        return medium;
    }

    public void setMedium(long medium) {
        this.medium = medium;
    }

    public long getHigh() {
        return high;
    }

    public void setHigh(long high) {
        this.high = high;
    }

    public long getCritical() {
        return critical;
    }

    public void setCritical(long critical) {
        this.critical = critical;
    }
}
