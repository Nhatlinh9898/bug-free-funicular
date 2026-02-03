package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicResourceAnalyticsLogReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicResourceAnalyticsLogReportRepository extends JpaRepository<AcademicResourceAnalyticsLogReport, Long> {
    Optional<AcademicResourceAnalyticsLogReport> findByResourceId(Long resourceId);
    List<AcademicResourceAnalyticsLogReport> findByReportDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicResourceAnalyticsLogReport> findByStatus(String status);
    List<AcademicResourceAnalyticsLogReport> findByResourceType(String resourceType);
}
