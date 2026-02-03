package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicResourceAnalyticsMetricsLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicResourceAnalyticsMetricsLogRepository extends JpaRepository<AcademicResourceAnalyticsMetricsLog, Long> {
    Optional<AcademicResourceAnalyticsMetricsLog> findByResourceId(Long resourceId);
    List<AcademicResourceAnalyticsMetricsLog> findByLogDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicResourceAnalyticsMetricsLog> findByStatus(String status);
    List<AcademicResourceAnalyticsMetricsLog> findByResourceType(String resourceType);
}
