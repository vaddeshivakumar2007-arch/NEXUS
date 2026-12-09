package com.nexus.backend.phishing.rule;

import com.nexus.backend.phishing.model.MessageFeatures;
import com.nexus.backend.phishing.model.PhishingSignal;

import java.util.Optional;

public interface PhishingRule {

    /**
     * Evaluates a specific social engineering/phishing heuristic against message features.
     * Returns an Optional containing PhishingSignal if the pattern is present.
     */
    Optional<PhishingSignal> evaluate(MessageFeatures features);
}
