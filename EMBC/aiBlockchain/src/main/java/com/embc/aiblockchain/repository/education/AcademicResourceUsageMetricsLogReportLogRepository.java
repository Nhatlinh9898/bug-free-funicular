package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicResourceUsageMetricsLogReportLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicResourceUsageMetricsLogReportLogRepository extends JpaRepository<AcademicResourceUsageMetricsLogReportLog, Long> {
    Optional<AcademicResourceUsageMetricsLogReportLog> findByResourceId(Long resourceId);
    List<AcademicResourceUsageMetricsLogReportLog> findByLogDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicResourceUsageMetricsLogReportLog> findByStatus(String status);
    List<AcademicResourceUsageMetricsLogReportLog> findByResourceType(String resourceType);
}
