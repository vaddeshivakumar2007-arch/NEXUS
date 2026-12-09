package com.nexus.backend.engine.url.rules;

import com.nexus.backend.engine.url.model.SecuritySignal;
import com.nexus.backend.engine.url.model.SignalSeverity;
import com.nexus.backend.engine.url.model.UrlFeatures;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@Order(5)
public class ExcessiveSubdomainRule implements UrlSecurityRule {

    @Override
    public Optional<SecuritySignal> evaluate(UrlFeatures features) {
        if (!features.isIpAddress() && features.getSubdomainCount() >= 3) {
            return Optional.of(new SecuritySignal(
                    "EXCESSIVE_SUBDOMAINS",
                    "DOMAIN_REPUTATION",
                    SignalSeverity.MEDIUM,
                    15,
                    "High subdomain nesting depth detected (" + (features.getSubdomainCount() + 1) + " labels), often used in brand masquerading"
            ));
        }
        return Optional.empty();
    }
}
