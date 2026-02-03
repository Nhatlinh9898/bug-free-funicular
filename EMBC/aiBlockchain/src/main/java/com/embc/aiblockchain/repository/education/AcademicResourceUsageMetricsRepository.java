package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicResourceUsageMetrics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicResourceUsageMetricsRepository extends JpaRepository<AcademicResourceUsageMetrics, Long> {
    Optional<AcademicResourceUsageMetrics> findByResourceId(Long resourceId);
    List<AcademicResourceUsageMetrics> findByMetricsDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicResourceUsageMetrics> findByStatus(String status);
    List<AcademicResourceUsageMetrics> findByResourceType(String resourceType);
}
