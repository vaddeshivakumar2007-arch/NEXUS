package com.nexus.backend.phishing.rule;

import com.nexus.backend.engine.url.model.SignalSeverity;
import com.nexus.backend.phishing.model.MessageFeatures;
import com.nexus.backend.phishing.model.PhishingSignal;
import com.nexus.backend.phishing.model.SignalCategory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@Order(5)
public class RewardRule implements PhishingRule {

    @Override
    public Optional<PhishingSignal> evaluate(MessageFeatures features) {
        if (!features.getRewardKeywords().isEmpty()) {
            int score = Math.min(20, features.getRewardKeywords().size() * 10);
            return Optional.of(new PhishingSignal(
                    "UNSOLICITED_REWARD_LOTTERY",
                    SignalCategory.REWARD,
                    SignalSeverity.MEDIUM,
                    score,
                    "Message entices recipient with unexpected rewards, prizes, or lotteries (" + String.join(", ", features.getRewardKeywords()) + ")"
            ));
        }
        return Optional.empty();
    }
}
