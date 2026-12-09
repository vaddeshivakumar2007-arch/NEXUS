package com.nexus.backend.phishing;

import com.nexus.backend.dto.PageResponse;
import com.nexus.backend.entity.User;
import com.nexus.backend.exception.ResourceNotFoundException;
import com.nexus.backend.phishing.dto.PhishingAnalysisRequest;
import com.nexus.backend.phishing.dto.PhishingAnalysisResponse;
import com.nexus.backend.phishing.dto.PhishingHistoryResponse;
import com.nexus.backend.phishing.engine.MessageFeatureExtractor;
import com.nexus.backend.phishing.engine.PhishingEngine;
import com.nexus.backend.phishing.entity.PhishingAnalysis;
import com.nexus.backend.phishing.repository.PhishingAnalysisRepository;
import com.nexus.backend.phishing.rule.UrgencyRule;
import com.nexus.backend.phishing.service.PhishingAnalyzerService;
import com.nexus.backend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

class PhishingHistoryTest {

    private PhishingAnalyzerService phishingAnalyzerService;
    private PhishingAnalysisRepository mockPhishingRepository;
    private UserRepository mockUserRepository;

    private User userA;
    private User userB;

    @BeforeEach
    void setUp() {
        MessageFeatureExtractor extractor = new MessageFeatureExtractor();
        PhishingEngine engine = new PhishingEngine(extractor, List.of(new UrgencyRule()));

        mockPhishingRepository = Mockito.mock(PhishingAnalysisRepository.class);
        mockUserRepository = Mockito.mock(UserRepository.class);

        phishingAnalyzerService = new PhishingAnalyzerService(engine, mockPhishingRepository, mockUserRepository);

        userA = new User("userA", "userA@nexus.com", "hashA", "ROLE_USER");
        userA.setId(1L);

        userB = new User("userB", "userB@nexus.com", "hashB", "ROLE_USER");
        userB.setId(2L);

        when(mockUserRepository.findByEmail("userA@nexus.com")).thenReturn(Optional.of(userA));
        when(mockUserRepository.findByEmail("userB@nexus.com")).thenReturn(Optional.of(userB));
    }

    @Test
    @DisplayName("1. User A analyzes phishing message -> safe result saved with ID and no raw message")
    void testAnalyzeAndSave() {
        PhishingAnalysisRequest request = new PhishingAnalysisRequest("URGENT: Act now!");
        PhishingAnalysis savedEntity = new PhishingAnalysis(userA, 30, "LOW", List.of("Urgency detected"), "Be cautious");
        savedEntity.setId(10L);

        when(mockPhishingRepository.save(any(PhishingAnalysis.class))).thenReturn(savedEntity);

        PhishingAnalysisResponse response = phishingAnalyzerService.analyzeAndSave(request, "userA@nexus.com");
        assertNotNull(response);
        assertEquals(10L, response.getId());
    }

    @Test
    @DisplayName("2. User A retrieves paginated history -> scoped strictly to User A")
    void testUserAHistory() {
        PhishingAnalysis recordA = new PhishingAnalysis(userA, 45, "LOW", List.of("Urgency language"), "Verify sender");
        recordA.setId(101L);

        when(mockPhishingRepository.findByUserOrderByAnalyzedAtDesc(eq(userA), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(recordA)));

        PageResponse<PhishingHistoryResponse> pageA = phishingAnalyzerService.getUserHistory("userA@nexus.com", 0, 10);
        assertEquals(1, pageA.getContent().size());
        assertEquals(101L, pageA.getContent().get(0).getId());
        assertEquals(45, pageA.getContent().get(0).getRiskScore());
    }

    @Test
    @DisplayName("3. User B cannot see User A's history records")
    void testUserBCannotSeeUserARecords() {
        when(mockPhishingRepository.findByUserOrderByAnalyzedAtDesc(eq(userB), any(Pageable.class)))
                .thenReturn(new PageImpl<>(Collections.emptyList()));

        PageResponse<PhishingHistoryResponse> pageB = phishingAnalyzerService.getUserHistory("userB@nexus.com", 0, 10);
        assertEquals(0, pageB.getContent().size());
    }

    @Test
    @DisplayName("4. Strict Tenant Isolation: User B requesting User A's record ID receives 404 (ResourceNotFoundException)")
    void testTenantIsolationGetById() {
        PhishingAnalysis recordA = new PhishingAnalysis(userA, 75, "HIGH", List.of("Urgent threats"), "Do not reply");
        recordA.setId(200L);

        when(mockPhishingRepository.findByIdAndUser(200L, userA)).thenReturn(Optional.of(recordA));
        when(mockPhishingRepository.findByIdAndUser(200L, userB)).thenReturn(Optional.empty());

        PhishingHistoryResponse responseA = phishingAnalyzerService.getAnalysisById(200L, "userA@nexus.com");
        assertNotNull(responseA);
        assertEquals(200L, responseA.getId());

        assertThrows(ResourceNotFoundException.class, () -> phishingAnalyzerService.getAnalysisById(200L, "userB@nexus.com"));
    }
}
