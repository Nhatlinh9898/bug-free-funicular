package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.StudentScholarship;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentScholarshipRepository extends JpaRepository<StudentScholarship, Long> {
    Optional<StudentScholarship> findByStudentId(Long studentId);
    List<StudentScholarship> findByScholarshipType(String scholarshipType);
    List<StudentScholarship> findByStatus(String status);
    List<StudentScholarship> findByAwardDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<StudentScholarship> findByAmountGreaterThan(Double amount);
}
