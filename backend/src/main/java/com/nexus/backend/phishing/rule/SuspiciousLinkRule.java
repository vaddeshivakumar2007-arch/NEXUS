package com.nexus.backend.phishing.rule;

import com.nexus.backend.dto.UrlAnalysisResponse;
import com.nexus.backend.engine.url.UrlRiskEngine;
import com.nexus.backend.engine.url.model.SignalSeverity;
import com.nexus.backend.phishing.model.MessageFeatures;
import com.nexus.backend.phishing.model.PhishingSignal;
import com.nexus.backend.phishing.model.SignalCategory;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@Order(6)
public class SuspiciousLinkRule implements PhishingRule {

    private final UrlRiskEngine urlRiskEngine;

    public SuspiciousLinkRule(@Lazy UrlRiskEngine urlRiskEngine) {
        this.urlRiskEngine = urlRiskEngine;
    }

    @Override
    public Optional<PhishingSignal> evaluate(MessageFeatures features) {
        List<String> urls = features.getExtractedUrls();
        if (urls == null || urls.isEmpty()) {
            return Optional.empty();
        }

        int score = 10;
        SignalSeverity severity = SignalSeverity.LOW;
        StringBuilder explanation = new StringBuilder("Message contains " + urls.size() + " embedded URL(s).");

        // Inspect extracted links through the local UrlRiskEngine
        for (String url : urls) {
            try {
                UrlAnalysisResponse urlResult = urlRiskEngine.analyze(url);
                if (urlResult.getRiskScore() >= 50) {
                    score += 20;
                    severity = SignalSeverity.HIGH;
                    explanation.append(" Link '").append(url).append("' evaluated as high-risk (URL Score: ")
                            .append(urlResult.getRiskScore()).append(").");
                }
            } catch (Exception ignored) {
                // Fail safely
            }
        }

        return Optional.of(new PhishingSignal(
                "EMBEDDED_SUSPICIOUS_LINK",
                SignalCategory.SUSPICIOUS_LINK,
                severity,
                Math.min(30, score),
                explanation.toString()
        ));
    }
}
