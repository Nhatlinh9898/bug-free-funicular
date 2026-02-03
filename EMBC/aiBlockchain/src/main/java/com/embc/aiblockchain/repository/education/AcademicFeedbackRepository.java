package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicFeedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicFeedbackRepository extends JpaRepository<AcademicFeedback, Long> {
    Optional<AcademicFeedback> findByStudentIdAndCourseId(Long studentId, Long courseId);
    List<AcademicFeedback> findByStudentId(Long studentId);
    List<AcademicFeedback> findByCourseId(Long courseId);
    List<AcademicFeedback> findByFeedbackDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicFeedback> findByStatus(String status);
}
