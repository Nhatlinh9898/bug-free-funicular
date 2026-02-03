package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicResourceUsageMetricsReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicResourceUsageMetricsReportRepository extends JpaRepository<AcademicResourceUsageMetricsReport, Long> {
    Optional<AcademicResourceUsageMetricsReport> findByResourceId(Long resourceId);
    List<AcademicResourceUsageMetricsReport> findByReportDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicResourceUsageMetricsReport> findByStatus(String status);
    List<AcademicResourceUsageMetricsReport> findByResourceType(String resourceType);
}
