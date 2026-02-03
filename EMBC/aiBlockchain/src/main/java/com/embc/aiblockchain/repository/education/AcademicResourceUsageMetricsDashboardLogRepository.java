package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicResourceUsageMetricsDashboardLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicResourceUsageMetricsDashboardLogRepository extends JpaRepository<AcademicResourceUsageMetricsDashboardLog, Long> {
    Optional<AcademicResourceUsageMetricsDashboardLog> findByResourceId(Long resourceId);
    List<AcademicResourceUsageMetricsDashboardLog> findByLogDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicResourceUsageMetricsDashboardLog> findByStatus(String status);
    List<AcademicResourceUsageMetricsDashboardLog> findByResourceType(String resourceType);
}
