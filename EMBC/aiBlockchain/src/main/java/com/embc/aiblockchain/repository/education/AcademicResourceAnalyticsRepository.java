package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicResourceAnalytics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicResourceAnalyticsRepository extends JpaRepository<AcademicResourceAnalytics, Long> {
    Optional<AcademicResourceAnalytics> findByResourceId(Long resourceId);
    List<AcademicResourceAnalytics> findByAnalyticsDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicResourceAnalytics> findByStatus(String status);
    List<AcademicResourceAnalytics> findByResourceType(String resourceType);
}
