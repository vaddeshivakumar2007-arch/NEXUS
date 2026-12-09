package com.nexus.backend.engine.url.rules;

import com.nexus.backend.engine.url.model.SecuritySignal;
import com.nexus.backend.engine.url.model.UrlFeatures;

import java.util.Optional;

public interface UrlSecurityRule {

    /**
     * Evaluates a security heuristic against the extracted URL features.
     * Returns an Optional containing the structured SecuritySignal if a risk is detected,
     * or Optional.empty() if the rule passes cleanly.
     */
    Optional<SecuritySignal> evaluate(UrlFeatures features);
}
