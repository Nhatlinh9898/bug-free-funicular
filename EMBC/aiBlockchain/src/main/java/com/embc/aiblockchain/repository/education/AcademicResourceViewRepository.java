package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicResourceView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicResourceViewRepository extends JpaRepository<AcademicResourceView, Long> {
    Optional<AcademicResourceView> findByStudentIdAndResourceId(Long studentId, Long resourceId);
    List<AcademicResourceView> findByResourceId(Long resourceId);
    List<AcademicResourceView> findByStudentId(Long studentId);
    List<AcademicResourceView> findByViewDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicResourceView> findByStatus(String status);
}
