package com.nexus.backend.dashboard;

import com.nexus.backend.dashboard.dto.DashboardResponse;
import com.nexus.backend.dashboard.dto.RecentActivityDto;
import com.nexus.backend.dashboard.service.DashboardService;
import com.nexus.backend.entity.UrlAnalysis;
import com.nexus.backend.entity.User;
import com.nexus.backend.exception.UnauthorizedException;
import com.nexus.backend.phishing.entity.PhishingAnalysis;
import com.nexus.backend.phishing.repository.PhishingAnalysisRepository;
import com.nexus.backend.qr.entity.QrAnalysis;
import com.nexus.backend.qr.repository.QrAnalysisRepository;
import com.nexus.backend.repository.UrlAnalysisRepository;
import com.nexus.backend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class DashboardServiceTest {

    private DashboardService dashboardService;
    private UserRepository mockUserRepository;
    private UrlAnalysisRepository mockUrlRepository;
    private PhishingAnalysisRepository mockPhishingRepository;
    private QrAnalysisRepository mockQrRepository;

    private User userA;
    private User userB;

    @BeforeEach
    void setUp() {
        mockUserRepository = Mockito.mock(UserRepository.class);
        mockUrlRepository = Mockito.mock(UrlAnalysisRepository.class);
        mockPhishingRepository = Mockito.mock(PhishingAnalysisRepository.class);
        mockQrRepository = Mockito.mock(QrAnalysisRepository.class);

        dashboardService = new DashboardService(
                mockUserRepository,
                mockUrlRepository,
                mockPhishingRepository,
                mockQrRepository
        );

        userA = new User("shiva", "shiva@nexus.com", "hashA", "ROLE_USER");
        userA.setId(1L);

        userB = new User("alice", "alice@nexus.com", "hashB", "ROLE_USER");
        userB.setId(2L);

        when(mockUserRepository.findByEmail("shiva@nexus.com")).thenReturn(Optional.of(userA));
        when(mockUserRepository.findByEmail("alice@nexus.com")).thenReturn(Optional.of(userB));
        when(mockUserRepository.findByEmail("unknown@nexus.com")).thenReturn(Optional.empty());
    }

    @Test
    @DisplayName("1. Unauthenticated or missing user throws UnauthorizedException")
    void testMissingUserThrowsUnauthorized() {
        assertThrows(UnauthorizedException.class, () -> dashboardService.getDashboardData("unknown@nexus.com"));
    }

    @Test
    @DisplayName("2. New user with zero activity receives clean zero metrics (no nulls)")
    void testNewUserZeroMetrics() {
        when(mockUrlRepository.countByUser(userA)).thenReturn(0L);
        when(mockPhishingRepository.countByUser(userA)).thenReturn(0L);
        when(mockQrRepository.countByUser(userA)).thenReturn(0L);

        DashboardResponse response = dashboardService.getDashboardData("shiva@nexus.com");

        assertNotNull(response);
        assertEquals("shiva", response.getUser().getUsername());
        assertEquals(0, response.getSummary().getTotalScans());
        assertEquals(0, response.getSummary().getLowRiskScans());
        assertEquals(0, response.getSummary().getHighRiskScans());
        assertEquals(0, response.getSummary().getCriticalScans());

        assertEquals(0, response.getUrl().getTotal());
        assertEquals(0, response.getPhishing().getTotal());
        assertEquals(0, response.getQr().getTotal());
        assertTrue(response.getRecentActivities().isEmpty());
    }

    @Test
    @DisplayName("3. User A dashboard returns accurate aggregated metrics and module breakdowns")
    void testUserAStatisticsAggregation() {
        // Mock URL counts for User A
        when(mockUrlRepository.countByUser(userA)).thenReturn(10L);
        when(mockUrlRepository.countByUserAndRiskLevel(userA, "LOW")).thenReturn(4L);
        when(mockUrlRepository.countByUserAndRiskLevel(userA, "MEDIUM")).thenReturn(3L);
        when(mockUrlRepository.countByUserAndRiskLevel(userA, "HIGH")).thenReturn(2L);
        when(mockUrlRepository.countByUserAndRiskLevel(userA, "CRITICAL")).thenReturn(1L);

        // Mock Phishing counts for User A
        when(mockPhishingRepository.countByUser(userA)).thenReturn(8L);
        when(mockPhishingRepository.countByUserAndRiskLevel(userA, "LOW")).thenReturn(2L);
        when(mockPhishingRepository.countByUserAndRiskLevel(userA, "MEDIUM")).thenReturn(2L);
        when(mockPhishingRepository.countByUserAndRiskLevel(userA, "HIGH")).thenReturn(3L);
        when(mockPhishingRepository.countByUserAndRiskLevel(userA, "CRITICAL")).thenReturn(1L);

        // Mock QR counts for User A
        when(mockQrRepository.countByUser(userA)).thenReturn(7L);
        when(mockQrRepository.countByUserAndRiskLevel(userA, "LOW")).thenReturn(3L);
        when(mockQrRepository.countByUserAndRiskLevel(userA, "MEDIUM")).thenReturn(2L);
        when(mockQrRepository.countByUserAndRiskLevel(userA, "HIGH")).thenReturn(1L);
        when(mockQrRepository.countByUserAndRiskLevel(userA, "CRITICAL")).thenReturn(1L);

        DashboardResponse response = dashboardService.getDashboardData("shiva@nexus.com");

        // Summary verification
        assertEquals(25L, response.getSummary().getTotalScans());
        assertEquals(9L, response.getSummary().getLowRiskScans());
        assertEquals(7L, response.getSummary().getMediumRiskScans());
        assertEquals(6L, response.getSummary().getHighRiskScans());
        assertEquals(3L, response.getSummary().getCriticalScans());

        // URL breakdown verification
        assertEquals(10L, response.getUrl().getTotal());
        assertEquals(4L, response.getUrl().getLow());
        assertEquals(2L, response.getUrl().getHigh());
        assertEquals(1L, response.getUrl().getCritical());

        // Phishing breakdown verification
        assertEquals(8L, response.getPhishing().getTotal());
        assertEquals(3L, response.getPhishing().getHigh());
        assertEquals(1L, response.getPhishing().getCritical());

        // QR breakdown verification
        assertEquals(7L, response.getQr().getTotal());
        assertEquals(1L, response.getQr().getHigh());
        assertEquals(1L, response.getQr().getCritical());
    }

    @Test
    @DisplayName("4. Tenant Isolation: User B receives strictly User B metrics, not User A metrics")
    void testTenantIsolationMetrics() {
        when(mockUrlRepository.countByUser(userB)).thenReturn(2L);
        when(mockUrlRepository.countByUserAndRiskLevel(userB, "LOW")).thenReturn(2L);

        DashboardResponse responseB = dashboardService.getDashboardData("alice@nexus.com");

        assertEquals("alice", responseB.getUser().getUsername());
        assertEquals(2L, responseB.getSummary().getTotalScans());
        assertEquals(2L, responseB.getUrl().getTotal());
        assertEquals(0L, responseB.getPhishing().getTotal());
    }

    @Test
    @DisplayName("5. Recent activities are merged across modules and sorted strictly newest first")
    void testRecentActivitiesMergedAndSorted() {
        Instant now = Instant.now();
        Instant fiveMinAgo = now.minusSeconds(300);
        Instant tenMinAgo = now.minusSeconds(600);

        UrlAnalysis urlScan = new UrlAnalysis("https://example.com", 10, "LOW", List.of(), "Safe", userA);
        urlScan.setId(101L);
        urlScan.setAnalyzedAt(fiveMinAgo);

        PhishingAnalysis phishScan = new PhishingAnalysis(userA, 85, "CRITICAL", List.of(), "Block sender");
        phishScan.setId(202L);
        phishScan.setAnalyzedAt(now);

        QrAnalysis qrScan = new QrAnalysis(userA, 25, "LOW", "WIFI", List.of(), "Caution");
        qrScan.setId(303L);
        qrScan.setAnalyzedAt(tenMinAgo);

        when(mockUrlRepository.findTop5ByUserOrderByAnalyzedAtDesc(userA)).thenReturn(List.of(urlScan));
        when(mockPhishingRepository.findTop5ByUserOrderByAnalyzedAtDesc(userA)).thenReturn(List.of(phishScan));
        when(mockQrRepository.findTop5ByUserOrderByAnalyzedAtDesc(userA)).thenReturn(List.of(qrScan));

        DashboardResponse response = dashboardService.getDashboardData("shiva@nexus.com");

        List<RecentActivityDto> activities = response.getRecentActivities();
        assertEquals(3, activities.size());

        // 1st item must be newest (Phishing, now)
        assertEquals("PHISHING", activities.get(0).getType());
        assertEquals(202L, activities.get(0).getId());
        assertEquals(85, activities.get(0).getRiskScore());

        // 2nd item must be 5 minutes ago (URL)
        assertEquals("URL", activities.get(1).getType());
        assertEquals(101L, activities.get(1).getId());

        // 3rd item must be 10 minutes ago (QR)
        assertEquals("QR", activities.get(2).getType());
        assertEquals(303L, activities.get(2).getId());
    }

    @Test
    @DisplayName("6. Recent activities do not expose sensitive raw inputs or binary data")
    void testPrivacyInRecentActivities() {
        PhishingAnalysis phishScan = new PhishingAnalysis(userA, 90, "CRITICAL", List.of("Urgent"), "Scam");
        phishScan.setId(1L);
        phishScan.setAnalyzedAt(Instant.now());

        QrAnalysis qrScan = new QrAnalysis(userA, 60, "HIGH", "URL", List.of("HTTP link"), "Unsafe");
        qrScan.setId(2L);
        qrScan.setAnalyzedAt(Instant.now());

        when(mockPhishingRepository.findTop5ByUserOrderByAnalyzedAtDesc(userA)).thenReturn(List.of(phishScan));
        when(mockQrRepository.findTop5ByUserOrderByAnalyzedAtDesc(userA)).thenReturn(List.of(qrScan));

        DashboardResponse response = dashboardService.getDashboardData("shiva@nexus.com");

        for (RecentActivityDto act : response.getRecentActivities()) {
            assertNotNull(act.getSummary());
            assertFalse(act.getSummary().contains("password"));
            assertFalse(act.getSummary().contains("OTP"));
        }
    }
}
