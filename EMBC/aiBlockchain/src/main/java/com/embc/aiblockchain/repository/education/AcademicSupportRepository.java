package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicSupport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicSupportRepository extends JpaRepository<AcademicSupport, Long> {
    Optional<AcademicSupport> findByStudentId(Long studentId);
    List<AcademicSupport> findBySupportType(String supportType);
    List<AcademicSupport> findByStatus(String status);
    List<AcademicSupport> findByStartDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicSupport> findByProvider(String provider);
}
