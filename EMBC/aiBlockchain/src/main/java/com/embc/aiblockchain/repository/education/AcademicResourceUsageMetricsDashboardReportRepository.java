package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicResourceUsageMetricsDashboardReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicResourceUsageMetricsDashboardReportRepository extends JpaRepository<AcademicResourceUsageMetricsDashboardReport, Long> {
    Optional<AcademicResourceUsageMetricsDashboardReport> findByResourceId(Long resourceId);
    List<AcademicResourceUsageMetricsDashboardReport> findByReportDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicResourceUsageMetricsDashboardReport> findByStatus(String status);
    List<AcademicResourceUsageMetricsDashboardReport> findByResourceType(String resourceType);
}
