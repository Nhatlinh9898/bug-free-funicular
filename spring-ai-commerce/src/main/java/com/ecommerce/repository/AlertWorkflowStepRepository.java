package com.ecommerce.repository;

import com.ecommerce.model.AlertWorkflowStep;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlertWorkflowStepRepository extends JpaRepository<AlertWorkflowStep, Long> {
    List<AlertWorkflowStep> findByWorkflowIdAndStatus(String workflowId, String status);
    
    List<AlertWorkflowStep> findByTypeAndStatus(String type, String status);
    
    List<AlertWorkflowStep> findByDepartmentAndStatus(String department, String status);
    
    List<AlertWorkflowStep> findByRoleAndStatus(String role, String status);
    
    List<AlertWorkflowStep> findByActionTypeAndStatus(String actionType, String status);
    
    List<AlertWorkflowStep> findByNotificationTypeAndStatus(String notificationType, String status);
    
    AlertWorkflowStep findByWorkflowIdAndStepNumber(String workflowId, Integer stepNumber);
    
    List<AlertWorkflowStep> findByStatus(String status);
    
    List<AlertWorkflowStep> findByEnabledTrue();
}
