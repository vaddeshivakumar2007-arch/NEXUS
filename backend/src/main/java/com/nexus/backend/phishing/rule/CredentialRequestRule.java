package com.nexus.backend.phishing.rule;

import com.nexus.backend.engine.url.model.SignalSeverity;
import com.nexus.backend.phishing.model.MessageFeatures;
import com.nexus.backend.phishing.model.PhishingSignal;
import com.nexus.backend.phishing.model.SignalCategory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@Order(3)
public class CredentialRequestRule implements PhishingRule {

    @Override
    public Optional<PhishingSignal> evaluate(MessageFeatures features) {
        if (!features.getCredentialKeywords().isEmpty()) {
            int score = Math.min(30, features.getCredentialKeywords().size() * 15);
            return Optional.of(new PhishingSignal(
                    "CREDENTIAL_HARVESTING_REQUEST",
                    SignalCategory.CREDENTIAL_REQUEST,
                    SignalSeverity.CRITICAL,
                    score,
                    "Message requests highly sensitive authentication data (e.g. " + String.join(", ", features.getCredentialKeywords()) + "). Legitimate organizations never request passwords or OTPs via chat/SMS."
            ));
        }
        return Optional.empty();
    }
}
