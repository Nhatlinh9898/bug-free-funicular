package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.StudentBehavior;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentBehaviorRepository extends JpaRepository<StudentBehavior, Long> {
    Optional<StudentBehavior> findByStudentId(Long studentId);
    List<StudentBehavior> findByBehaviorType(String behaviorType);
    List<StudentBehavior> findByStatus(String status);
    List<StudentBehavior> findByIncidentDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<StudentBehavior> findBySeverity(String severity);
}
