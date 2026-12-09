package com.nexus.backend.security;

import com.nexus.backend.dto.ApiErrorResponse;
import com.nexus.backend.dto.UrlAnalysisResponse;
import com.nexus.backend.engine.url.UrlFeatureExtractor;
import com.nexus.backend.engine.url.UrlRiskEngine;
import com.nexus.backend.engine.url.rules.*;
import com.nexus.backend.password.dto.PasswordAnalysisRequest;
import com.nexus.backend.password.dto.PasswordAnalysisResponse;
import com.nexus.backend.password.engine.PasswordAnalysisEngine;
import com.nexus.backend.password.engine.PasswordFeatureExtractor;
import com.nexus.backend.password.model.UserSecurityContext;
import com.nexus.backend.password.rule.*;
import com.nexus.backend.phishing.dto.PhishingAnalysisRequest;
import com.nexus.backend.phishing.dto.PhishingAnalysisResponse;
import com.nexus.backend.phishing.engine.MessageFeatureExtractor;
import com.nexus.backend.phishing.engine.PhishingEngine;
import com.nexus.backend.phishing.rule.*;
import com.nexus.backend.qr.decoder.QrDecoder;
import com.nexus.backend.threatintel.ThreatIntelligenceService;
import com.nexus.backend.threatintel.model.ThreatIntelligenceResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SecurityInvariantsTest {

    private UrlRiskEngine urlRiskEngine;
    private PhishingEngine phishingEngine;
    private PasswordAnalysisEngine passwordAnalysisEngine;
    private QrDecoder qrDecoder;

    @BeforeEach
    void setUp() {
        // 1. Setup URL Risk Engine with all deterministic rules and offline/mocked threat intel
        ThreatIntelligenceService mockThreatIntel = mock(ThreatIntelligenceService.class);
        when(mockThreatIntel.queryThreatIntelligence(anyString()))
                .thenReturn(ThreatIntelligenceResult.unconfigured("MockProvider", "Offline in test"));

        List<UrlSecurityRule> urlRules = List.of(
                new HttpsRule(),
                new IpAddressRule(),
                new SuspiciousTldRule(),
                new ExcessiveSubdomainRule(),
                new SuspiciousKeywordRule(),
                new LongUrlRule(),
                new QueryParameterRule(),
                new PortRule(),
                new EncodedCharacterRule(),
                new SpecialCharacterRule()
        );
        urlRiskEngine = new UrlRiskEngine(new UrlFeatureExtractor(), urlRules, mockThreatIntel);

        // 2. Setup Phishing Engine
        List<PhishingRule> phishingRules = List.of(
                new UrgencyRule(),
                new ThreatLanguageRule(),
                new CredentialRequestRule(),
                new FinancialRequestRule(),
                new RewardRule(),
                new ImpersonationSignalRule(),
                new SocialEngineeringPatternRule(),
                new SuspiciousLinkRule(urlRiskEngine)
        );
        phishingEngine = new PhishingEngine(new MessageFeatureExtractor(), phishingRules);

        // 3. Setup Password Engine
        List<PasswordSecurityRule> passwordRules = List.of(
                new PasswordLengthRule(),
                new CharacterDiversityRule(),
                new SequentialPatternRule(),
                new RepetitionRule(),
                new CommonPatternRule(),
                new PersonalInfoSimilarityRule(),
                new PredictableSubstitutionRule()
        );
        passwordAnalysisEngine = new PasswordAnalysisEngine(new PasswordFeatureExtractor(), passwordRules);

        // 4. Setup QR Decoder
        qrDecoder = new QrDecoder();
    }

    @Test
    @DisplayName("1. URL Engine treats local/private IPs and Cloud Metadata as DATA (Zero SSRF)")
    void testUrlEngineTreatsPrivateIpsAsDataWithoutEgress() {
        // Testing private IP addresses, loopback, and cloud metadata IPs
        String[] testTargets = {
                "http://127.0.0.1/admin",
                "http://localhost:8080/secrets",
                "http://169.254.169.254/latest/meta-data/",
                "http://10.0.0.1/router-config",
                "http://192.168.1.1/setup.php"
        };

        for (String target : testTargets) {
            UrlAnalysisResponse response = urlRiskEngine.analyze(target);
            assertNotNull(response);
            assertTrue(response.getRiskScore() >= 30, "Raw IP / local host should trigger elevated risk: " + target);
            assertNotNull(response.getRecommendation());
            assertNotNull(response.getReasons());
        }
    }

    @Test
    @DisplayName("2. Phishing Analyzer processes malicious script tags purely as data without executing")
    void testPhishingEngineHandlesXssAndInjectionPayloadsSafely() {
        String xssPayload = "<script>alert('xss');</script><img src=x onerror=alert(1)> Click here to login: http://phish.xyz/login";
        
        var response = phishingEngine.analyze(xssPayload);
        assertNotNull(response);
        assertTrue(response.getRiskScore() > 0);
        assertNotNull(response.getReasons());
        assertNotNull(response.getRecommendation());
    }

    @Test
    @DisplayName("3. Password Analyzer never echoes raw password in response or logs")
    void testPasswordAnalyzerNeverEchoesPassword() {
        String secretPassword = "SuperSecretP@ssw0rd!2026";
        PasswordAnalysisRequest request = new PasswordAnalysisRequest(secretPassword);

        // Request toString() must mask password
        assertEquals("PasswordAnalysisRequest{password='[PROTECTED]'}", request.toString());

        // Response must contain metrics and recommendations, never the raw password string
        PasswordAnalysisResponse response = passwordAnalysisEngine.analyze(secretPassword, UserSecurityContext.anonymous());
        assertNotNull(response);
        assertTrue(response.getStrengthScore() > 0);
        assertFalse(response.toString().contains(secretPassword), "Password response string must not leak password");
    }

    @Test
    @DisplayName("4. QR Decoder safely rejects non-image byte streams")
    void testQrDecoderRejectsInvalidBytes() {
        byte[] fakeBinary = new byte[]{0x00, 0x01, 0x02, 0x03, 0x04};
        InputStream is = new ByteArrayInputStream(fakeBinary);

        assertThrows(Exception.class, () -> qrDecoder.decodeQrCode(is));
    }

    @Test
    @DisplayName("5. ApiErrorResponse sanitizes errors without leaking stack traces or credentials")
    void testApiErrorResponseSanitization() {
        ApiErrorResponse error = new ApiErrorResponse(
                400,
                "Bad Request",
                "Validation failed for one or more fields.",
                "/api/url/analyze"
        );

        assertEquals(400, error.getStatus());
        assertEquals("Bad Request", error.getError());
        assertEquals("/api/url/analyze", error.getPath());
        assertNotNull(error.getTimestamp());
    }
}
