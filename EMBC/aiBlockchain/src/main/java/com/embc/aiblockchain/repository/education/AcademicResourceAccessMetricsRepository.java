package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicResourceAccessMetrics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicResourceAccessMetricsRepository extends JpaRepository<AcademicResourceAccessMetrics, Long> {
    Optional<AcademicResourceAccessMetrics> findByResourceId(Long resourceId);
    List<AcademicResourceAccessMetrics> findByMetricsDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicResourceAccessMetrics> findByStatus(String status);
    List<AcademicResourceAccessMetrics> findByResourceType(String resourceType);
}
