package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicResourceComment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicResourceCommentRepository extends JpaRepository<AcademicResourceComment, Long> {
    Optional<AcademicResourceComment> findByStudentIdAndResourceId(Long studentId, Long resourceId);
    List<AcademicResourceComment> findByResourceId(Long resourceId);
    List<AcademicResourceComment> findByStudentId(Long studentId);
    List<AcademicResourceComment> findByCommentDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicResourceComment> findByStatus(String status);
}
