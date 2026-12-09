package com.nexus.backend.threatintel;

import com.nexus.backend.threatintel.model.ThreatIntelStatus;
import com.nexus.backend.threatintel.model.ThreatIntelligenceResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class ThreatIntelligenceServiceTest {

    private ThreatIntelCache cache;

    @BeforeEach
    void setUp() {
        cache = new ThreatIntelCache(600000L, 500);
    }

    @Test
    @DisplayName("1. When threat intelligence is disabled or no providers registered, returns safe unconfigured result")
    void testDisabledThreatIntelligence() {
        ThreatIntelligenceService service = new ThreatIntelligenceService(Collections.emptyList(), cache);
        ThreatIntelligenceResult result = service.queryThreatIntelligence("https://example.com");

        assertNotNull(result);
        assertEquals(ThreatIntelStatus.UNCONFIGURED, result.getStatus());
        assertFalse(result.isAvailable());
        assertFalse(result.isMalicious());
    }

    @Test
    @DisplayName("2. When provider reports malicious, returns structured threat intelligence")
    void testMaliciousThreatIntelligence() {
        ThreatIntelligenceProvider provider = new ThreatIntelligenceProvider() {
            @Override
            public ThreatIntelligenceResult checkUrl(String url) {
                return ThreatIntelligenceResult.available(
                        "VirusTotal", true, false, 8, 2, 60, 10, 80, -40, "Flagged as malicious by 8 vendors."
                );
            }
            @Override
            public String getProviderName() { return "VirusTotal"; }
            @Override
            public boolean isConfigured() { return true; }
        };

        ThreatIntelligenceService service = new ThreatIntelligenceService(List.of(provider), cache);
        ThreatIntelligenceResult result = service.queryThreatIntelligence("http://malicious-domain.com");

        assertEquals(ThreatIntelStatus.AVAILABLE, result.getStatus());
        assertTrue(result.isAvailable());
        assertTrue(result.isMalicious());
        assertEquals(8, result.getMaliciousCount());
        assertEquals("VirusTotal", result.getProvider());
    }

    @Test
    @DisplayName("3. Caching prevents redundant provider API calls for identical indicators")
    void testCachingPreventsDuplicateCalls() {
        AtomicInteger callCount = new AtomicInteger(0);

        ThreatIntelligenceProvider countingProvider = new ThreatIntelligenceProvider() {
            @Override
            public ThreatIntelligenceResult checkUrl(String url) {
                callCount.incrementAndGet();
                return ThreatIntelligenceResult.available(
                        "VirusTotal", false, false, 0, 0, 75, 5, 80, 100, "Clean"
                );
            }
            @Override
            public String getProviderName() { return "VirusTotal"; }
            @Override
            public boolean isConfigured() { return true; }
        };

        ThreatIntelligenceService service = new ThreatIntelligenceService(List.of(countingProvider), cache);

        // First call - should query provider
        ThreatIntelligenceResult result1 = service.queryThreatIntelligence("https://example.com/login");
        assertEquals(1, callCount.get());
        assertFalse(result1.isCached());

        // Second call - should hit in-memory cache
        ThreatIntelligenceResult result2 = service.queryThreatIntelligence("https://example.com/login");
        assertEquals(1, callCount.get());
        assertTrue(result2.isCached());
    }

    @Test
    @DisplayName("4. Rate limited responses (429) are cached to protect against quota exhaustion")
    void testRateLimitedResponseIsCached() {
        AtomicInteger callCount = new AtomicInteger(0);

        ThreatIntelligenceProvider rateLimitedProvider = new ThreatIntelligenceProvider() {
            @Override
            public ThreatIntelligenceResult checkUrl(String url) {
                callCount.incrementAndGet();
                return ThreatIntelligenceResult.rateLimited("VirusTotal", "Rate limit reached.");
            }
            @Override
            public String getProviderName() { return "VirusTotal"; }
            @Override
            public boolean isConfigured() { return true; }
        };

        ThreatIntelligenceService service = new ThreatIntelligenceService(List.of(rateLimitedProvider), cache);

        ThreatIntelligenceResult r1 = service.queryThreatIntelligence("https://rate-limited-test.com");
        assertEquals(ThreatIntelStatus.RATE_LIMITED, r1.getStatus());
        assertEquals(1, callCount.get());

        ThreatIntelligenceResult r2 = service.queryThreatIntelligence("https://rate-limited-test.com");
        assertEquals(ThreatIntelStatus.RATE_LIMITED, r2.getStatus());
        assertEquals(1, callCount.get()); // Cached!
    }

    @Test
    @DisplayName("5. Skips unconfigured providers and queries the first active provider")
    void testProviderFallback() {
        ThreatIntelligenceProvider disabledProvider = new ThreatIntelligenceProvider() {
            @Override
            public ThreatIntelligenceResult checkUrl(String url) {
                throw new IllegalStateException("Should not be called");
            }
            @Override
            public String getProviderName() { return "DisabledProvider"; }
            @Override
            public boolean isConfigured() { return false; }
        };

        ThreatIntelligenceProvider activeProvider = new ThreatIntelligenceProvider() {
            @Override
            public ThreatIntelligenceResult checkUrl(String url) {
                return ThreatIntelligenceResult.available(
                        "ActiveProvider", false, false, 0, 0, 80, 0, 80, 90, "Clean"
                );
            }
            @Override
            public String getProviderName() { return "ActiveProvider"; }
            @Override
            public boolean isConfigured() { return true; }
        };

        ThreatIntelligenceService service = new ThreatIntelligenceService(List.of(disabledProvider, activeProvider), cache);
        ThreatIntelligenceResult result = service.queryThreatIntelligence("https://example.com");

        assertEquals("ActiveProvider", result.getProvider());
        assertTrue(result.isAvailable());
    }

    @Test
    @DisplayName("6. Provider network failure or timeout returns clean unavailable status without throwing")
    void testProviderErrorHandling() {
        ThreatIntelligenceProvider faultyProvider = new ThreatIntelligenceProvider() {
            @Override
            public ThreatIntelligenceResult checkUrl(String url) {
                return ThreatIntelligenceResult.unavailable("VirusTotal", "Connection timed out.");
            }
            @Override
            public String getProviderName() { return "VirusTotal"; }
            @Override
            public boolean isConfigured() { return true; }
        };

        ThreatIntelligenceService service = new ThreatIntelligenceService(List.of(faultyProvider), cache);
        ThreatIntelligenceResult result = service.queryThreatIntelligence("https://example.com");

        assertNotNull(result);
        assertEquals(ThreatIntelStatus.UNAVAILABLE, result.getStatus());
        assertFalse(result.isAvailable());
        assertTrue(result.getMessage().contains("timed out"));
    }

    @Test
    @DisplayName("7. Null or blank indicator URL returns safe unconfigured result")
    void testNullOrBlankIndicator() {
        ThreatIntelligenceService service = new ThreatIntelligenceService(Collections.emptyList(), cache);
        ThreatIntelligenceResult result = service.queryThreatIntelligence("   ");

        assertNotNull(result);
        assertEquals(ThreatIntelStatus.UNCONFIGURED, result.getStatus());
    }
}
