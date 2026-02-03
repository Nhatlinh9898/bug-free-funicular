package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicResourceAccessMetricsLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicResourceAccessMetricsLogRepository extends JpaRepository<AcademicResourceAccessMetricsLog, Long> {
    Optional<AcademicResourceAccessMetricsLog> findByResourceId(Long resourceId);
    List<AcademicResourceAccessMetricsLog> findByLogDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicResourceAccessMetricsLog> findByStatus(String status);
    List<AcademicResourceAccessMetricsLog> findByResourceType(String resourceType);
}
