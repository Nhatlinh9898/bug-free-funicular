package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicResourceUsageMetricsReportLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicResourceUsageMetricsReportLogRepository extends JpaRepository<AcademicResourceUsageMetricsReportLog, Long> {
    Optional<AcademicResourceUsageMetricsReportLog> findByResourceId(Long resourceId);
    List<AcademicResourceUsageMetricsReportLog> findByLogDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicResourceUsageMetricsReportLog> findByStatus(String status);
    List<AcademicResourceUsageMetricsReportLog> findByResourceType(String resourceType);
}
