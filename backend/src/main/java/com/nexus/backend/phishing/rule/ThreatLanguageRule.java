package com.nexus.backend.phishing.rule;

import com.nexus.backend.engine.url.model.SignalSeverity;
import com.nexus.backend.phishing.model.MessageFeatures;
import com.nexus.backend.phishing.model.PhishingSignal;
import com.nexus.backend.phishing.model.SignalCategory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@Order(2)
public class ThreatLanguageRule implements PhishingRule {

    @Override
    public Optional<PhishingSignal> evaluate(MessageFeatures features) {
        if (!features.getThreatKeywords().isEmpty()) {
            int score = Math.min(25, features.getThreatKeywords().size() * 12);
            return Optional.of(new PhishingSignal(
                    "THREAT_COERCION_LANGUAGE",
                    SignalCategory.THREAT,
                    SignalSeverity.HIGH,
                    score,
                    "Message uses fear, account suspension, or coercive threat language (Indicators: " + String.join(", ", features.getThreatKeywords()) + ")"
            ));
        }
        return Optional.empty();
    }
}
