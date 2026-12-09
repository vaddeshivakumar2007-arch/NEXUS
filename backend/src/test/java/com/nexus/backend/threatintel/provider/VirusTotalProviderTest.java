package com.nexus.backend.threatintel.provider;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexus.backend.threatintel.model.ThreatIntelStatus;
import com.nexus.backend.threatintel.model.ThreatIntelligenceResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class VirusTotalProviderTest {

    private VirusTotalProvider configuredProvider;
    private VirusTotalProvider disabledProvider;
    private VirusTotalProvider unconfiguredKeyProvider;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        configuredProvider = new VirusTotalProvider(true, "mock-vt-api-key-12345", 3000, objectMapper, null);
        disabledProvider = new VirusTotalProvider(false, "mock-vt-api-key-12345", 3000, objectMapper, null);
        unconfiguredKeyProvider = new VirusTotalProvider(true, "   ", 3000, objectMapper, null);
    }

    @Test
    @DisplayName("1. Provider identifier name is 'VirusTotal'")
    void testProviderName() {
        assertEquals("VirusTotal", configuredProvider.getProviderName());
    }

    @Test
    @DisplayName("2. Configuration status depends on enabled flag and valid non-empty API key")
    void testIsConfigured() {
        assertTrue(configuredProvider.isConfigured());
        assertFalse(disabledProvider.isConfigured());
        assertFalse(unconfiguredKeyProvider.isConfigured());
    }

    @Test
    @DisplayName("3. URL identifier is encoded as RFC 4648 Base64URL without padding")
    void testComputeUrlIdentifier() {
        String url = "https://example.com/test?param=1";
        String expected = Base64.getUrlEncoder().withoutPadding().encodeToString(url.getBytes(StandardCharsets.UTF_8));
        String actual = configuredProvider.computeUrlIdentifier(url);

        assertEquals(expected, actual);
        assertFalse(actual.contains("="));
        assertFalse(actual.contains("+"));
        assertFalse(actual.contains("/"));
    }

    @Test
    @DisplayName("4. URL identifier computation throws on null or empty input")
    void testComputeUrlIdentifierInvalidInput() {
        assertThrows(IllegalArgumentException.class, () -> configuredProvider.computeUrlIdentifier(null));
        assertThrows(IllegalArgumentException.class, () -> configuredProvider.computeUrlIdentifier("   "));
    }

    @Test
    @DisplayName("5. Disabled provider returns UNCONFIGURED result safely without network call")
    void testDisabledProviderCheckUrl() {
        ThreatIntelligenceResult result = disabledProvider.checkUrl("https://example.com");

        assertNotNull(result);
        assertEquals(ThreatIntelStatus.UNCONFIGURED, result.getStatus());
        assertFalse(result.isAvailable());
        assertFalse(result.isMalicious());
        assertEquals("VirusTotal", result.getProvider());
    }

    @Test
    @DisplayName("6. Parse clean/harmless VirusTotal v3 JSON response")
    void testParseCleanResponse() {
        String cleanJson = """
                {
                  "data": {
                    "id": "u-clean-id",
                    "type": "url",
                    "attributes": {
                      "reputation": 100,
                      "last_analysis_stats": {
                        "malicious": 0,
                        "suspicious": 0,
                        "undetected": 10,
                        "harmless": 78,
                        "timeout": 0
                      }
                    }
                  }
                }
                """;

        ThreatIntelligenceResult result = configuredProvider.parseVirusTotalResponse(cleanJson);

        assertNotNull(result);
        assertEquals(ThreatIntelStatus.AVAILABLE, result.getStatus());
        assertTrue(result.isAvailable());
        assertFalse(result.isMalicious());
        assertFalse(result.isSuspicious());
        assertEquals(0, result.getMaliciousCount());
        assertEquals(0, result.getSuspiciousCount());
        assertEquals(78, result.getHarmlessCount());
        assertEquals(10, result.getUndetectedCount());
        assertEquals(88, result.getTotalVendors());
        assertEquals(100, result.getReputationScore());
        assertTrue(result.getMessage().contains("Verified clean across 88 external security vendor databases"));
    }

    @Test
    @DisplayName("7. Parse malicious VirusTotal v3 JSON response")
    void testParseMaliciousResponse() {
        String maliciousJson = """
                {
                  "data": {
                    "id": "u-malicious-id",
                    "type": "url",
                    "attributes": {
                      "reputation": -50,
                      "last_analysis_stats": {
                        "malicious": 14,
                        "suspicious": 3,
                        "undetected": 20,
                        "harmless": 45,
                        "timeout": 0
                      }
                    }
                  }
                }
                """;

        ThreatIntelligenceResult result = configuredProvider.parseVirusTotalResponse(maliciousJson);

        assertNotNull(result);
        assertEquals(ThreatIntelStatus.AVAILABLE, result.getStatus());
        assertTrue(result.isAvailable());
        assertTrue(result.isMalicious());
        assertFalse(result.isSuspicious()); // Primary classification is malicious
        assertEquals(14, result.getMaliciousCount());
        assertEquals(3, result.getSuspiciousCount());
        assertEquals(45, result.getHarmlessCount());
        assertEquals(82, result.getTotalVendors());
        assertEquals(-50, result.getReputationScore());
        assertTrue(result.getMessage().contains("Flagged as malicious by 14 / 82 security vendor(s)"));
    }

    @Test
    @DisplayName("8. Parse suspicious VirusTotal v3 JSON response")
    void testParseSuspiciousResponse() {
        String suspiciousJson = """
                {
                  "data": {
                    "id": "u-suspicious-id",
                    "type": "url",
                    "attributes": {
                      "reputation": -10,
                      "last_analysis_stats": {
                        "malicious": 0,
                        "suspicious": 5,
                        "undetected": 15,
                        "harmless": 60,
                        "timeout": 0
                      }
                    }
                  }
                }
                """;

        ThreatIntelligenceResult result = configuredProvider.parseVirusTotalResponse(suspiciousJson);

        assertNotNull(result);
        assertEquals(ThreatIntelStatus.AVAILABLE, result.getStatus());
        assertTrue(result.isAvailable());
        assertFalse(result.isMalicious());
        assertTrue(result.isSuspicious());
        assertEquals(0, result.getMaliciousCount());
        assertEquals(5, result.getSuspiciousCount());
        assertEquals(80, result.getTotalVendors());
        assertTrue(result.getMessage().contains("Flagged as suspicious by 5 / 80 security vendor(s)"));
    }

    @Test
    @DisplayName("9. Parse missing attributes node returns NOT_FOUND")
    void testParseMissingAttributes() {
        String missingJson = """
                {
                  "data": {
                    "id": "u-empty-id",
                    "type": "url"
                  }
                }
                """;

        ThreatIntelligenceResult result = configuredProvider.parseVirusTotalResponse(missingJson);

        assertNotNull(result);
        assertEquals(ThreatIntelStatus.NOT_FOUND, result.getStatus());
        assertFalse(result.isAvailable());
    }

    @Test
    @DisplayName("10. Malformed JSON payload returns clean ERROR status without crashing")
    void testParseMalformedJson() {
        String malformedJson = "{ invalid json content ::: ";

        ThreatIntelligenceResult result = configuredProvider.parseVirusTotalResponse(malformedJson);

        assertNotNull(result);
        assertEquals(ThreatIntelStatus.ERROR, result.getStatus());
        assertFalse(result.isAvailable());
    }
}
