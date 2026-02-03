package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicResourceSearch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicResourceSearchRepository extends JpaRepository<AcademicResourceSearch, Long> {
    Optional<AcademicResourceSearch> findByStudentIdAndSearchQuery(Long studentId, String searchQuery);
    List<AcademicResourceSearch> findByStudentId(Long studentId);
    List<AcademicResourceSearch> findBySearchDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicResourceSearch> findByStatus(String status);
}
