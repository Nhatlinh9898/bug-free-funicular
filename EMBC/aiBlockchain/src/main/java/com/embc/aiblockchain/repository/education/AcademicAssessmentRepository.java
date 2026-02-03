package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicAssessment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicAssessmentRepository extends JpaRepository<AcademicAssessment, Long> {
    Optional<AcademicAssessment> findByStudentId(Long studentId);
    List<AcademicAssessment> findByAssessmentType(String assessmentType);
    List<AcademicAssessment> findByStatus(String status);
    List<AcademicAssessment> findByAssessmentDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicAssessment> findByGrade(String grade);
}
