package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicResourceUsageLogReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicResourceUsageLogReportRepository extends JpaRepository<AcademicResourceUsageLogReport, Long> {
    Optional<AcademicResourceUsageLogReport> findByResourceId(Long resourceId);
    List<AcademicResourceUsageLogReport> findByReportDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicResourceUsageLogReport> findByStatus(String status);
    List<AcademicResourceUsageLogReport> findByResourceType(String resourceType);
}
