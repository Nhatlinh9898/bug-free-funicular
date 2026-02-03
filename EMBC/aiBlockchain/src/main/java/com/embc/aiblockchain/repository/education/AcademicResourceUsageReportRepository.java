package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicResourceUsageReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicResourceUsageReportRepository extends JpaRepository<AcademicResourceUsageReport, Long> {
    Optional<AcademicResourceUsageReport> findByResourceId(Long resourceId);
    List<AcademicResourceUsageReport> findByReportDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicResourceUsageReport> findByStatus(String status);
    List<AcademicResourceUsageReport> findByResourceType(String resourceType);
}
