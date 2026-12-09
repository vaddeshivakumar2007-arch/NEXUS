package com.nexus.backend.phishing;

import com.nexus.backend.engine.url.UrlFeatureExtractor;
import com.nexus.backend.engine.url.UrlRiskEngine;
import com.nexus.backend.engine.url.rules.HttpsRule;
import com.nexus.backend.engine.url.rules.IpAddressRule;
import com.nexus.backend.phishing.dto.PhishingAnalysisResponse;
import com.nexus.backend.phishing.engine.MessageFeatureExtractor;
import com.nexus.backend.phishing.engine.PhishingEngine;
import com.nexus.backend.phishing.model.SignalCategory;
import com.nexus.backend.phishing.rule.*;
import com.nexus.backend.threatintel.ThreatIntelligenceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PhishingEngineTest {

    private PhishingEngine phishingEngine;

    @BeforeEach
    void setUp() {
        MessageFeatureExtractor extractor = new MessageFeatureExtractor();
        UrlFeatureExtractor urlExtractor = new UrlFeatureExtractor();
        ThreatIntelligenceService mockThreatIntel = new ThreatIntelligenceService(Collections.emptyList());
        UrlRiskEngine urlRiskEngine = new UrlRiskEngine(urlExtractor, List.of(new HttpsRule(), new IpAddressRule()), mockThreatIntel);

        List<PhishingRule> rules = List.of(
                new UrgencyRule(),
                new ThreatLanguageRule(),
                new CredentialRequestRule(),
                new FinancialRequestRule(),
                new RewardRule(),
                new SuspiciousLinkRule(urlRiskEngine),
                new ImpersonationSignalRule(),
                new SocialEngineeringPatternRule()
        );

        phishingEngine = new PhishingEngine(extractor, rules);
    }

    @Test
    @DisplayName("A. Normal conversational message should yield LOW risk score")
    void testNormalMessage() {
        PhishingAnalysisResponse response = phishingEngine.analyze("Hey, are we meeting at 5 PM today for coffee?");
        assertEquals("LOW", response.getRiskLevel());
        assertEquals(0, response.getRiskScore());
        assertTrue(response.getSignals().isEmpty());
    }

    @Test
    @DisplayName("B. Urgent account suspension threat should produce elevated risk")
    void testUrgentAccountSuspension() {
        PhishingAnalysisResponse response = phishingEngine.analyze("URGENT! Your account will be suspended today. Verify immediately.");
        assertTrue(response.getRiskScore() >= 40);
        assertTrue(response.getSignals().stream().anyMatch(s -> s.getCategory() == SignalCategory.URGENCY));
        assertTrue(response.getSignals().stream().anyMatch(s -> s.getCategory() == SignalCategory.THREAT));
    }

    @Test
    @DisplayName("C. Direct password and OTP request should yield CRITICAL risk")
    void testCredentialHarvesting() {
        PhishingAnalysisResponse response = phishingEngine.analyze("Your account has a security issue. Send your password and OTP to verify.");
        assertTrue(response.getRiskScore() >= 60);
        assertTrue(response.getSignals().stream().anyMatch(s -> s.getCategory() == SignalCategory.CREDENTIAL_REQUEST));
    }

    @Test
    @DisplayName("D. Payment failure with update card link should yield HIGH risk")
    void testFinancialPhishing() {
        PhishingAnalysisResponse response = phishingEngine.analyze("Payment failed. Click the link immediately to update your bank card details: http://pay-update.com");
        assertTrue(response.getRiskScore() >= 60);
        assertTrue(response.getSignals().stream().anyMatch(s -> s.getCategory() == SignalCategory.FINANCIAL));
        assertTrue(response.getSignals().stream().anyMatch(s -> s.getCategory() == SignalCategory.SUSPICIOUS_LINK));
    }

    @Test
    @DisplayName("E. Prize/lottery lure should trigger Reward and Lure signals")
    void testPrizeScam() {
        PhishingAnalysisResponse response = phishingEngine.analyze("Congratulations! You won a free prize. Claim your bonus now at http://win-lottery.xyz");
        assertTrue(response.getRiskScore() >= 30);
        assertTrue(response.getSignals().stream().anyMatch(s -> s.getCategory() == SignalCategory.REWARD));
    }

    @Test
    @DisplayName("F. Account locked with embedded login link should trigger multi-signal compounding rules")
    void testAccountLockedWithLink() {
        PhishingAnalysisResponse response = phishingEngine.analyze("Your bank account is locked. Login immediately at http://192.168.1.10/login");
        assertTrue(response.getRiskScore() >= 70);
        assertTrue(response.getSignals().stream().anyMatch(s -> s.getCategory() == SignalCategory.SOCIAL_ENGINEERING));
    }

    @Test
    @DisplayName("G. Standard notification without urgency triggers yields LOW risk")
    void testStandardNotification() {
        PhishingAnalysisResponse response = phishingEngine.analyze("Your monthly statement is ready to view in your online account portal.");
        assertEquals("LOW", response.getRiskLevel());
        assertTrue(response.getRiskScore() < 30);
    }
}
