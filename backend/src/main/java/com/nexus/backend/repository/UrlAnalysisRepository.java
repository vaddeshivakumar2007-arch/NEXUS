package com.nexus.backend.repository;

import com.nexus.backend.entity.UrlAnalysis;
import com.nexus.backend.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UrlAnalysisRepository extends JpaRepository<UrlAnalysis, Long> {

    // Retrieve a paginated list of scans belonging strictly to the specified user, newest first
    Page<UrlAnalysis> findByUserOrderByAnalyzedAtDesc(User user, Pageable pageable);

    // Retrieve a single analysis only if it belongs to the authenticated user (Tenant Data Isolation)
    Optional<UrlAnalysis> findByIdAndUser(Long id, User user);

    // Database-level count aggregations for dashboard metrics
    long countByUser(User user);

    long countByUserAndRiskLevel(User user, String riskLevel);

    // Top recent scans for unified dashboard activity feed
    java.util.List<UrlAnalysis> findTop5ByUserOrderByAnalyzedAtDesc(User user);
}
