package com.nexus.backend.engine.url.rules;

import com.nexus.backend.engine.url.model.SecuritySignal;
import com.nexus.backend.engine.url.model.SignalSeverity;
import com.nexus.backend.engine.url.model.UrlFeatures;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@Order(2)
public class IpAddressRule implements UrlSecurityRule {

    @Override
    public Optional<SecuritySignal> evaluate(UrlFeatures features) {
        if (features.isIpAddress()) {
            return Optional.of(new SecuritySignal(
                    "RAW_IP_HOST",
                    "HOST_INTEGRITY",
                    SignalSeverity.HIGH,
                    35,
                    "Destination is a raw IP address instead of a domain name (frequently used in phishing and malware drop sites)"
            ));
        }
        return Optional.empty();
    }
}
