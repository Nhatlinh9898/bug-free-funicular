package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.StudentResearch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentResearchRepository extends JpaRepository<StudentResearch, Long> {
    Optional<StudentResearch> findByStudentId(Long studentId);
    List<StudentResearch> findByResearchType(String researchType);
    List<StudentResearch> findByStatus(String status);
    List<StudentResearch> findByStartDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<StudentResearch> findByResearchTopic(String researchTopic);
}
