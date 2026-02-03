package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicResourceUsageAnalytics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicResourceUsageAnalyticsRepository extends JpaRepository<AcademicResourceUsageAnalytics, Long> {
    Optional<AcademicResourceUsageAnalytics> findByResourceId(Long resourceId);
    List<AcademicResourceUsageAnalytics> findByAnalyticsDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicResourceUsageAnalytics> findByStatus(String status);
    List<AcademicResourceUsageAnalytics> findByResourceType(String resourceType);
}
