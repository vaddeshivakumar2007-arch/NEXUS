package com.nexus.backend.engine.url.rules;

import com.nexus.backend.engine.url.model.SecuritySignal;
import com.nexus.backend.engine.url.model.SignalSeverity;
import com.nexus.backend.engine.url.model.UrlFeatures;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@Order(4)
public class SuspiciousKeywordRule implements UrlSecurityRule {

    @Override
    public Optional<SecuritySignal> evaluate(UrlFeatures features) {
        List<String> keywords = features.getMatchedKeywords();
        if (keywords != null && !keywords.isEmpty()) {
            // Calculate score with dampening to prevent disproportionate inflation
            int score = Math.min(25, keywords.size() * 8);
            SignalSeverity severity = keywords.size() >= 2 ? SignalSeverity.MEDIUM : SignalSeverity.LOW;

            return Optional.of(new SecuritySignal(
                    "CREDENTIAL_SOCIAL_ENGINEERING_KEYWORDS",
                    "CONTENT_HEURISTICS",
                    severity,
                    score,
                    "Contains sensitive authentication or urgency keyword(s): " + String.join(", ", keywords)
            ));
        }
        return Optional.empty();
    }
}
