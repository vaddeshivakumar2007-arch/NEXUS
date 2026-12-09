package com.nexus.backend.threatintel;

import com.nexus.backend.threatintel.model.ThreatIntelStatus;
import com.nexus.backend.threatintel.model.ThreatIntelligenceResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ThreatIntelCacheTest {

    private ThreatIntelCache cache;

    @BeforeEach
    void setUp() {
        // 500ms TTL, max 5 entries for unit testing
        cache = new ThreatIntelCache(500L, 5);
    }

    @Test
    @DisplayName("1. Cache stores and retrieves threat intelligence results")
    void testPutAndGet() {
        ThreatIntelligenceResult result = ThreatIntelligenceResult.available(
                "VirusTotal", true, false, 5, 0, 70, 0, 75, -20, "Flagged malicious"
        );

        cache.put("https://malicious-test.com", result);
        Optional<ThreatIntelligenceResult> cached = cache.get("https://malicious-test.com");

        assertTrue(cached.isPresent());
        assertTrue(cached.get().isCached());
        assertEquals("VirusTotal", cached.get().getProvider());
        assertTrue(cached.get().isMalicious());
    }

    @Test
    @DisplayName("2. Cache normalizes indicator keys (case and whitespace insensitive)")
    void testKeyNormalization() {
        ThreatIntelligenceResult result = ThreatIntelligenceResult.available(
                "VirusTotal", false, false, 0, 0, 80, 0, 80, 100, "Clean"
        );

        cache.put("  HTTPS://Example.COM/Path  ", result);
        Optional<ThreatIntelligenceResult> cached = cache.get("https://example.com/path");

        assertTrue(cached.isPresent());
    }

    @Test
    @DisplayName("3. Cache expires entries after TTL has elapsed")
    void testEntryExpiration() throws InterruptedException {
        ThreatIntelligenceResult result = ThreatIntelligenceResult.available(
                "VirusTotal", true, false, 3, 0, 70, 0, 73, -10, "Malicious"
        );

        cache.put("https://expiring-domain.com", result);
        assertTrue(cache.get("https://expiring-domain.com").isPresent());

        // Wait for TTL (500ms) to elapse
        Thread.sleep(600);

        Optional<ThreatIntelligenceResult> expired = cache.get("https://expiring-domain.com");
        assertTrue(expired.isEmpty());
    }

    @Test
    @DisplayName("4. Cache enforces maxEntries capacity limit")
    void testCapacityLimit() {
        for (int i = 0; i < 10; i++) {
            ThreatIntelligenceResult result = ThreatIntelligenceResult.available(
                    "VirusTotal", false, false, 0, 0, 80, 0, 80, 100, "Clean " + i
            );
            cache.put("https://domain-" + i + ".com", result);
        }

        assertTrue(cache.size() <= 5);
    }

    @Test
    @DisplayName("5. Cache handles null, empty, or blank keys safely")
    void testNullOrBlankKeys() {
        assertFalse(cache.get(null).isPresent());
        assertFalse(cache.get("").isPresent());
        assertFalse(cache.get("   ").isPresent());

        cache.put(null, ThreatIntelligenceResult.unavailable("VT", "msg"));
        cache.put("", ThreatIntelligenceResult.unavailable("VT", "msg"));
        cache.put("   ", null);

        assertEquals(0, cache.size());
    }

    @Test
    @DisplayName("6. Cache clear removes all entries")
    void testClear() {
        cache.put("https://test.com", ThreatIntelligenceResult.available(
                "VirusTotal", false, false, 0, 0, 80, 0, 80, 100, "Clean"
        ));
        assertEquals(1, cache.size());

        cache.clear();
        assertEquals(0, cache.size());
        assertTrue(cache.get("https://test.com").isEmpty());
    }
}
