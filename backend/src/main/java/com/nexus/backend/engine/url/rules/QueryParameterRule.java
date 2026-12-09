package com.nexus.backend.engine.url.rules;

import com.nexus.backend.engine.url.model.SecuritySignal;
import com.nexus.backend.engine.url.model.SignalSeverity;
import com.nexus.backend.engine.url.model.UrlFeatures;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@Order(8)
public class QueryParameterRule implements UrlSecurityRule {

    @Override
    public Optional<SecuritySignal> evaluate(UrlFeatures features) {
        String query = features.getQuery();
        if (query != null && !query.isEmpty()) {
            if (query.contains("http://") || query.contains("https://") || query.contains("redirect=") || query.contains("url=") || query.contains("next=")) {
                return Optional.of(new SecuritySignal(
                        "SUSPICIOUS_REDIRECT_PARAMETER",
                        "PARAMETER_ANALYSIS",
                        SignalSeverity.MEDIUM,
                        15,
                        "Embedded redirection parameter detected in query string (potential open-redirect threat)"
                ));
            } else if (features.getQueryParamCount() >= 5) {
                return Optional.of(new SecuritySignal(
                        "EXCESSIVE_QUERY_PARAMETERS",
                        "PARAMETER_ANALYSIS",
                        SignalSeverity.LOW,
                        8,
                        "Unusually large number of query parameters (" + features.getQueryParamCount() + ")"
                ));
            }
        }
        return Optional.empty();
    }
}
