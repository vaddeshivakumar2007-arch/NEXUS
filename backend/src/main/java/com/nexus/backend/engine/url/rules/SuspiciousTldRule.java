package com.nexus.backend.engine.url.rules;

import com.nexus.backend.engine.url.model.SecuritySignal;
import com.nexus.backend.engine.url.model.SignalSeverity;
import com.nexus.backend.engine.url.model.UrlFeatures;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.Set;

@Component
@Order(7)
public class SuspiciousTldRule implements UrlSecurityRule {

    private static final Set<String> HIGH_ABUSE_TLDS = Set.of(
            ".zip", ".mov", ".xyz", ".top", ".tk", ".ml", ".ga", ".cf", ".gq", ".buzz", ".icu", ".work"
    );

    @Override
    public Optional<SecuritySignal> evaluate(UrlFeatures features) {
        String tld = features.getTld();
        if (tld != null && HIGH_ABUSE_TLDS.contains(tld.toLowerCase())) {
            return Optional.of(new SecuritySignal(
                    "HIGH_ABUSE_TLD",
                    "DOMAIN_REPUTATION",
                    SignalSeverity.LOW,
                    12,
                    "Destination uses a top-level domain frequently associated with low-cost spam or disposable phishing domains (" + tld + ")"
            ));
        }
        return Optional.empty();
    }
}
