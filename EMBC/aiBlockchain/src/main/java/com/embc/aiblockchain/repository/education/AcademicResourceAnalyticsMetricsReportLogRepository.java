package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicResourceAnalyticsMetricsReportLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicResourceAnalyticsMetricsReportLogRepository extends JpaRepository<AcademicResourceAnalyticsMetricsReportLog, Long> {
    Optional<AcademicResourceAnalyticsMetricsReportLog> findByResourceId(Long resourceId);
    List<AcademicResourceAnalyticsMetricsReportLog> findByLogDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicResourceAnalyticsMetricsReportLog> findByStatus(String status);
    List<AcademicResourceAnalyticsMetricsReportLog> findByResourceType(String resourceType);
}
