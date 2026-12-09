package com.nexus.backend.phishing.repository;

import com.nexus.backend.entity.User;
import com.nexus.backend.phishing.entity.PhishingAnalysis;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Spring Data JPA Repository for PhishingAnalysis records.
 * Enforces Tenant Data Isolation by scoping history queries to the authenticated User entity.
 */
@Repository
public interface PhishingAnalysisRepository extends JpaRepository<PhishingAnalysis, Long> {

    // Retrieve paginated scan history for the authenticated user, sorted newest first
    Page<PhishingAnalysis> findByUserOrderByAnalyzedAtDesc(User user, Pageable pageable);

    // Retrieve a single analysis only if it belongs to the authenticated user (prevents IDOR)
    Optional<PhishingAnalysis> findByIdAndUser(Long id, User user);

    // Database-level count aggregations for dashboard metrics
    long countByUser(User user);

    long countByUserAndRiskLevel(User user, String riskLevel);

    // Top recent scans for unified dashboard activity feed
    java.util.List<PhishingAnalysis> findTop5ByUserOrderByAnalyzedAtDesc(User user);
}
