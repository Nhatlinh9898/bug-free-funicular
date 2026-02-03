package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicResourceAccessMetricsDashboardLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicResourceAccessMetricsDashboardLogRepository extends JpaRepository<AcademicResourceAccessMetricsDashboardLog, Long> {
    Optional<AcademicResourceAccessMetricsDashboardLog> findByResourceId(Long resourceId);
    List<AcademicResourceAccessMetricsDashboardLog> findByLogDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicResourceAccessMetricsDashboardLog> findByStatus(String status);
    List<AcademicResourceAccessMetricsDashboardLog> findByResourceType(String resourceType);
}
