package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicResourceAnalyticsMetrics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicResourceAnalyticsMetricsRepository extends JpaRepository<AcademicResourceAnalyticsMetrics, Long> {
    Optional<AcademicResourceAnalyticsMetrics> findByResourceId(Long resourceId);
    List<AcademicResourceAnalyticsMetrics> findByMetricsDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicResourceAnalyticsMetrics> findByStatus(String status);
    List<AcademicResourceAnalyticsMetrics> findByResourceType(String resourceType);
}
