package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicResourceAccessLogReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicResourceAccessLogReportRepository extends JpaRepository<AcademicResourceAccessLogReport, Long> {
    Optional<AcademicResourceAccessLogReport> findByResourceId(Long resourceId);
    List<AcademicResourceAccessLogReport> findByReportDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicResourceAccessLogReport> findByStatus(String status);
    List<AcademicResourceAccessLogReport> findByResourceType(String resourceType);
}
