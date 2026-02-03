package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicResourceCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicResourceCategoryRepository extends JpaRepository<AcademicResourceCategory, Long> {
    Optional<AcademicResourceCategory> findByCategoryId(Long categoryId);
    List<AcademicResourceCategory> findByCategoryName(String categoryName);
    List<AcademicResourceCategory> findByStatus(String status);
    List<AcademicResourceCategory> findByCreationDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicResourceCategory> findByParentCategoryId(Long parentCategoryId);
}
