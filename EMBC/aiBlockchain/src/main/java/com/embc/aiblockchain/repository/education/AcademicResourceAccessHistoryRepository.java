package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicResourceAccessHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicResourceAccessHistoryRepository extends JpaRepository<AcademicResourceAccessHistory, Long> {
    Optional<AcademicResourceAccessHistory> findByStudentIdAndResourceId(Long studentId, Long resourceId);
    List<AcademicResourceAccessHistory> findByStudentId(Long studentId);
    List<AcademicResourceAccessHistory> findByResourceId(Long resourceId);
    List<AcademicResourceAccessHistory> findByAccessDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicResourceAccessHistory> findByStatus(String status);
}
