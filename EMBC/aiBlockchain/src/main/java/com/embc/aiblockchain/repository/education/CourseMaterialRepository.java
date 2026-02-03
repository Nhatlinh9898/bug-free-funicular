package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.CourseMaterial;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CourseMaterialRepository extends JpaRepository<CourseMaterial, Long> {
    Optional<CourseMaterial> findByCourseId(Long courseId);
    List<CourseMaterial> findByMaterialType(String materialType);
    List<CourseMaterial> findByStatus(String status);
    List<CourseMaterial> findByUploadDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<CourseMaterial> findByAccessLevel(String accessLevel);
}
