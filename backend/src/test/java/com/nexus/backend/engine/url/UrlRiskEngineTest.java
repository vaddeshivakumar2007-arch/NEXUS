package com.nexus.backend.engine.url;

import com.nexus.backend.dto.UrlAnalysisResponse;
import com.nexus.backend.engine.url.rules.*;
import com.nexus.backend.ml.MlFeatureMapper;
import com.nexus.backend.ml.MlRiskService;
import com.nexus.backend.ml.client.MlRiskClient;
import com.nexus.backend.ml.model.MlRiskFeatures;
import com.nexus.backend.ml.model.MlRiskResult;
import com.nexus.backend.threatintel.ThreatIntelligenceProvider;
import com.nexus.backend.threatintel.ThreatIntelligenceService;
import com.nexus.backend.threatintel.model.ThreatIntelligenceResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class UrlRiskEngineTest {

    private UrlRiskEngine urlRiskEngine;
    private UrlFeatureExtractor featureExtractor;
    private List<UrlSecurityRule> standardRules;

    @BeforeEach
    void setUp() {
        featureExtractor = new UrlFeatureExtractor();
        standardRules = List.of(
                new HttpsRule(),
                new IpAddressRule(),
                new LongUrlRule(),
                new SuspiciousKeywordRule(),
                new ExcessiveSubdomainRule(),
                new SpecialCharacterRule(),
                new SuspiciousTldRule(),
                new QueryParameterRule(),
                new EncodedCharacterRule(),
                new PortRule()
        );
        ThreatIntelligenceService mockThreatIntel = new ThreatIntelligenceService(Collections.emptyList());
        urlRiskEngine = new UrlRiskEngine(featureExtractor, standardRules, mockThreatIntel);
    }

    @Test
    @DisplayName("1. Clean HTTPS URL (https://example.com) should have LOW risk score")
    void testCleanHttpsUrl() {
        UrlAnalysisResponse response = urlRiskEngine.analyze("https://example.com");
        assertEquals("LOW", response.getRiskLevel());
        assertEquals(0, response.getRiskScore());
        assertTrue(response.getReasons().stream().anyMatch(r -> r.contains("HTTPS encryption is enabled")));
    }

    @Test
    @DisplayName("2. Insecure HTTP URL (http://example.com) should trigger Insecure Transport rule")
    void testInsecureHttpUrl() {
        UrlAnalysisResponse response = urlRiskEngine.analyze("http://example.com");
        assertEquals("LOW", response.getRiskLevel());
        assertEquals(20, response.getRiskScore());
        assertTrue(response.getReasons().stream().anyMatch(r -> r.contains("unencrypted HTTP")));
    }

    @Test
    @DisplayName("3. Direct IP Host with Login Keyword (http://192.168.1.10/login) should have HIGH risk score")
    void testDirectIpWithLogin() {
        UrlAnalysisResponse response = urlRiskEngine.analyze("http://192.168.1.10/login");
        assertEquals("HIGH", response.getRiskLevel());
        assertEquals(63, response.getRiskScore());
        assertTrue(response.getReasons().stream().anyMatch(r -> r.contains("raw IP address")));
    }

    @Test
    @DisplayName("4. HTTP with multiple keywords (http://example.com/verify-account) should have MEDIUM risk score")
    void testMultipleKeywords() {
        UrlAnalysisResponse response = urlRiskEngine.analyze("http://example.com/verify-account");
        assertEquals("MEDIUM", response.getRiskLevel());
        assertEquals(36, response.getRiskScore());
        assertTrue(response.getReasons().stream().anyMatch(r -> r.contains("sensitive authentication")));
    }

    @Test
    @DisplayName("5. Excessively Long URL (>200 chars) should trigger Long URL rule")
    void testExcessivelyLongUrl() {
        String longUrl = "https://example.com/path/" + "a".repeat(220);
        UrlAnalysisResponse response = urlRiskEngine.analyze(longUrl);
        assertTrue(response.getRiskScore() >= 20);
        assertTrue(response.getReasons().stream().anyMatch(r -> r.contains("excessively long")));
    }

    @Test
    @DisplayName("6. URL containing '@' character should trigger Evasion rule")
    void testAtSymbolEvasion() {
        UrlAnalysisResponse response = urlRiskEngine.analyze("https://google.com@phishing-portal.com");
        assertEquals("MEDIUM", response.getRiskLevel());
        assertEquals(30, response.getRiskScore());
        assertTrue(response.getReasons().stream().anyMatch(r -> r.contains("'@' character")));
    }

    @Test
    @DisplayName("7. URL with deeply nested subdomains should trigger Subdomain rule")
    void testExcessiveSubdomains() {
        UrlAnalysisResponse response = urlRiskEngine.analyze("https://login.account.security.update.example.com");
        assertTrue(response.getRiskScore() >= 15);
        assertTrue(response.getReasons().stream().anyMatch(r -> r.contains("High subdomain nesting depth")));
    }

    @Test
    @DisplayName("8. URL with open redirect query parameter should trigger Query rule")
    void testOpenRedirectQuery() {
        UrlAnalysisResponse response = urlRiskEngine.analyze("https://example.com/login?redirect=http://attacker.com");
        assertTrue(response.getRiskScore() >= 15);
        assertTrue(response.getReasons().stream().anyMatch(r -> r.contains("Embedded redirection parameter")));
    }

    @Test
    @DisplayName("9. Malformed URL syntax should return HIGH risk with explanation")
    void testMalformedUrl() {
        UrlAnalysisResponse response = urlRiskEngine.analyze("http://[invalid-host:::syntax");
        assertEquals("HIGH", response.getRiskLevel());
        assertEquals(75, response.getRiskScore());
        assertTrue(response.getReasons().stream().anyMatch(r -> r.contains("Malformed URL")));
    }

    @Test
    @DisplayName("10. Blank or Empty URL should be handled safely")
    void testBlankUrl() {
        UrlAnalysisResponse response = urlRiskEngine.analyze("   ");
        assertEquals("CRITICAL", response.getRiskLevel());
        assertEquals(100, response.getRiskScore());
    }

    @Test
    @DisplayName("11. URL with obfuscated percent-encoding should trigger Encoded Character rule")
    void testPercentEncodedUrl() {
        UrlAnalysisResponse response = urlRiskEngine.analyze("https://example.com/path%20%2e%2f");
        assertTrue(response.getRiskScore() >= 10);
        assertTrue(response.getReasons().stream().anyMatch(r -> r.contains("percent-encoded")));
    }

    @Test
    @DisplayName("12. URL with non-standard web port (e.g. :8888) should trigger Port rule")
    void testNonStandardPort() {
        UrlAnalysisResponse response = urlRiskEngine.analyze("https://example.com:8888/dashboard");
        assertTrue(response.getRiskScore() >= 15);
        assertTrue(response.getReasons().stream().anyMatch(r -> r.contains("non-standard web port")));
    }

    @Test
    @DisplayName("13. External Threat Intelligence boosts score when malicious detected")
    void testThreatIntelligenceMaliciousBoost() {
        ThreatIntelligenceProvider mockProvider = new ThreatIntelligenceProvider() {
            @Override
            public ThreatIntelligenceResult checkUrl(String url) {
                return ThreatIntelligenceResult.available(
                        "VirusTotal", true, false, 12, 0, 70, 0, 82, -50, "Flagged as malicious by 12 vendors."
                );
            }
            @Override
            public String getProviderName() { return "VirusTotal"; }
            @Override
            public boolean isConfigured() { return true; }
        };

        ThreatIntelligenceService activeService = new ThreatIntelligenceService(List.of(mockProvider));
        UrlRiskEngine engineWithThreatIntel = new UrlRiskEngine(featureExtractor, List.of(new HttpsRule()), activeService);
        UrlAnalysisResponse response = engineWithThreatIntel.analyze("https://example.com");

        assertEquals("CRITICAL", response.getRiskLevel());
        assertTrue(response.getRiskScore() >= 85);
        assertTrue(response.getReasons().stream().anyMatch(r -> r.contains("VirusTotal")));
    }

    @Test
    @DisplayName("14. External Threat Intelligence elevates score when suspicious detected")
    void testThreatIntelligenceSuspiciousBoost() {
        ThreatIntelligenceProvider mockProvider = new ThreatIntelligenceProvider() {
            @Override
            public ThreatIntelligenceResult checkUrl(String url) {
                return ThreatIntelligenceResult.available(
                        "VirusTotal", false, true, 0, 4, 70, 10, 84, -10, "Flagged as suspicious by 4 vendors."
                );
            }
            @Override
            public String getProviderName() { return "VirusTotal"; }
            @Override
            public boolean isConfigured() { return true; }
        };

        ThreatIntelligenceService activeService = new ThreatIntelligenceService(List.of(mockProvider));
        UrlRiskEngine engineWithThreatIntel = new UrlRiskEngine(featureExtractor, List.of(new HttpsRule()), activeService);
        UrlAnalysisResponse response = engineWithThreatIntel.analyze("https://example.com");

        assertEquals("HIGH", response.getRiskLevel());
        assertTrue(response.getRiskScore() >= 60);
        assertTrue(response.getReasons().stream().anyMatch(r -> r.contains("VirusTotal")));
    }

    @Test
    @DisplayName("15. Clean Threat Intelligence preserves low baseline score")
    void testThreatIntelligenceCleanPreservesBaseline() {
        ThreatIntelligenceProvider mockProvider = new ThreatIntelligenceProvider() {
            @Override
            public ThreatIntelligenceResult checkUrl(String url) {
                return ThreatIntelligenceResult.available(
                        "VirusTotal", false, false, 0, 0, 85, 0, 85, 100, "Verified clean across 85 vendors."
                );
            }
            @Override
            public String getProviderName() { return "VirusTotal"; }
            @Override
            public boolean isConfigured() { return true; }
        };

        ThreatIntelligenceService activeService = new ThreatIntelligenceService(List.of(mockProvider));
        UrlRiskEngine engineWithThreatIntel = new UrlRiskEngine(featureExtractor, standardRules, activeService);
        UrlAnalysisResponse response = engineWithThreatIntel.analyze("https://example.com");

        assertEquals("LOW", response.getRiskLevel());
        assertEquals(0, response.getRiskScore());
        assertTrue(response.getReasons().stream().anyMatch(r -> r.contains("Verified clean")));
    }

    @Test
    @DisplayName("16. Rate limited or unavailable threat intelligence completes using local rules cleanly")
    void testThreatIntelligenceRateLimitedGracefulFallback() {
        ThreatIntelligenceProvider rateLimitedProvider = new ThreatIntelligenceProvider() {
            @Override
            public ThreatIntelligenceResult checkUrl(String url) {
                return ThreatIntelligenceResult.rateLimited("VirusTotal", "Rate limit reached.");
            }
            @Override
            public String getProviderName() { return "VirusTotal"; }
            @Override
            public boolean isConfigured() { return true; }
        };

        ThreatIntelligenceService service = new ThreatIntelligenceService(List.of(rateLimitedProvider));
        UrlRiskEngine engine = new UrlRiskEngine(featureExtractor, standardRules, service);
        UrlAnalysisResponse response = engine.analyze("http://example.com");

        assertEquals(20, response.getRiskScore());
        assertEquals("LOW", response.getRiskLevel());
        assertTrue(response.getReasons().stream().anyMatch(r -> r.contains("Rate limit reached")));
    }

    @Test
    @DisplayName("17. Score is strictly clamped between 0 and 100 even when multiple severe signals combine")
    void testScoreClampingInvariant() {
        ThreatIntelligenceProvider maliciousProvider = new ThreatIntelligenceProvider() {
            @Override
            public ThreatIntelligenceResult checkUrl(String url) {
                return ThreatIntelligenceResult.available(
                        "VirusTotal", true, false, 30, 5, 10, 0, 45, -80, "Severe malware"
                );
            }
            @Override
            public String getProviderName() { return "VirusTotal"; }
            @Override
            public boolean isConfigured() { return true; }
        };

        ThreatIntelligenceService service = new ThreatIntelligenceService(List.of(maliciousProvider));
        UrlRiskEngine engine = new UrlRiskEngine(featureExtractor, standardRules, service);

        String complexMaliciousUrl = "http://192.168.1.1:8888/login/verify-password-secure-portal/" + "a".repeat(220);
        UrlAnalysisResponse response = engine.analyze(complexMaliciousUrl);

        assertEquals(100, response.getRiskScore());
        assertEquals("CRITICAL", response.getRiskLevel());
    }

    @Test
    @DisplayName("18. ML Risk model enriches risk score when high probability is predicted")
    void testMlRiskScoreEnrichment() {
        MlRiskClient mockMlClient = new MlRiskClient() {
            @Override
            public MlRiskResult predictRisk(MlRiskFeatures features) {
                return MlRiskResult.available(
                        "nexus-url-rf-v1.0.0", "1.0", 0.92, "HIGH_RISK", "HIGH",
                        List.of("is_ip_address", "suspicious_keyword_count"),
                        "High probability"
                );
            }
            @Override
            public boolean isConfigured() { return true; }
        };

        MlRiskService mlService = new MlRiskService(mockMlClient, new MlFeatureMapper());
        ThreatIntelligenceService mockThreatIntel = new ThreatIntelligenceService(Collections.emptyList());
        UrlRiskEngine engineWithMl = new UrlRiskEngine(featureExtractor, standardRules, mockThreatIntel, mlService);

        UrlAnalysisResponse response = engineWithMl.analyze("http://example.com/verify-account");

        // Baseline score was 36 (HTTP + keyword). ML boosts it to >= 51 (36+15)
        assertTrue(response.getRiskScore() >= 51);
        assertTrue(response.getReasons().stream().anyMatch(r -> r.contains("Machine Learning Model")));
    }

    @Test
    @DisplayName("19. Multi-layer synthesis combines Local Rules, Threat Intelligence, and ML Intelligence")
    void testMultiLayerSynthesis() {
        ThreatIntelligenceProvider threatProvider = new ThreatIntelligenceProvider() {
            @Override
            public ThreatIntelligenceResult checkUrl(String url) {
                return ThreatIntelligenceResult.available(
                        "VirusTotal", false, true, 0, 3, 70, 5, 78, -15, "Suspicious activity detected"
                );
            }
            @Override
            public String getProviderName() { return "VirusTotal"; }
            @Override
            public boolean isConfigured() { return true; }
        };

        MlRiskClient mlClient = new MlRiskClient() {
            @Override
            public MlRiskResult predictRisk(MlRiskFeatures features) {
                return MlRiskResult.available(
                        "nexus-url-rf-v1.0.0", "1.0", 0.88, "HIGH_RISK", "HIGH",
                        List.of("is_ip_address"), "High probability"
                );
            }
            @Override
            public boolean isConfigured() { return true; }
        };

        ThreatIntelligenceService threatIntelService = new ThreatIntelligenceService(List.of(threatProvider));
        MlRiskService mlService = new MlRiskService(mlClient, new MlFeatureMapper());
        UrlRiskEngine engine = new UrlRiskEngine(featureExtractor, standardRules, threatIntelService, mlService);

        UrlAnalysisResponse response = engine.analyze("http://192.168.1.1/login");

        assertEquals("CRITICAL", response.getRiskLevel());
        assertTrue(response.getRiskScore() >= 80);
        assertTrue(response.getReasons().stream().anyMatch(r -> r.contains("Threat Intelligence")));
        assertTrue(response.getReasons().stream().anyMatch(r -> r.contains("Machine Learning")));
    }

    @Test
    @DisplayName("20. ML service failure, timeout, or disabled state preserves local engine operation")
    void testMlFailureGracefulFallback() {
        MlRiskClient failingMlClient = new MlRiskClient() {
            @Override
            public MlRiskResult predictRisk(MlRiskFeatures features) {
                return MlRiskResult.timeout("ML service timed out");
            }
            @Override
            public boolean isConfigured() { return true; }
        };

        MlRiskService mlService = new MlRiskService(failingMlClient, new MlFeatureMapper());
        ThreatIntelligenceService mockThreatIntel = new ThreatIntelligenceService(Collections.emptyList());
        UrlRiskEngine engine = new UrlRiskEngine(featureExtractor, standardRules, mockThreatIntel, mlService);

        UrlAnalysisResponse response = engine.analyze("http://example.com");

        assertEquals(20, response.getRiskScore());
        assertEquals("LOW", response.getRiskLevel());
        assertTrue(response.getReasons().stream().anyMatch(r -> r.contains("unencrypted HTTP")));
    }
}
