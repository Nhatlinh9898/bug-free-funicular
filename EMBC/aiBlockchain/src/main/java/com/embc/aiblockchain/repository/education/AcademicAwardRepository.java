package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicAward;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicAwardRepository extends JpaRepository<AcademicAward, Long> {
    Optional<AcademicAward> findByStudentId(Long studentId);
    List<AcademicAward> findByAwardType(String awardType);
    List<AcademicAward> findByStatus(String status);
    List<AcademicAward> findByAwardDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicAward> findByAwardingBody(String awardingBody);
}
