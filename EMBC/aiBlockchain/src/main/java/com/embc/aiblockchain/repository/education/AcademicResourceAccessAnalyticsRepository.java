package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicResourceAccessAnalytics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicResourceAccessAnalyticsRepository extends JpaRepository<AcademicResourceAccessAnalytics, Long> {
    Optional<AcademicResourceAccessAnalytics> findByResourceId(Long resourceId);
    List<AcademicResourceAccessAnalytics> findByAnalyticsDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicResourceAccessAnalytics> findByStatus(String status);
    List<AcademicResourceAccessAnalytics> findByResourceType(String resourceType);
}
