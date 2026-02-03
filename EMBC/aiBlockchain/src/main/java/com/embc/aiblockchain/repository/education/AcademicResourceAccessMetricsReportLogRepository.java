package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicResourceAccessMetricsReportLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicResourceAccessMetricsReportLogRepository extends JpaRepository<AcademicResourceAccessMetricsReportLog, Long> {
    Optional<AcademicResourceAccessMetricsReportLog> findByResourceId(Long resourceId);
    List<AcademicResourceAccessMetricsReportLog> findByLogDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicResourceAccessMetricsReportLog> findByStatus(String status);
    List<AcademicResourceAccessMetricsReportLog> findByResourceType(String resourceType);
}
