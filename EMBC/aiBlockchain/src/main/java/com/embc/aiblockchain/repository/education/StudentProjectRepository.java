package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.StudentProject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentProjectRepository extends JpaRepository<StudentProject, Long> {
    Optional<StudentProject> findByStudentId(Long studentId);
    List<StudentProject> findByProjectType(String projectType);
    List<StudentProject> findByStatus(String status);
    List<StudentProject> findByStartDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<StudentProject> findByProjectCategory(String projectCategory);
}
