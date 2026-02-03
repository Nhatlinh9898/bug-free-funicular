package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicResourceUsage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicResourceUsageRepository extends JpaRepository<AcademicResourceUsage, Long> {
    Optional<AcademicResourceUsage> findByResourceId(Long resourceId);
    List<AcademicResourceUsage> findByUsageDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicResourceUsage> findByStatus(String status);
    List<AcademicResourceUsage> findByResourceType(String resourceType);
}
