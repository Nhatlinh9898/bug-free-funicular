package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicResourceAccessMetricsLogReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicResourceAccessMetricsLogReportRepository extends JpaRepository<AcademicResourceAccessMetricsLogReport, Long> {
    Optional<AcademicResourceAccessMetricsLogReport> findByResourceId(Long resourceId);
    List<AcademicResourceAccessMetricsLogReport> findByReportDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicResourceAccessMetricsLogReport> findByStatus(String status);
    List<AcademicResourceAccessMetricsLogReport> findByResourceType(String resourceType);
}
