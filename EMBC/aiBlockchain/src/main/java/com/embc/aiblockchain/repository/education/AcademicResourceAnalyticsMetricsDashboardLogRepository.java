package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicResourceAnalyticsMetricsDashboardLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicResourceAnalyticsMetricsDashboardLogRepository extends JpaRepository<AcademicResourceAnalyticsMetricsDashboardLog, Long> {
    Optional<AcademicResourceAnalyticsMetricsDashboardLog> findByResourceId(Long resourceId);
    List<AcademicResourceAnalyticsMetricsDashboardLog> findByLogDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicResourceAnalyticsMetricsDashboardLog> findByStatus(String status);
    List<AcademicResourceAnalyticsMetricsDashboardLog> findByResourceType(String resourceType);
}
