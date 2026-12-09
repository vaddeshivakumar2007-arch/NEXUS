package com.nexus.backend.phishing.rule;

import com.nexus.backend.engine.url.model.SignalSeverity;
import com.nexus.backend.phishing.model.MessageFeatures;
import com.nexus.backend.phishing.model.PhishingSignal;
import com.nexus.backend.phishing.model.SignalCategory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@Order(1)
public class UrgencyRule implements PhishingRule {

    @Override
    public Optional<PhishingSignal> evaluate(MessageFeatures features) {
        if (!features.getUrgencyKeywords().isEmpty() || features.isHasUppercaseUrgency()) {
            int score = Math.min(20, features.getUrgencyKeywords().size() * 10 + (features.isHasUppercaseUrgency() ? 5 : 0));
            return Optional.of(new PhishingSignal(
                    "ARTIFICIAL_URGENCY",
                    SignalCategory.URGENCY,
                    SignalSeverity.MEDIUM,
                    score,
                    "Message creates artificial urgency or time pressure to force hasty action (Keywords: " + String.join(", ", features.getUrgencyKeywords()) + ")"
            ));
        }
        return Optional.empty();
    }
}
