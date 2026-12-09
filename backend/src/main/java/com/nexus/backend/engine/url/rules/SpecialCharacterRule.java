package com.nexus.backend.engine.url.rules;

import com.nexus.backend.engine.url.model.SecuritySignal;
import com.nexus.backend.engine.url.model.SignalSeverity;
import com.nexus.backend.engine.url.model.UrlFeatures;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@Order(6)
public class SpecialCharacterRule implements UrlSecurityRule {

    @Override
    public Optional<SecuritySignal> evaluate(UrlFeatures features) {
        if (features.isHasAtSymbol()) {
            return Optional.of(new SecuritySignal(
                    "AT_SYMBOL_EVASION",
                    "EVASION_TECHNIQUES",
                    SignalSeverity.HIGH,
                    30,
                    "URL contains '@' character (HTTP Basic Auth confusion trick used to mislead users regarding the true destination host)"
            ));
        }
        return Optional.empty();
    }
}
