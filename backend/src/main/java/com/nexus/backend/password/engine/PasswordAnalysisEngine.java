package com.nexus.backend.password.engine;

import com.nexus.backend.password.dto.PasswordAnalysisResponse;
import com.nexus.backend.password.dto.PasswordSignalResponse;
import com.nexus.backend.password.model.*;
import com.nexus.backend.password.rule.PasswordSecurityRule;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Core analysis engine that evaluates passwords across all modular security rules,
 * computes deterministic strength scores (0-100), and generates explainable security guidance.
 */
@Component
public class PasswordAnalysisEngine {

    private final PasswordFeatureExtractor featureExtractor;
    private final List<PasswordSecurityRule> rules;

    public PasswordAnalysisEngine(PasswordFeatureExtractor featureExtractor, List<PasswordSecurityRule> rules) {
        this.featureExtractor = featureExtractor;
        this.rules = rules;
    }

    /**
     * Executes deterministic, explainable security evaluation of a password.
     */
    public PasswordAnalysisResponse analyze(String password, UserSecurityContext userContext) {
        if (password == null || password.isBlank()) {
            return new PasswordAnalysisResponse(
                    0,
                    PasswordStrengthLevel.VERY_WEAK.name(),
                    List.of(new PasswordSignalResponse(
                            PasswordCategory.LENGTH,
                            PasswordSeverity.CRITICAL,
                            0,
                            "Password cannot be empty or blank."
                    )),
                    List.of("Provide a valid password of at least 12-16 characters.")
            );
        }

        // 1. Extract structural and behavioral features
        PasswordFeatures features = featureExtractor.extractFeatures(password, userContext);

        // 2. Calculate baseline score from length and diversity
        int score = calculateBaselineScore(features);

        // 3. Evaluate all modular security rules
        List<PasswordSignal> collectedSignals = new ArrayList<>();
        for (PasswordSecurityRule rule : rules) {
            List<PasswordSignal> ruleSignals = rule.evaluate(password, features, userContext);
            if (ruleSignals != null && !ruleSignals.isEmpty()) {
                collectedSignals.addAll(ruleSignals);
                for (PasswordSignal sig : ruleSignals) {
                    score += sig.getScoreImpact();
                }
            }
        }

        // 4. Apply hard security caps for critical vulnerabilities
        if (!features.getMatchedCommonPatterns().isEmpty()) {
            score = Math.min(score, 25); // Common dictionary passwords must be VERY_WEAK
        }
        if (!features.getPersonalInfoMatches().isEmpty()) {
            score = Math.min(score, 29); // Direct personal info reuse must be VERY_WEAK
        }
        if (features.getLength() < 8) {
            score = Math.min(score, 45); // Sub-8 character passwords can never exceed WEAK
        }
        if (features.getDistinctCharacterTypesCount() <= 1) {
            score = Math.min(score, 40); // Single character class passwords can never exceed WEAK
        }

        // 5. Clamp final score between 0 and 100
        score = Math.max(0, Math.min(100, score));

        // 6. Map score to standard strength tier
        PasswordStrengthLevel strengthLevel = PasswordStrengthLevel.fromScore(score);

        // 7. Generate actionable, tailored recommendations
        List<String> recommendations = generateRecommendations(features, collectedSignals);

        // 8. Transform internal signals to DTOs
        List<PasswordSignalResponse> signalResponses = collectedSignals.stream()
                .map(s -> new PasswordSignalResponse(s.getCategory(), s.getSeverity(), s.getScoreImpact(), s.getExplanation()))
                .toList();

        return new PasswordAnalysisResponse(
                score,
                strengthLevel.name(),
                signalResponses,
                recommendations
        );
    }

    private int calculateBaselineScore(PasswordFeatures features) {
        int base = 0;
        int length = features.getLength();

        // Length contribution (0 to 35)
        if (length < 6) {
            base += 0;
        } else if (length < 8) {
            base += 5;
        } else if (length < 10) {
            base += 15;
        } else if (length < 12) {
            base += 22;
        } else if (length < 16) {
            base += 28;
        } else if (length < 20) {
            base += 32;
        } else {
            base += 35;
        }

        // Character diversity contribution (0 to 35)
        int typeCount = features.getDistinctCharacterTypesCount();
        if (typeCount == 1) {
            base += 5;
        } else if (typeCount == 2) {
            base += 15;
        } else if (typeCount == 3) {
            base += 25;
        } else if (typeCount == 4) {
            base += 35;
        }

        // Entropy and variety bonuses (0 to 30)
        double uniqueRatio = (double) features.getUniqueCharCount() / (double) Math.max(1, length);
        if (features.getUniqueCharCount() >= 8 && uniqueRatio >= 0.70) {
            base += 10;
        }
        if (length >= 12 && typeCount == 4) {
            base += 10;
        }
        if (length >= 16) {
            base += 10;
        }

        return base;
    }

    private List<String> generateRecommendations(PasswordFeatures features, List<PasswordSignal> signals) {
        Set<String> recommendations = new LinkedHashSet<>();

        if (features.getLength() < 12) {
            recommendations.add("Increase password length to at least 12–16 characters, or use a memorable multi-word passphrase.");
        }

        if (features.getDistinctCharacterTypesCount() < 3) {
            recommendations.add("Combine uppercase letters (A-Z), lowercase letters (a-z), numbers (0-9), and special symbols (!@#$).");
        }

        if (!features.getRepeatedSequences().isEmpty() || features.getUniqueCharCount() <= 3) {
            recommendations.add("Avoid repeating identical characters consecutively (e.g., 'aaaa' or '1111').");
        }

        if (!features.getSequentialPatterns().isEmpty()) {
            recommendations.add("Avoid alphabetical, numerical, or keyboard sequences (e.g., '123456', 'abcdef', 'qwerty').");
        }

        if (!features.getMatchedCommonPatterns().isEmpty()) {
            recommendations.add("Avoid common words, default credentials, and dictionary terms found in breach databases.");
        }

        if (!features.getDetectedSubstitutions().isEmpty()) {
            recommendations.add("Avoid predictable character substitutions (e.g., 'p@ssw0rd'), as modern cracking algorithms test these immediately.");
        }

        if (!features.getPersonalInfoMatches().isEmpty()) {
            recommendations.add("Never include your username, email address, name, or personal details in your password.");
        }

        // Universal good cybersecurity hygiene recommendation
        recommendations.add("Use a dedicated password manager to generate and store cryptographically secure, unique passwords for every service.");

        return new ArrayList<>(recommendations);
    }
}
