package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicResourceUsageLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicResourceUsageLogRepository extends JpaRepository<AcademicResourceUsageLog, Long> {
    Optional<AcademicResourceUsageLog> findByResourceId(Long resourceId);
    List<AcademicResourceUsageLog> findByUsageDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicResourceUsageLog> findByStatus(String status);
    List<AcademicResourceUsageLog> findByResourceType(String resourceType);
}
