package com.ecommerce.repository;

import com.ecommerce.model.AlertAutomation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlertAutomationRepository extends JpaRepository<AlertAutomation, Long> {
    List<AlertAutomation> findByCategoryAndStatus(String category, String status);
    
    List<AlertAutomation> findBySeverityAndStatus(String severity, String status);
    
    List<AlertAutomation> findByDepartmentAndStatus(String department, String status);
    
    List<AlertAutomation> findByRoleAndStatus(String role, String status);
    
    List<AlertAutomation> findByExecutionCountGreaterThan(Integer count);
    
    AlertAutomation findByName(String name);
    
    List<AlertAutomation> findByStatus(String status);
    
    List<AlertAutomation> findByEnabledTrue();
}
