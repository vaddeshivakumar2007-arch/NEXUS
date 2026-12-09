package com.nexus.backend.password;

import com.nexus.backend.entity.User;
import com.nexus.backend.exception.BadRequestException;
import com.nexus.backend.password.dto.PasswordAnalysisResponse;
import com.nexus.backend.password.engine.PasswordAnalysisEngine;
import com.nexus.backend.password.engine.PasswordFeatureExtractor;
import com.nexus.backend.password.rule.*;
import com.nexus.backend.password.service.PasswordAnalyzerService;
import com.nexus.backend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class PasswordAnalyzerServiceTest {

    private PasswordAnalyzerService analyzerService;
    private UserRepository mockUserRepository;

    @BeforeEach
    void setUp() {
        mockUserRepository = Mockito.mock(UserRepository.class);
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

        PasswordAnalysisEngine engine = new PasswordAnalysisEngine(featureExtractor, rules);
        analyzerService = new PasswordAnalyzerService(engine, mockUserRepository);
    }

    @Test
    @DisplayName("Service should reject null or blank password with BadRequestException")
    void testBlankPasswordThrowsBadRequest() {
        assertThrows(BadRequestException.class, () -> analyzerService.analyzePassword("", "test@example.com"));
        assertThrows(BadRequestException.class, () -> analyzerService.analyzePassword("   ", "test@example.com"));
        assertThrows(BadRequestException.class, () -> analyzerService.analyzePassword(null, "test@example.com"));
    }

    @Test
    @DisplayName("Service should reject password exceeding 256 characters with BadRequestException")
    void testOversizedPasswordThrowsBadRequest() {
        String oversized = "a".repeat(257);
        assertThrows(BadRequestException.class, () -> analyzerService.analyzePassword(oversized, "test@example.com"));
    }

    @Test
    @DisplayName("Service correctly resolves user metadata from UserRepository to flag personal info reuse")
    void testPersonalInformationLookup() {
        User user = new User("nexus_defender", "defender@nexus.com", "hashed_pwd", "ROLE_USER");
        when(mockUserRepository.findByEmail("defender@nexus.com")).thenReturn(Optional.of(user));

        PasswordAnalysisResponse response = analyzerService.analyzePassword("nexus_defender_2026!", "defender@nexus.com");

        assertTrue(response.getStrengthScore() <= 30);
        assertTrue(response.getSignals().stream().anyMatch(s -> s.getExplanation().contains("nexus_defender")));
    }
}
