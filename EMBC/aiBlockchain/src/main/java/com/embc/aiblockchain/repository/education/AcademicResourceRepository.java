package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicResource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicResourceRepository extends JpaRepository<AcademicResource, Long> {
    Optional<AcademicResource> findById(Long id);
    List<AcademicResource> findByResourceType(String resourceType);
    List<AcademicResource> findByStatus(String status);
    List<AcademicResource> findByAccessLevel(String accessLevel);
    List<AcademicResource> findByLastUpdatedBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
}
