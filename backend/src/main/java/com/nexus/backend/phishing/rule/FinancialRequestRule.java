package com.nexus.backend.phishing.rule;

import com.nexus.backend.engine.url.model.SignalSeverity;
import com.nexus.backend.phishing.model.MessageFeatures;
import com.nexus.backend.phishing.model.PhishingSignal;
import com.nexus.backend.phishing.model.SignalCategory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@Order(4)
public class FinancialRequestRule implements PhishingRule {

    @Override
    public Optional<PhishingSignal> evaluate(MessageFeatures features) {
        if (!features.getFinancialKeywords().isEmpty()) {
            int score = Math.min(25, features.getFinancialKeywords().size() * 10);
            return Optional.of(new PhishingSignal(
                    "FINANCIAL_TRANSACTION_REQUEST",
                    SignalCategory.FINANCIAL,
                    SignalSeverity.HIGH,
                    score,
                    "Message references financial transactions, payment issues, or banking cards (" + String.join(", ", features.getFinancialKeywords()) + ")"
            ));
        }
        return Optional.empty();
    }
}
