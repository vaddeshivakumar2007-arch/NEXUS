package com.nexus.backend.engine.url.rules;

import com.nexus.backend.engine.url.model.SecuritySignal;
import com.nexus.backend.engine.url.model.SignalSeverity;
import com.nexus.backend.engine.url.model.UrlFeatures;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@Order(3)
public class LongUrlRule implements UrlSecurityRule {

    @Override
    public Optional<SecuritySignal> evaluate(UrlFeatures features) {
        if (features.getUrlLength() > 200) {
            return Optional.of(new SecuritySignal(
                    "EXCESSIVE_URL_LENGTH",
                    "URL_STRUCTURE",
                    SignalSeverity.MEDIUM,
                    20,
                    "URL length is excessively long (" + features.getUrlLength() + " chars), frequently used to hide actual domain in address bars"
            ));
        } else if (features.getUrlLength() > 100) {
            return Optional.of(new SecuritySignal(
                    "LONG_URL_LENGTH",
                    "URL_STRUCTURE",
                    SignalSeverity.LOW,
                    10,
                    "URL length is unusually long (" + features.getUrlLength() + " chars)"
            ));
        }
        return Optional.empty();
    }
}
