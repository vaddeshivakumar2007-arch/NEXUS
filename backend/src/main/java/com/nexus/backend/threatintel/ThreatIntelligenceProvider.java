package com.nexus.backend.threatintel;

import com.nexus.backend.threatintel.model.ThreatIntelligenceResult;

public interface ThreatIntelligenceProvider {

    /**
     * Queries external threat intelligence for a given URL.
     * The input URL is treated purely as data and is NEVER used as an HTTP request destination.
     */
    ThreatIntelligenceResult checkUrl(String url);

    /**
     * Returns the unique identifier name of this provider (e.g., "VirusTotal").
     */
    String getProviderName();

    /**
     * Checks if this provider is enabled and has valid configurations.
     */
    boolean isConfigured();
}
