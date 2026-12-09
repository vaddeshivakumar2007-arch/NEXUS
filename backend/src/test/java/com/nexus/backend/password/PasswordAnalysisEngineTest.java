package com.nexus.backend.password;

import com.nexus.backend.password.dto.PasswordAnalysisResponse;
import com.nexus.backend.password.engine.PasswordAnalysisEngine;
import com.nexus.backend.password.engine.PasswordFeatureExtractor;
import com.nexus.backend.password.model.PasswordCategory;
import com.nexus.backend.password.model.PasswordSeverity;
import com.nexus.backend.password.model.PasswordStrengthLevel;
import com.nexus.backend.password.model.UserSecurityContext;
import com.nexus.backend.password.rule.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PasswordAnalysisEngineTest {

    private PasswordAnalysisEngine passwordEngine;
    private UserSecurityContext defaultUserContext;

    @BeforeEach
    void setUp() {
        PasswordFeatureExtractor featureExtractor = new PasswordFeatureExtractor();
        List<PasswordSecurityRule> rules = List.of(
                new PasswordLengthRule(),
                new CharacterDiversityRule(),
                new RepetitionRule(),
                new SequentialPatternRule(),
                new CommonPatternRule(),
                new PredictableSubstitutionRule(),
                new PersonalInfoSimilarityRule()
        );

        passwordEngine = new PasswordAnalysisEngine(featureExtractor, rules);
        defaultUserContext = new UserSecurityContext("shiva", "shiva@example.com");
    }

    @Test
    @DisplayName("A. Very short password should yield VERY_WEAK score with critical length signal")
    void testVeryShortPassword() {
        PasswordAnalysisResponse response = passwordEngine.analyze("abc", defaultUserContext);

        assertTrue(response.getStrengthScore() < 30);
        assertEquals(PasswordStrengthLevel.VERY_WEAK.name(), response.getStrengthLevel());
        assertTrue(response.getSignals().stream().anyMatch(s -> s.getCategory() == PasswordCategory.LENGTH && s.getSeverity() == PasswordSeverity.CRITICAL));
        assertFalse(response.getRecommendations().isEmpty());
    }

    @Test
    @DisplayName("B. Long strong passphrase should yield VERY_STRONG score with high entropy")
    void testLongStrongPassphrase() {
        PasswordAnalysisResponse response = passwordEngine.analyze("Correct-Horse-Battery-Staple-2026!", defaultUserContext);

        assertTrue(response.getStrengthScore() >= 85);
        assertEquals(PasswordStrengthLevel.VERY_STRONG.name(), response.getStrengthLevel());
        assertTrue(response.getSignals().stream().anyMatch(s -> s.getCategory() == PasswordCategory.LENGTH && s.getSeverity() == PasswordSeverity.INFO));
    }

    @Test
    @DisplayName("C. Common dictionary password should trigger CRITICAL common pattern signal and cap score to VERY_WEAK")
    void testCommonPassword() {
        PasswordAnalysisResponse response = passwordEngine.analyze("password", defaultUserContext);

        assertTrue(response.getStrengthScore() <= 25);
        assertEquals(PasswordStrengthLevel.VERY_WEAK.name(), response.getStrengthLevel());
        assertTrue(response.getSignals().stream().anyMatch(s -> s.getCategory() == PasswordCategory.COMMON_PATTERN));
    }

    @Test
    @DisplayName("D. Numeric-only password should trigger character diversity warning")
    void testNumericOnlyPassword() {
        PasswordAnalysisResponse response = passwordEngine.analyze("9876543210", defaultUserContext);

        assertTrue(response.getStrengthScore() < 50);
        assertTrue(response.getSignals().stream().anyMatch(s -> s.getCategory() == PasswordCategory.CHARACTER_DIVERSITY));
        assertTrue(response.getSignals().stream().anyMatch(s -> s.getCategory() == PasswordCategory.SEQUENCE));
    }

    @Test
    @DisplayName("E. Lowercase-only password should trigger missing character classes signal")
    void testLowercaseOnlyPassword() {
        PasswordAnalysisResponse response = passwordEngine.analyze("cybersecuritydefense", defaultUserContext);

        assertTrue(response.getStrengthScore() < 60);
        assertTrue(response.getSignals().stream().anyMatch(s -> s.getCategory() == PasswordCategory.CHARACTER_DIVERSITY));
    }

    @Test
    @DisplayName("F. Password with excessive repeating characters should trigger repetition signal")
    void testRepeatedCharactersPassword() {
        PasswordAnalysisResponse response = passwordEngine.analyze("aaaa1111zzzz", defaultUserContext);

        assertTrue(response.getSignals().stream().anyMatch(s -> s.getCategory() == PasswordCategory.REPETITION));
    }

    @Test
    @DisplayName("G. Password with predictable keyboard sequence should trigger sequential pattern signal")
    void testSequentialPatternPassword() {
        PasswordAnalysisResponse response = passwordEngine.analyze("qwerty123456", defaultUserContext);

        assertTrue(response.getStrengthScore() <= 25);
        assertTrue(response.getSignals().stream().anyMatch(s -> s.getCategory() == PasswordCategory.SEQUENCE));
    }

    @Test
    @DisplayName("H. Password using predictable leetspeak substitutions should trigger predictability signal")
    void testPredictableSubstitutionPassword() {
        PasswordAnalysisResponse response = passwordEngine.analyze("P@ssw0rd1!", defaultUserContext);

        assertTrue(response.getStrengthScore() <= 35);
        assertTrue(response.getSignals().stream().anyMatch(s -> s.getCategory() == PasswordCategory.PREDICTABILITY));
    }

    @Test
    @DisplayName("I. Password containing the user's username should trigger personal information vulnerability")
    void testPasswordSimilarToUsername() {
        PasswordAnalysisResponse response = passwordEngine.analyze("shiva_nexus123!", defaultUserContext);

        assertTrue(response.getStrengthScore() <= 30);
        assertTrue(response.getSignals().stream().anyMatch(s -> s.getCategory() == PasswordCategory.PERSONAL_INFORMATION));
    }

    @Test
    @DisplayName("J. Password containing the user's email prefix should trigger personal information vulnerability")
    void testPasswordSimilarToEmail() {
        PasswordAnalysisResponse response = passwordEngine.analyze("MySecret_shiva_2026!", defaultUserContext);

        assertTrue(response.getStrengthScore() <= 30);
        assertTrue(response.getSignals().stream().anyMatch(s -> s.getCategory() == PasswordCategory.PERSONAL_INFORMATION));
    }

    @Test
    @DisplayName("K. Complex high-entropy mixed password should yield STRONG or VERY_STRONG rating")
    void testComplexMixedStrongPassword() {
        PasswordAnalysisResponse response = passwordEngine.analyze("Tr0ub4dor&3#SecureX9!", defaultUserContext);

        assertTrue(response.getStrengthScore() >= 80);
        assertTrue(response.getStrengthLevel().equals("STRONG") || response.getStrengthLevel().equals("VERY_STRONG"));
    }

    @Test
    @DisplayName("L. Response payload must strictly contain zero references to the original password")
    void testZeroPasswordExposureInResponse() {
        String testPassword = "SuperSecretPassword123!#";
        PasswordAnalysisResponse response = passwordEngine.analyze(testPassword, defaultUserContext);

        // Verify response fields do not contain the raw input password
        assertFalse(response.toString().contains(testPassword));
        for (var signal : response.getSignals()) {
            assertFalse(signal.getExplanation().contains(testPassword));
        }
        for (String rec : response.getRecommendations()) {
            assertFalse(rec.contains(testPassword));
        }
    }
}
