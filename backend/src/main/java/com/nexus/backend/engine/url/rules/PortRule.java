package com.nexus.backend.engine.url.rules;

import com.nexus.backend.engine.url.model.SecuritySignal;
import com.nexus.backend.engine.url.model.SignalSeverity;
import com.nexus.backend.engine.url.model.UrlFeatures;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@Order(10)
public class PortRule implements UrlSecurityRule {

    @Override
    public Optional<SecuritySignal> evaluate(UrlFeatures features) {
        if (features.isHasNonStandardPort()) {
            return Optional.of(new SecuritySignal(
                    "NON_STANDARD_PORT",
                    "HOST_INTEGRITY",
                    SignalSeverity.MEDIUM,
                    15,
                    "URL specifies a non-standard web port (:" + features.getPort() + "), commonly seen on rogue hosts or unauthorized proxy services"
            ));
        }
        return Optional.empty();
    }
}
