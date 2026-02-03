package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.StudentDevelopment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentDevelopmentRepository extends JpaRepository<StudentDevelopment, Long> {
    Optional<StudentDevelopment> findByStudentId(Long studentId);
    List<StudentDevelopment> findByDevelopmentType(String developmentType);
    List<StudentDevelopment> findByStatus(String status);
    List<StudentDevelopment> findByStartDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<StudentDevelopment> findBySkill(String skill);
}
