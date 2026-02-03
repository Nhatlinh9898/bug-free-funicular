package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicResourceRating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicResourceRatingRepository extends JpaRepository<AcademicResourceRating, Long> {
    Optional<AcademicResourceRating> findByStudentIdAndResourceId(Long studentId, Long resourceId);
    List<AcademicResourceRating> findByResourceId(Long resourceId);
    List<AcademicResourceRating> findByStudentId(Long studentId);
    List<AcademicResourceRating> findByRatingDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicResourceRating> findByStatus(String status);
}
