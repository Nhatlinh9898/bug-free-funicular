package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicResourceAccessMetricsDashboardReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicResourceAccessMetricsDashboardReportRepository extends JpaRepository<AcademicResourceAccessMetricsDashboardReport, Long> {
    Optional<AcademicResourceAccessMetricsDashboardReport> findByResourceId(Long resourceId);
    List<AcademicResourceAccessMetricsDashboardReport> findByReportDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicResourceAccessMetricsDashboardReport> findByStatus(String status);
    List<AcademicResourceAccessMetricsDashboardReport> findByResourceType(String resourceType);
}
