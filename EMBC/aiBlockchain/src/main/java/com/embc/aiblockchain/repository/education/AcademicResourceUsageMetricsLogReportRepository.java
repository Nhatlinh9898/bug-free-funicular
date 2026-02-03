package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicResourceUsageMetricsLogReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicResourceUsageMetricsLogReportRepository extends JpaRepository<AcademicResourceUsageMetricsLogReport, Long> {
    Optional<AcademicResourceUsageMetricsLogReport> findByResourceId(Long resourceId);
    List<AcademicResourceUsageMetricsLogReport> findByReportDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicResourceUsageMetricsLogReport> findByStatus(String status);
    List<AcademicResourceUsageMetricsLogReport> findByResourceType(String resourceType);
}
