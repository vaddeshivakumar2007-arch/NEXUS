package com.nexus.backend.threatintel;

import com.nexus.backend.threatintel.model.ThreatIntelStatus;
import com.nexus.backend.threatintel.model.ThreatIntelligenceResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Service orchestrating external threat intelligence lookups with multi-provider abstraction and in-memory caching.
 *
 * ARCHITECTURAL GUARANTEES:
 * 1. Provider Agnostic: Delegates to configured ThreatIntelligenceProvider implementations.
 * 2. Cache-First: Evaluates in-memory bounded cache to preserve external API quotas and minimize latency.
 * 3. Non-Blocking Resilience: Degrades gracefully to local risk engine if providers are disabled or unreachable.
 */
@Service
public class ThreatIntelligenceService {

    private static final Logger logger = LoggerFactory.getLogger(ThreatIntelligenceService.class);

    private final List<ThreatIntelligenceProvider> providers;
    private final ThreatIntelCache cache;

    @Autowired
    public ThreatIntelligenceService(List<ThreatIntelligenceProvider> providers, ThreatIntelCache cache) {
        this.providers = providers != null ? providers : List.of();
        this.cache = cache != null ? cache : new ThreatIntelCache(600000L, 500);
    }

    public ThreatIntelligenceService(List<ThreatIntelligenceProvider> providers) {
        this(providers, new ThreatIntelCache(600000L, 500));
    }

    /**
     * Queries external threat intelligence for a given target indicator URL.
     * Evaluates in-memory cache first before contacting configured external providers.
     */
    public ThreatIntelligenceResult queryThreatIntelligence(String url) {
        if (url == null || url.trim().isEmpty()) {
            return ThreatIntelligenceResult.unconfigured("None", "No indicator provided for threat intelligence lookup.");
        }

        String targetIndicator = url.trim();

        // 1. Check in-memory bounded cache
        Optional<ThreatIntelligenceResult> cachedResult = cache.get(targetIndicator);
        if (cachedResult.isPresent()) {
            logger.debug("Threat intelligence cache HIT for indicator: {}", targetIndicator);
            return cachedResult.get();
        }

        // 2. Fallback if no providers are registered
        if (providers.isEmpty()) {
            return ThreatIntelligenceResult.unconfigured(
                    "None",
                    "No threat intelligence providers registered in application context."
            );
        }

        // 3. Query the first configured and enabled provider
        for (ThreatIntelligenceProvider provider : providers) {
            if (provider.isConfigured()) {
                logger.debug("Querying threat intelligence provider '{}' for indicator...", provider.getProviderName());
                ThreatIntelligenceResult result = provider.checkUrl(targetIndicator);

                // Cache meaningful responses (available, not found, rate limited) to protect quotas
                if (result.getStatus() == ThreatIntelStatus.AVAILABLE ||
                    result.getStatus() == ThreatIntelStatus.NOT_FOUND ||
                    result.getStatus() == ThreatIntelStatus.RATE_LIMITED) {
                    cache.put(targetIndicator, result);
                }

                return result;
            }
        }

        // 4. Return unconfigured status when all providers are disabled
        return ThreatIntelligenceResult.unconfigured(
                "None",
                "External threat intelligence is currently disabled in system configuration."
        );
    }

    public void clearCache() {
        cache.clear();
    }

    public int getCacheSize() {
        return cache.size();
    }
}
