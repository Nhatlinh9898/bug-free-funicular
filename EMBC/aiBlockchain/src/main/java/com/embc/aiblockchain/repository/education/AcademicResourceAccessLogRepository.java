package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicResourceAccessLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicResourceAccessLogRepository extends JpaRepository<AcademicResourceAccessLog, Long> {
    Optional<AcademicResourceAccessLog> findByStudentIdAndResourceId(Long studentId, Long resourceId);
    List<AcademicResourceAccessLog> findByStudentId(Long studentId);
    List<AcademicResourceAccessLog> findByResourceId(Long resourceId);
    List<AcademicResourceAccessLog> findByAccessDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicResourceAccessLog> findByStatus(String status);
}
