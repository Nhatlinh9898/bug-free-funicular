package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicResourceAnalyticsReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicResourceAnalyticsReportRepository extends JpaRepository<AcademicResourceAnalyticsReport, Long> {
    Optional<AcademicResourceAnalyticsReport> findByResourceId(Long resourceId);
    List<AcademicResourceAnalyticsReport> findByReportDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicResourceAnalyticsReport> findByStatus(String status);
    List<AcademicResourceAnalyticsReport> findByResourceType(String resourceType);
}
