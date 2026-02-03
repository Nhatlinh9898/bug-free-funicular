package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicCompliance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicComplianceRepository extends JpaRepository<AcademicCompliance, Long> {
    Optional<AcademicCompliance> findByStudentId(Long studentId);
    List<AcademicCompliance> findByComplianceType(String complianceType);
    List<AcademicCompliance> findByStatus(String status);
    List<AcademicCompliance> findByAuditDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicCompliance> findByRequirement(String requirement);
}
