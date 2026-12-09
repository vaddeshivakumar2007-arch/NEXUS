package com.nexus.backend.phishing.rule;

import com.nexus.backend.engine.url.model.SignalSeverity;
import com.nexus.backend.phishing.model.MessageFeatures;
import com.nexus.backend.phishing.model.PhishingSignal;
import com.nexus.backend.phishing.model.SignalCategory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@Order(7)
public class ImpersonationSignalRule implements PhishingRule {

    @Override
    public Optional<PhishingSignal> evaluate(MessageFeatures features) {
        if (!features.getImpersonationKeywords().isEmpty()) {
            return Optional.of(new PhishingSignal(
                    "ORGANIZATION_IMPERSONATION_SIGNAL",
                    SignalCategory.IMPERSONATION,
                    SignalSeverity.LOW,
                    10,
                    "Message references high-profile brand/institution entities (" + String.join(", ", features.getImpersonationKeywords()) + ")"
            ));
        }
        return Optional.empty();
    }
}
