package com.ecommerce.repository;

import com.ecommerce.model.AlertVisualization;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlertVisualizationRepository extends JpaRepository<AlertVisualization, Long> {
    List<AlertVisualization> findByTypeAndEnabled(String type, boolean enabled);
    
    List<AlertVisualization> findByCategoryAndEnabled(String category, boolean enabled);
    
    List<AlertVisualization> findBySeverityAndEnabled(String severity, boolean enabled);
    
    List<AlertVisualization> findByDepartmentAndEnabled(String department, boolean enabled);
    
    List<AlertVisualization> findByRoleAndEnabled(String role, boolean enabled);
    
    AlertVisualization findByName(String name);
    
    List<AlertVisualization> findByEnabledTrue();
}
