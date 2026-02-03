package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicResourceAccess;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicResourceAccessRepository extends JpaRepository<AcademicResourceAccess, Long> {
    Optional<AcademicResourceAccess> findByStudentIdAndResourceId(Long studentId, Long resourceId);
    List<AcademicResourceAccess> findByStudentId(Long studentId);
    List<AcademicResourceAccess> findByResourceId(Long resourceId);
    List<AcademicResourceAccess> findByAccessDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicResourceAccess> findByStatus(String status);
}
