package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicResourceUsageMetricsLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicResourceUsageMetricsLogRepository extends JpaRepository<AcademicResourceUsageMetricsLog, Long> {
    Optional<AcademicResourceUsageMetricsLog> findByResourceId(Long resourceId);
    List<AcademicResourceUsageMetricsLog> findByLogDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicResourceUsageMetricsLog> findByStatus(String status);
    List<AcademicResourceUsageMetricsLog> findByResourceType(String resourceType);
}
