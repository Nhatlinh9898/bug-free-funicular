package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicResourceAnalyticsDashboardReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicResourceAnalyticsDashboardReportRepository extends JpaRepository<AcademicResourceAnalyticsDashboardReport, Long> {
    Optional<AcademicResourceAnalyticsDashboardReport> findByResourceId(Long resourceId);
    List<AcademicResourceAnalyticsDashboardReport> findByReportDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicResourceAnalyticsDashboardReport> findByStatus(String status);
    List<AcademicResourceAnalyticsDashboardReport> findByResourceType(String resourceType);
}
