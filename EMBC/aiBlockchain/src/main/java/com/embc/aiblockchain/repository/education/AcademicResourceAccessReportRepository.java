package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicResourceAccessReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicResourceAccessReportRepository extends JpaRepository<AcademicResourceAccessReport, Long> {
    Optional<AcademicResourceAccessReport> findByResourceId(Long resourceId);
    List<AcademicResourceAccessReport> findByReportDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicResourceAccessReport> findByStatus(String status);
    List<AcademicResourceAccessReport> findByResourceType(String resourceType);
}
