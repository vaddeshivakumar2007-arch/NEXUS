package com.nexus.backend.engine.url.rules;

import com.nexus.backend.engine.url.model.SecuritySignal;
import com.nexus.backend.engine.url.model.SignalSeverity;
import com.nexus.backend.engine.url.model.UrlFeatures;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@Order(9)
public class EncodedCharacterRule implements UrlSecurityRule {

    @Override
    public Optional<SecuritySignal> evaluate(UrlFeatures features) {
        String raw = features.getRawUrl() != null ? features.getRawUrl().toLowerCase() : "";
        if (raw.contains("%20") || raw.contains("%2e") || raw.contains("%2f") || raw.contains("%00") || raw.contains("%3c") || raw.contains("%3e")) {
            return Optional.of(new SecuritySignal(
                    "OBFUSCATED_PERCENT_ENCODING",
                    "EVASION_TECHNIQUES",
                    SignalSeverity.LOW,
                    10,
                    "Obfuscated percent-encoded characters detected in URL path/parameters"
            ));
        }
        return Optional.empty();
    }
}
