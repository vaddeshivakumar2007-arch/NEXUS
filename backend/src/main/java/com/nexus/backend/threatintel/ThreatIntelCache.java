package com.nexus.backend.threatintel;

import com.nexus.backend.threatintel.model.ThreatIntelligenceResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Thread-safe, bounded in-memory cache for normalized threat intelligence results.
 * Prevents redundant external API queries for identical indicators and safeguards rate limits.
 */
@Component
public class ThreatIntelCache {

    private final long ttlMs;
    private final int maxEntries;
    private final ConcurrentHashMap<String, CacheEntry> cache = new ConcurrentHashMap<>();

    public ThreatIntelCache(
            @Value("${nexus.threat-intel.cache-ttl-ms:600000}") long ttlMs,
            @Value("${nexus.threat-intel.cache-max-entries:500}") int maxEntries) {
        this.ttlMs = ttlMs > 0 ? ttlMs : 600000L; // 10 minutes default
        this.maxEntries = maxEntries > 0 ? maxEntries : 500;
    }

    /**
     * Retrieves a cached threat intelligence result if present and within its TTL.
     */
    public Optional<ThreatIntelligenceResult> get(String indicator) {
        if (indicator == null || indicator.trim().isEmpty()) {
            return Optional.empty();
        }

        String key = normalizeKey(indicator);
        CacheEntry entry = cache.get(key);

        if (entry == null) {
            return Optional.empty();
        }

        if (entry.isExpired()) {
            cache.remove(key);
            return Optional.empty();
        }

        // Return a copy marked as cached
        ThreatIntelligenceResult cachedResult = entry.getResult();
        cachedResult.setCached(true);
        return Optional.of(cachedResult);
    }

    /**
     * Stores a threat intelligence result in the cache with the configured TTL.
     */
    public void put(String indicator, ThreatIntelligenceResult result) {
        if (indicator == null || indicator.trim().isEmpty() || result == null) {
            return;
        }

        // Clean up expired entries if approaching capacity limit
        if (cache.size() >= maxEntries) {
            evictExpired();
            if (cache.size() >= maxEntries) {
                evictOldest();
            }
        }

        String key = normalizeKey(indicator);
        long expiryTime = System.currentTimeMillis() + ttlMs;
        cache.put(key, new CacheEntry(result, expiryTime));
    }

    public void clear() {
        cache.clear();
    }

    public int size() {
        return cache.size();
    }

    private String normalizeKey(String indicator) {
        return indicator.trim().toLowerCase();
    }

    private void evictExpired() {
        long now = System.currentTimeMillis();
        cache.entrySet().removeIf(entry -> entry.getValue().getExpiryTime() <= now);
    }

    private void evictOldest() {
        // Evict up to 10% of entries to keep size bounded
        int toRemove = Math.max(1, maxEntries / 10);
        Iterator<Map.Entry<String, CacheEntry>> it = cache.entrySet().iterator();
        while (it.hasNext() && toRemove > 0) {
            it.next();
            it.remove();
            toRemove--;
        }
    }

    private static class CacheEntry {
        private final ThreatIntelligenceResult result;
        private final long expiryTime;

        public CacheEntry(ThreatIntelligenceResult result, long expiryTime) {
            this.result = result;
            this.expiryTime = expiryTime;
        }

        public ThreatIntelligenceResult getResult() {
            return result;
        }

        public long getExpiryTime() {
            return expiryTime;
        }

        public boolean isExpired() {
            return System.currentTimeMillis() >= expiryTime;
        }
    }
}
