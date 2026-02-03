package com.ecommerce.repository;

import com.ecommerce.model.MarketAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MarketAnalysisRepository extends JpaRepository<MarketAnalysis, Long> {
    List<MarketAnalysis> findByAnalysisType(String type);
    List<MarketAnalysis> findByMetric(String metric);
    List<MarketAnalysis> findByCreatedAtBetween(java.time.LocalDateTime start, java.time.LocalDateTime end);
    List<MarketAnalysis> findByConfidenceGreaterThan(double confidence);
}
