package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicResourceAnalyticsMetricsDashboardReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicResourceAnalyticsMetricsDashboardReportRepository extends JpaRepository<AcademicResourceAnalyticsMetricsDashboardReport, Long> {
    Optional<AcademicResourceAnalyticsMetricsDashboardReport> findByResourceId(Long resourceId);
    List<AcademicResourceAnalyticsMetricsDashboardReport> findByReportDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicResourceAnalyticsMetricsDashboardReport> findByStatus(String status);
    List<AcademicResourceAnalyticsMetricsDashboardReport> findByResourceType(String resourceType);
}
