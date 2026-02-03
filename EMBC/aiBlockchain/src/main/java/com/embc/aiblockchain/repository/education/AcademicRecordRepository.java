package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicRecordRepository extends JpaRepository<AcademicRecord, Long> {
    Optional<AcademicRecord> findByStudentId(Long studentId);
    List<AcademicRecord> findByProgram(String program);
    List<AcademicRecord> findByStatus(AcademicStatus status);
    List<AcademicRecord> findByGpaGreaterThan(Double gpa);
    List<AcademicRecord> findByTotalCreditsGreaterThan(Integer credits);
}
