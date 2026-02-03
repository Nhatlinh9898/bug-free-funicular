package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicResourceTag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicResourceTagRepository extends JpaRepository<AcademicResourceTag, Long> {
    Optional<AcademicResourceTag> findByResourceIdAndTagId(Long resourceId, Long tagId);
    List<AcademicResourceTag> findByResourceId(Long resourceId);
    List<AcademicResourceTag> findByTagId(Long tagId);
    List<AcademicResourceTag> findByStatus(String status);
    List<AcademicResourceTag> findByCreationDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
}
