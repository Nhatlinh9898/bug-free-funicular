package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicResourceAccessMetricsLogReportLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicResourceAccessMetricsLogReportLogRepository extends JpaRepository<AcademicResourceAccessMetricsLogReportLog, Long> {
    Optional<AcademicResourceAccessMetricsLogReportLog> findByResourceId(Long resourceId);
    List<AcademicResourceAccessMetricsLogReportLog> findByLogDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicResourceAccessMetricsLogReportLog> findByStatus(String status);
    List<AcademicResourceAccessMetricsLogReportLog> findByResourceType(String resourceType);
}
