package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicResourceAccessMetricsReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicResourceAccessMetricsReportRepository extends JpaRepository<AcademicResourceAccessMetricsReport, Long> {
    Optional<AcademicResourceAccessMetricsReport> findByResourceId(Long resourceId);
    List<AcademicResourceAccessMetricsReport> findByReportDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicResourceAccessMetricsReport> findByStatus(String status);
    List<AcademicResourceAccessMetricsReport> findByResourceType(String resourceType);
}
