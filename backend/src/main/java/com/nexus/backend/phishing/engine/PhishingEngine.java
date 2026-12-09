package com.nexus.backend.phishing.engine;

import com.nexus.backend.phishing.dto.PhishingAnalysisResponse;
import com.nexus.backend.phishing.model.MessageFeatures;
import com.nexus.backend.phishing.model.PhishingSignal;
import com.nexus.backend.phishing.rule.PhishingRule;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class PhishingEngine {

    private final MessageFeatureExtractor featureExtractor;
    private final List<PhishingRule> phishingRules;

    public PhishingEngine(MessageFeatureExtractor featureExtractor, List<PhishingRule> phishingRules) {
        this.featureExtractor = featureExtractor;
        this.phishingRules = phishingRules;
    }

    /**
     * Executes modular social engineering and phishing evaluation over text.
     */
    public PhishingAnalysisResponse analyze(String rawMessage) {
        if (rawMessage == null || rawMessage.trim().isEmpty()) {
            return new PhishingAnalysisResponse(
                    0,
                    "LOW",
                    List.of(),
                    List.of("Message is empty."),
                    "No content provided for analysis.",
                    Instant.now()
            );
        }

        // 1. Extract Natural Language & Structural Features
        MessageFeatures features = featureExtractor.extractFeatures(rawMessage);

        // 2. Evaluate Independent Rules
        List<PhishingSignal> signals = new ArrayList<>();
        for (PhishingRule rule : phishingRules) {
            Optional<PhishingSignal> signal = rule.evaluate(features);
            signal.ifPresent(signals::add);
        }

        // 3. Score Aggregation & Normalization
        int rawScore = 0;
        for (PhishingSignal signal : signals) {
            rawScore += signal.getScore();
        }

        int finalScore = Math.min(100, Math.max(0, rawScore));

        // 4. Generate Explanations
        List<String> reasons = signals.stream()
                .map(PhishingSignal::getExplanation)
                .collect(Collectors.toList());

        if (reasons.isEmpty()) {
            reasons.add("Message exhibits standard conversational language with no typical social engineering triggers detected.");
        }

        // 5. Determine Risk Level & Recommendation
        String riskLevel;
        String recommendation;

        if (finalScore >= 80) {
            riskLevel = "CRITICAL";
            recommendation = "Treat this message as highly suspicious. Do not click links, provide credentials/OTPs, transfer money, or follow urgent instructions.";
        } else if (finalScore >= 60) {
            riskLevel = "HIGH";
            recommendation = "Do not provide credentials, OTPs, payment details, or personal data. Verify the sender through an official, independent channel.";
        } else if (finalScore >= 30) {
            riskLevel = "MEDIUM";
            recommendation = "Proceed with caution. Independently verify the sender's identity before complying with any requests.";
        } else {
            riskLevel = "LOW";
            recommendation = "Message shows few phishing indicators, but always remain cautious with unexpected requests.";
        }

        return new PhishingAnalysisResponse(
                finalScore,
                riskLevel,
                signals,
                reasons,
                recommendation,
                Instant.now()
        );
    }
}
