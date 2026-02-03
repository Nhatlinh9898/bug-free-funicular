package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicResourceAnalyticsMetricsReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicResourceAnalyticsMetricsReportRepository extends JpaRepository<AcademicResourceAnalyticsMetricsReport, Long> {
    Optional<AcademicResourceAnalyticsMetricsReport> findByResourceId(Long resourceId);
    List<AcademicResourceAnalyticsMetricsReport> findByReportDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicResourceAnalyticsMetricsReport> findByStatus(String status);
    List<AcademicResourceAnalyticsMetricsReport> findByResourceType(String resourceType);
}
