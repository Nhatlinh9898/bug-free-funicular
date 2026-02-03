package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicResourceAnalyticsMetricsLogReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicResourceAnalyticsMetricsLogReportRepository extends JpaRepository<AcademicResourceAnalyticsMetricsLogReport, Long> {
    Optional<AcademicResourceAnalyticsMetricsLogReport> findByResourceId(Long resourceId);
    List<AcademicResourceAnalyticsMetricsLogReport> findByReportDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicResourceAnalyticsMetricsLogReport> findByStatus(String status);
    List<AcademicResourceAnalyticsMetricsLogReport> findByResourceType(String resourceType);
}
