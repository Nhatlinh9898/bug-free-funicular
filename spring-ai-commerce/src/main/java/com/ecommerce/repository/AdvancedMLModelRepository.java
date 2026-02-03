package com.ecommerce.repository;

import com.ecommerce.model.AdvancedMLModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AdvancedMLModelRepository extends JpaRepository<AdvancedMLModel, Long> {
    List<AdvancedMLModel> findByModelTypeAndEnabled(String modelType, boolean enabled);
    
    List<AdvancedMLModel> findByCategoryAndEnabled(String category, boolean enabled);
    
    List<AdvancedMLModel> findBySeverityAndEnabled(String severity, boolean enabled);
    
    List<AdvancedMLModel> findByDepartmentAndEnabled(String department, boolean enabled);
    
    List<AdvancedMLModel> findByRoleAndEnabled(String role, boolean enabled);
    
    AdvancedMLModel findByName(String name);
    
    List<AdvancedMLModel> findByStatus(String status);
    
    List<AdvancedMLModel> findByEnabledTrue();
}
