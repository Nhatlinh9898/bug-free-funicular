package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.Fee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface FeeRepository extends JpaRepository<Fee, Long>, JpaSpecificationExecutor<Fee> {
    List<Fee> findByStudentId(Long studentId);
    List<Fee> findByClassInfoId(Long classId);
    List<Fee> findByFeeType(Fee.FeeType feeType);
    List<Fee> findByDueDateBetween(LocalDate start, LocalDate end);
    List<Fee> findByIsActiveTrueAndDueDateBefore(LocalDate date);
}
