package com.nexus.backend.service;

import com.nexus.backend.dto.UrlAnalysisResponse;
import com.nexus.backend.entity.UrlAnalysis;
import com.nexus.backend.entity.User;
import com.nexus.backend.exception.ResourceNotFoundException;
import com.nexus.backend.phishing.dto.PhishingHistoryResponse;
import com.nexus.backend.phishing.entity.PhishingAnalysis;
import com.nexus.backend.phishing.repository.PhishingAnalysisRepository;
import com.nexus.backend.phishing.service.PhishingAnalyzerService;
import com.nexus.backend.qr.dto.QrHistoryResponse;
import com.nexus.backend.qr.entity.QrAnalysis;
import com.nexus.backend.qr.repository.QrAnalysisRepository;
import com.nexus.backend.qr.service.QrSecurityService;
import com.nexus.backend.repository.UrlAnalysisRepository;
import com.nexus.backend.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TenantOwnershipTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UrlAnalysisRepository urlAnalysisRepository;

    @Mock
    private PhishingAnalysisRepository phishingAnalysisRepository;

    @Mock
    private QrAnalysisRepository qrAnalysisRepository;

    @Test
    @DisplayName("1. URL History IDOR Defense: User A cannot retrieve User B's record by ID")
    void testUrlHistoryIdorDefense() {
        User userA = new User();
        userA.setId(1L);
        userA.setEmail("userA@nexus.io");

        when(userRepository.findByEmail("userA@nexus.io")).thenReturn(Optional.of(userA));
        // Repository returns empty because record 99 belongs to User B
        when(urlAnalysisRepository.findByIdAndUser(99L, userA)).thenReturn(Optional.empty());

        UrlAnalysisService service = new UrlAnalysisService(urlAnalysisRepository, userRepository, null);

        assertThrows(ResourceNotFoundException.class, () -> service.getAnalysisById(99L, "userA@nexus.io"));
    }

    @Test
    @DisplayName("2. Phishing History IDOR Defense: User A cannot retrieve User B's record by ID")
    void testPhishingHistoryIdorDefense() {
        User userA = new User();
        userA.setId(1L);
        userA.setEmail("userA@nexus.io");

        when(userRepository.findByEmail("userA@nexus.io")).thenReturn(Optional.of(userA));
        when(phishingAnalysisRepository.findByIdAndUser(88L, userA)).thenReturn(Optional.empty());

        PhishingAnalyzerService service = new PhishingAnalyzerService(null, phishingAnalysisRepository, userRepository);

        assertThrows(ResourceNotFoundException.class, () -> service.getAnalysisById(88L, "userA@nexus.io"));
    }

    @Test
    @DisplayName("3. QR History IDOR Defense: User A cannot retrieve User B's record by ID")
    void testQrHistoryIdorDefense() {
        User userA = new User();
        userA.setId(1L);
        userA.setEmail("userA@nexus.io");

        when(userRepository.findByEmail("userA@nexus.io")).thenReturn(Optional.of(userA));
        when(qrAnalysisRepository.findByIdAndUser(77L, userA)).thenReturn(Optional.empty());

        QrSecurityService service = new QrSecurityService(null, null, qrAnalysisRepository, userRepository);

        assertThrows(ResourceNotFoundException.class, () -> service.getAnalysisById(77L, "userA@nexus.io"));
    }
}
