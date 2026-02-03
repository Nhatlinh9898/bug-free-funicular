package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicProgressRepository extends JpaRepository<AcademicProgress, Long> {
    Optional<AcademicProgress> findByStudentId(Long studentId);
    List<AcademicProgress> findByProgressType(String progressType);
    List<AcademicProgress> findByStatus(String status);
    List<AcademicProgress> findByProgressDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicProgress> findByGpa(Double gpa);
}
