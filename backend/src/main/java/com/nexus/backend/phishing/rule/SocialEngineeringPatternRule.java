package com.nexus.backend.phishing.rule;

import com.nexus.backend.engine.url.model.SignalSeverity;
import com.nexus.backend.phishing.model.MessageFeatures;
import com.nexus.backend.phishing.model.PhishingSignal;
import com.nexus.backend.phishing.model.SignalCategory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
@Order(8)
public class SocialEngineeringPatternRule implements PhishingRule {

    @Override
    public Optional<PhishingSignal> evaluate(MessageFeatures features) {
        List<String> matchedPatterns = new ArrayList<>();
        int score = 0;

        boolean hasUrgency = !features.getUrgencyKeywords().isEmpty() || features.isHasUppercaseUrgency();
        boolean hasThreat = !features.getThreatKeywords().isEmpty();
        boolean hasCredentials = !features.getCredentialKeywords().isEmpty();
        boolean hasFinancial = !features.getFinancialKeywords().isEmpty();
        boolean hasRewards = !features.getRewardKeywords().isEmpty();
        boolean hasLinks = !features.getExtractedUrls().isEmpty();
        boolean hasImpersonation = !features.getImpersonationKeywords().isEmpty();

        // 1. Authority + Urgency Pattern
        if (hasImpersonation && hasUrgency) {
            matchedPatterns.add("Authority & Urgency Pairing (impersonating institution while demanding immediate response)");
            score += 15;
        }

        // 2. Fear + Credential Harvesting Pattern
        if (hasThreat && hasCredentials) {
            matchedPatterns.add("Fear & Credential Harvesting (coercive account threat paired with password/OTP request)");
            score += 25;
        }

        // 3. Reward Lure + Embedded Link Pattern
        if (hasRewards && hasLinks) {
            matchedPatterns.add("Reward Lure & External Link (lottery/prize bait directing to an external website)");
            score += 20;
        }

        // 4. Financial Crisis + Action Pattern
        if (hasFinancial && hasUrgency) {
            matchedPatterns.add("Financial Crisis & Immediate Action (payment/account alert demanding fast resolution)");
            score += 15;
        }

        if (!matchedPatterns.isEmpty()) {
            return Optional.of(new PhishingSignal(
                    "COMPOUND_SOCIAL_ENGINEERING_PATTERN",
                    SignalCategory.SOCIAL_ENGINEERING,
                    SignalSeverity.CRITICAL,
                    Math.min(35, score),
                    "High-confidence social engineering attack vector detected: " + String.join("; ", matchedPatterns)
            ));
        }

        return Optional.empty();
    }
}
