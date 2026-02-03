package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicResourceHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicResourceHistoryRepository extends JpaRepository<AcademicResourceHistory, Long> {
    Optional<AcademicResourceHistory> findByResourceIdAndStudentId(Long resourceId, Long studentId);
    List<AcademicResourceHistory> findByResourceId(Long resourceId);
    List<AcademicResourceHistory> findByStudentId(Long studentId);
    List<AcademicResourceHistory> findByActionDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicResourceHistory> findByStatus(String status);
}
