package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.StudentActivity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentActivityRepository extends JpaRepository<StudentActivity, Long> {
    Optional<StudentActivity> findByStudentId(Long studentId);
    List<StudentActivity> findByActivityType(String activityType);
    List<StudentActivity> findByStatus(String status);
    List<StudentActivity> findByActivityDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<StudentActivity> findByCategory(String category);
}
