package com.nexus.backend.dashboard.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Collections;
import java.util.List;

/**
 * Comprehensive response payload for the Unified Security Dashboard API.
 */
@Schema(description = "Aggregated cybersecurity dashboard statistics and recent scans")
public class DashboardResponse {

    @Schema(description = "Authenticated user profile summary")
    private UserSummaryDto user;

    @Schema(description = "Aggregated scan counts and severity distribution across all modules")
    private OverallSummaryDto summary;

    @Schema(description = "URL Risk Analyzer module breakdown")
    private ModuleRiskBreakdownDto url;

    @Schema(description = "Phishing Message Analyzer module breakdown")
    private ModuleRiskBreakdownDto phishing;

    @Schema(description = "QR Code Security Analyzer module breakdown")
    private ModuleRiskBreakdownDto qr;

    @Schema(description = "List of up to 10 most recent security scan activities across all modules")
    private List<RecentActivityDto> recentActivities;

    public DashboardResponse() {
        this.recentActivities = Collections.emptyList();
    }

    public DashboardResponse(UserSummaryDto user,
                             OverallSummaryDto summary,
                             ModuleRiskBreakdownDto url,
                             ModuleRiskBreakdownDto phishing,
                             ModuleRiskBreakdownDto qr,
                             List<RecentActivityDto> recentActivities) {
        this.user = user;
        this.summary = summary;
        this.url = url;
        this.phishing = phishing;
        this.qr = qr;
        this.recentActivities = recentActivities != null ? recentActivities : Collections.emptyList();
    }

    public UserSummaryDto getUser() {
        return user;
    }

    public void setUser(UserSummaryDto user) {
        this.user = user;
    }

    public OverallSummaryDto getSummary() {
        return summary;
    }

    public void setSummary(OverallSummaryDto summary) {
        this.summary = summary;
    }

    public ModuleRiskBreakdownDto getUrl() {
        return url;
    }

    public void setUrl(ModuleRiskBreakdownDto url) {
        this.url = url;
    }

    public ModuleRiskBreakdownDto getPhishing() {
        return phishing;
    }

    public void setPhishing(ModuleRiskBreakdownDto phishing) {
        this.phishing = phishing;
    }

    public ModuleRiskBreakdownDto getQr() {
        return qr;
    }

    public void setQr(ModuleRiskBreakdownDto qr) {
        this.qr = qr;
    }

    public List<RecentActivityDto> getRecentActivities() {
        return recentActivities;
    }

    public void setRecentActivities(List<RecentActivityDto> recentActivities) {
        this.recentActivities = recentActivities;
    }
}
