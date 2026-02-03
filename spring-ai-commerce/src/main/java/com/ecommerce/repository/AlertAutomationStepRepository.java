package com.ecommerce.repository;

import com.ecommerce.model.AlertAutomationStep;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlertAutomationStepRepository extends JpaRepository<AlertAutomationStep, Long> {
    List<AlertAutomationStep> findByAutomationIdAndStatus(String automationId, String status);
    
    List<AlertAutomationStep> findByTypeAndStatus(String type, String status);
    
    List<AlertAutomationStep> findByDepartmentAndStatus(String department, String status);
    
    List<AlertAutomationStep> findByRoleAndStatus(String role, String status);
    
    List<AlertAutomationStep> findByActionTypeAndStatus(String actionType, String status);
    
    List<AlertAutomationStep> findByExecutionCountGreaterThan(Integer count);
    
    AlertAutomationStep findByAutomationIdAndStepNumber(String automationId, Integer stepNumber);
    
    List<AlertAutomationStep> findByStatus(String status);
    
    List<AlertAutomationStep> findByEnabledTrue();
}
