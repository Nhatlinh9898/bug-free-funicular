package com.ecommerce.repository;

import com.ecommerce.model.ModelValidation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ModelValidationRepository extends JpaRepository<ModelValidation, Long> {
    List<ModelValidation> findByModelId(String modelId);
    
    List<ModelValidation> findByValidationType(String validationType);
    
    List<ModelValidation> findByCategoryAndStatus(
            String category,
            String status
    );
    
    List<ModelValidation> findBySeverityAndStatus(
            String severity,
            String status
    );
    
    List<ModelValidation> findByDepartmentAndStatus(
            String department,
            String status
    );
    
    List<ModelValidation> findByRoleAndStatus(
            String role,
            String status
    );
    
    List<ModelValidation> findByCreatedAtBetween(
            OffsetDateTime start,
            OffsetDateTime end
    );
    
    List<ModelValidation> findByStatus(String status);
    
    ModelValidation findByName(String name);
}
