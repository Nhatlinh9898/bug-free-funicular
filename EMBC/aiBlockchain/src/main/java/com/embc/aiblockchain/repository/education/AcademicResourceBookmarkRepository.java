package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicResourceBookmark;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicResourceBookmarkRepository extends JpaRepository<AcademicResourceBookmark, Long> {
    Optional<AcademicResourceBookmark> findByStudentIdAndResourceId(Long studentId, Long resourceId);
    List<AcademicResourceBookmark> findByStudentId(Long studentId);
    List<AcademicResourceBookmark> findByResourceId(Long resourceId);
    List<AcademicResourceBookmark> findByBookmarkDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicResourceBookmark> findByStatus(String status);
}
