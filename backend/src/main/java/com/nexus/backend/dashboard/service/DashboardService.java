package com.nexus.backend.dashboard.service;

import com.nexus.backend.dashboard.dto.*;
import com.nexus.backend.entity.UrlAnalysis;
import com.nexus.backend.entity.User;
import com.nexus.backend.exception.UnauthorizedException;
import com.nexus.backend.phishing.entity.PhishingAnalysis;
import com.nexus.backend.phishing.repository.PhishingAnalysisRepository;
import com.nexus.backend.qr.entity.QrAnalysis;
import com.nexus.backend.qr.repository.QrAnalysisRepository;
import com.nexus.backend.repository.UrlAnalysisRepository;
import com.nexus.backend.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Service aggregating security telemetry, risk metrics, and unified recent activity
 * for the authenticated user's dashboard.
 */
@Service
public class DashboardService {

    private final UserRepository userRepository;
    private final UrlAnalysisRepository urlAnalysisRepository;
    private final PhishingAnalysisRepository phishingAnalysisRepository;
    private final QrAnalysisRepository qrAnalysisRepository;

    public DashboardService(
            UserRepository userRepository,
            UrlAnalysisRepository urlAnalysisRepository,
            PhishingAnalysisRepository phishingAnalysisRepository,
            QrAnalysisRepository qrAnalysisRepository) {
        this.userRepository = userRepository;
        this.urlAnalysisRepository = urlAnalysisRepository;
        this.phishingAnalysisRepository = phishingAnalysisRepository;
        this.qrAnalysisRepository = qrAnalysisRepository;
    }

    /**
     * Computes the complete security dashboard profile strictly for the authenticated principal.
     */
    public DashboardResponse getDashboardData(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UnauthorizedException("Authenticated user profile not found."));

        // 1. User Profile Information
        UserSummaryDto userSummary = new UserSummaryDto(user.getUsername(), user.getEmail(), user.getRole());

        // 2. URL Module Metrics (Indexed DB-level counts)
        long urlTotal = urlAnalysisRepository.countByUser(user);
        long urlLow = urlAnalysisRepository.countByUserAndRiskLevel(user, "LOW");
        long urlMed = urlAnalysisRepository.countByUserAndRiskLevel(user, "MEDIUM");
        long urlHigh = urlAnalysisRepository.countByUserAndRiskLevel(user, "HIGH");
        long urlCrit = urlAnalysisRepository.countByUserAndRiskLevel(user, "CRITICAL");
        ModuleRiskBreakdownDto urlMetrics = new ModuleRiskBreakdownDto(urlTotal, urlLow, urlMed, urlHigh, urlCrit);

        // 3. Phishing Module Metrics (Indexed DB-level counts)
        long phishTotal = phishingAnalysisRepository.countByUser(user);
        long phishLow = phishingAnalysisRepository.countByUserAndRiskLevel(user, "LOW");
        long phishMed = phishingAnalysisRepository.countByUserAndRiskLevel(user, "MEDIUM");
        long phishHigh = phishingAnalysisRepository.countByUserAndRiskLevel(user, "HIGH");
        long phishCrit = phishingAnalysisRepository.countByUserAndRiskLevel(user, "CRITICAL");
        ModuleRiskBreakdownDto phishMetrics = new ModuleRiskBreakdownDto(phishTotal, phishLow, phishMed, phishHigh, phishCrit);

        // 4. QR Module Metrics (Indexed DB-level counts)
        long qrTotal = qrAnalysisRepository.countByUser(user);
        long qrLow = qrAnalysisRepository.countByUserAndRiskLevel(user, "LOW");
        long qrMed = qrAnalysisRepository.countByUserAndRiskLevel(user, "MEDIUM");
        long qrHigh = qrAnalysisRepository.countByUserAndRiskLevel(user, "HIGH");
        long qrCrit = qrAnalysisRepository.countByUserAndRiskLevel(user, "CRITICAL");
        ModuleRiskBreakdownDto qrMetrics = new ModuleRiskBreakdownDto(qrTotal, qrLow, qrMed, qrHigh, qrCrit);

        // 5. Aggregated Overall Platform Summary
        long totalScans = urlTotal + phishTotal + qrTotal;
        long totalLow = urlLow + phishLow + qrLow;
        long totalMed = urlMed + phishMed + qrMed;
        long totalHigh = urlHigh + phishHigh + qrHigh;
        long totalCrit = urlCrit + phishCrit + qrCrit;
        OverallSummaryDto summary = new OverallSummaryDto(totalScans, totalLow, totalMed, totalHigh, totalCrit);

        // 6. Unified Recent Activity Feed (Top 5 from each module, merged and sorted newest first, limited to 10)
        List<RecentActivityDto> activities = new ArrayList<>();

        List<UrlAnalysis> recentUrls = urlAnalysisRepository.findTop5ByUserOrderByAnalyzedAtDesc(user);
        for (UrlAnalysis u : recentUrls) {
            activities.add(new RecentActivityDto(u.getId(), "URL", u.getRiskScore(), u.getRiskLevel(), u.getUrl(), u.getAnalyzedAt()));
        }

        List<PhishingAnalysis> recentPhishing = phishingAnalysisRepository.findTop5ByUserOrderByAnalyzedAtDesc(user);
        for (PhishingAnalysis p : recentPhishing) {
            activities.add(new RecentActivityDto(p.getId(), "PHISHING", p.getRiskScore(), p.getRiskLevel(), "Phishing Threat Assessment", p.getAnalyzedAt()));
        }

        List<QrAnalysis> recentQr = qrAnalysisRepository.findTop5ByUserOrderByAnalyzedAtDesc(user);
        for (QrAnalysis q : recentQr) {
            activities.add(new RecentActivityDto(q.getId(), "QR", q.getRiskScore(), q.getRiskLevel(), "QR Code (" + q.getDecodedContentType() + ")", q.getAnalyzedAt()));
        }

        // Sort descending by timestamp (newest first)
        activities.sort((a, b) -> b.getAnalyzedAt().compareTo(a.getAnalyzedAt()));

        List<RecentActivityDto> topActivities = activities.stream().limit(10).toList();

        return new DashboardResponse(userSummary, summary, urlMetrics, phishMetrics, qrMetrics, topActivities);
    }
}
