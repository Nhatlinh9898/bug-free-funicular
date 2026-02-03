package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicResourceShare;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicResourceShareRepository extends JpaRepository<AcademicResourceShare, Long> {
    Optional<AcademicResourceShare> findByStudentIdAndResourceId(Long studentId, Long resourceId);
    List<AcademicResourceShare> findByResourceId(Long resourceId);
    List<AcademicResourceShare> findByStudentId(Long studentId);
    List<AcademicResourceShare> findByShareDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicResourceShare> findByStatus(String status);
}
