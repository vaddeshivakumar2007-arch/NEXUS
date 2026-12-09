package com.nexus.backend.engine.url.rules;

import com.nexus.backend.engine.url.model.SecuritySignal;
import com.nexus.backend.engine.url.model.SignalSeverity;
import com.nexus.backend.engine.url.model.UrlFeatures;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@Order(1)
public class HttpsRule implements UrlSecurityRule {

    @Override
    public Optional<SecuritySignal> evaluate(UrlFeatures features) {
        if (features.isMalformed()) {
            return Optional.empty();
        }

        if (features.isHttp()) {
            return Optional.of(new SecuritySignal(
                    "INSECURE_TRANSPORT",
                    "TRANSPORT_SECURITY",
                    SignalSeverity.MEDIUM,
                    20,
                    "Connection uses unencrypted HTTP protocol (vulnerable to Man-in-the-Middle interception)"
            ));
        } else if (!features.isHttps() && !features.getScheme().isEmpty()) {
            return Optional.of(new SecuritySignal(
                    "NON_STANDARD_SCHEME",
                    "TRANSPORT_SECURITY",
                    SignalSeverity.HIGH,
                    35,
                    "URL uses an uncommon or risky protocol scheme: '" + features.getScheme() + "://'"
            ));
        }

        return Optional.empty();
    }
}
