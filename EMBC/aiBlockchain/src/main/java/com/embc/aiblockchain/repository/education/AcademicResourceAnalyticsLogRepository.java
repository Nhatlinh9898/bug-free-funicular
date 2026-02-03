package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicResourceAnalyticsLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicResourceAnalyticsLogRepository extends JpaRepository<AcademicResourceAnalyticsLog, Long> {
    Optional<AcademicResourceAnalyticsLog> findByResourceId(Long resourceId);
    List<AcademicResourceAnalyticsLog> findByLogDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicResourceAnalyticsLog> findByStatus(String status);
    List<AcademicResourceAnalyticsLog> findByResourceType(String resourceType);
}
