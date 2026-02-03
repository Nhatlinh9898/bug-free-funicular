package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicResourceAnalyticsMetricsLogReportLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicResourceAnalyticsMetricsLogReportLogRepository extends JpaRepository<AcademicResourceAnalyticsMetricsLogReportLog, Long> {
    Optional<AcademicResourceAnalyticsMetricsLogReportLog> findByResourceId(Long resourceId);
    List<AcademicResourceAnalyticsMetricsLogReportLog> findByLogDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicResourceAnalyticsMetricsLogReportLog> findByStatus(String status);
    List<AcademicResourceAnalyticsMetricsLogReportLog> findByResourceType(String resourceType);
}
