package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.StudentPlacement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentPlacementRepository extends JpaRepository<StudentPlacement, Long> {
    Optional<StudentPlacement> findByStudentId(Long studentId);
    List<StudentPlacement> findByPlacementType(PlacementType placementType);
    List<StudentPlacement> findByStatus(String status);
    List<StudentPlacement> findByCompany(String company);
    List<StudentPlacement> findByStartDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
}
