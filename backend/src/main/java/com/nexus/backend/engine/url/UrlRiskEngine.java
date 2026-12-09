package com.nexus.backend.engine.url;

import com.nexus.backend.dto.UrlAnalysisResponse;
import com.nexus.backend.engine.url.model.SecuritySignal;
import com.nexus.backend.engine.url.model.UrlFeatures;
import com.nexus.backend.engine.url.rules.UrlSecurityRule;
import com.nexus.backend.ml.MlFeatureMapper;
import com.nexus.backend.ml.MlRiskService;
import com.nexus.backend.ml.client.HttpMlRiskClient;
import com.nexus.backend.ml.model.MlRiskResult;
import com.nexus.backend.ml.model.MlRiskStatus;
import com.nexus.backend.threatintel.ThreatIntelligenceService;
import com.nexus.backend.threatintel.model.ThreatIntelStatus;
import com.nexus.backend.threatintel.model.ThreatIntelligenceResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Core explainable URL Risk Engine.
 * Multi-layer cyber defense synthesizing:
 * 1. Local Modular Rule-Based Heuristics (Deterministic first line of defense)
 * 2. Multi-Vendor External Threat Intelligence Layer
 * 3. Machine Learning Risk Intelligence Model
 *
 * RESILIENCE GUARANTEE:
 * External services (Threat Intel & ML) enrich results but are non-blocking.
 * If either fails or is disabled, NEXUS completes deterministic risk evaluation offline.
 */
@Component
public class UrlRiskEngine {

    private final UrlFeatureExtractor featureExtractor;
    private final List<UrlSecurityRule> securityRules;
    private final ThreatIntelligenceService threatIntelligenceService;
    private final MlRiskService mlRiskService;

    @Autowired
    public UrlRiskEngine(
            UrlFeatureExtractor featureExtractor,
            List<UrlSecurityRule> securityRules,
            ThreatIntelligenceService threatIntelligenceService,
            MlRiskService mlRiskService) {
        this.featureExtractor = featureExtractor;
        this.securityRules = securityRules;
        this.threatIntelligenceService = threatIntelligenceService;
        this.mlRiskService = mlRiskService != null
                ? mlRiskService
                : new MlRiskService(new HttpMlRiskClient(false, "", 2000), new MlFeatureMapper());
    }

    public UrlRiskEngine(
            UrlFeatureExtractor featureExtractor,
            List<UrlSecurityRule> securityRules,
            ThreatIntelligenceService threatIntelligenceService) {
        this(
                featureExtractor,
                securityRules,
                threatIntelligenceService,
                new MlRiskService(new HttpMlRiskClient(false, "", 2000), new MlFeatureMapper())
        );
    }

    public UrlAnalysisResponse analyze(String rawUrl) {
        if (rawUrl == null || rawUrl.trim().isEmpty()) {
            List<String> reasons = List.of("URL cannot be empty or blank.");
            return new UrlAnalysisResponse(rawUrl, 100, "CRITICAL", reasons, "Invalid empty input.", Instant.now());
        }

        String targetUrl = rawUrl.trim();

        // 1. Feature Extraction (RFC 3986 parse, domain, obfuscation metrics)
        UrlFeatures features = featureExtractor.extractFeatures(targetUrl);

        // 2. Handle Malformed URLs
        if (features.isMalformed()) {
            List<String> reasons = List.of("Malformed URL: Violates RFC 3986 syntax and cannot be parsed safely.");
            return new UrlAnalysisResponse(
                    targetUrl, 75, "HIGH", reasons,
                    "Malformed URL syntax detected. Do not attempt to load or execute this link.", Instant.now()
            );
        }

        // 3. Layer 1: Local Modular Security Rules (First Line of Defense)
        List<SecuritySignal> signals = new ArrayList<>();
        for (UrlSecurityRule rule : securityRules) {
            Optional<SecuritySignal> signal = rule.evaluate(features);
            signal.ifPresent(signals::add);
        }

        int baselineScore = 0;
        for (SecuritySignal signal : signals) {
            baselineScore += signal.getScoreContribution();
        }

        // 4. Layer 2: External Threat Intelligence Layer (Secondary Enrichment)
        ThreatIntelligenceResult threatIntel = threatIntelligenceService.queryThreatIntelligence(targetUrl);
        int postThreatIntelScore = baselineScore;

        if (threatIntel.isAvailable()) {
            if (threatIntel.isMalicious()) {
                // Known malicious telemetry escalates score into CRITICAL threshold
                postThreatIntelScore = Math.min(100, Math.max(baselineScore + 40, 85));
            } else if (threatIntel.isSuspicious()) {
                // Suspicious telemetry elevates score into HIGH threshold
                postThreatIntelScore = Math.min(100, Math.max(baselineScore + 20, 60));
            }
        }

        // 5. Layer 3: Machine Learning Risk Intelligence Model (Statistical Enrichment)
        MlRiskResult mlResult = mlRiskService.evaluateUrl(features);
        int finalScore = postThreatIntelScore;

        if (mlResult.isAvailable()) {
            double prob = mlResult.getRiskProbability();
            if (prob >= 0.85) {
                // Very high ML phishing probability boosts score with lower bound 65
                finalScore = Math.min(100, Math.max(postThreatIntelScore + 15, 65));
            } else if (prob >= 0.65) {
                // Elevated ML probability adds bounded modifier
                finalScore = Math.min(100, Math.max(postThreatIntelScore + 10, 45));
            }
        }

        // Enforce strict 0 <= finalScore <= 100 invariant
        finalScore = Math.min(100, Math.max(0, finalScore));

        // 6. Generate Human-Readable Explanations across all 3 layers
        List<String> reasons = signals.stream()
                .map(SecuritySignal::getExplanation)
                .collect(Collectors.toList());

        if (features.isHttps() && signals.stream().noneMatch(s -> "INSECURE_TRANSPORT".equals(s.getName()))) {
            reasons.add(0, "HTTPS encryption is enabled (Positive signal).");
        }

        // Attach Threat Intelligence explanation
        if (threatIntel.getStatus() == ThreatIntelStatus.AVAILABLE) {
            String cacheNote = threatIntel.isCached() ? " [Cached]" : "";
            reasons.add("Threat Intelligence (" + threatIntel.getProvider() + "): " + threatIntel.getMessage() + cacheNote);
        } else if (threatIntel.getStatus() == ThreatIntelStatus.NOT_FOUND) {
            reasons.add("Threat Intelligence (" + threatIntel.getProvider() + "): Indicator not cataloged in external threat database.");
        } else if (threatIntel.getStatus() == ThreatIntelStatus.RATE_LIMITED) {
            reasons.add("Threat Intelligence (" + threatIntel.getProvider() + "): Rate limit reached; completed using local heuristic rules.");
        }

        // Attach Machine Learning explanation
        if (mlResult.getStatus() == MlRiskStatus.AVAILABLE) {
            int pct = (int) Math.round(mlResult.getRiskProbability() * 100);
            String featuresSummary = mlResult.getContributingFeatures().isEmpty()
                    ? ""
                    : " (Key factors: " + String.join(", ", mlResult.getContributingFeatures()) + ")";
            reasons.add(String.format("Machine Learning Model (%s): Estimated risk probability %d%% [%s]%s.",
                    mlResult.getModelVersion(), pct, mlResult.getClassification(), featuresSummary));
        }

        if (reasons.isEmpty()) {
            reasons.add("Standard URL structure with no anomalous risk patterns detected.");
        }

        // 7. Risk Level Categorization & Actionable Recommendation
        String riskLevel;
        String recommendation;

        if (finalScore >= 80) {
            riskLevel = "CRITICAL";
            recommendation = "Severe threat indicators detected. Do not open, click, or interact with this URL.";
        } else if (finalScore >= 60) {
            riskLevel = "HIGH";
            recommendation = "High risk detected. Avoid entering passwords, banking credentials, or downloading any attachments.";
        } else if (finalScore >= 30) {
            riskLevel = "MEDIUM";
            recommendation = "Proceed with caution. Verify the domain identity before providing credentials or personal data.";
        } else {
            riskLevel = "LOW";
            recommendation = "URL appears relatively safe, but always verify the website before entering sensitive credentials.";
        }

        return new UrlAnalysisResponse(targetUrl, finalScore, riskLevel, reasons, recommendation, Instant.now());
    }
}
