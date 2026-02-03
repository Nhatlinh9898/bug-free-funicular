package com.ecommerce.repository;

import com.ecommerce.model.AlertWorkflow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlertWorkflowRepository extends JpaRepository<AlertWorkflow, Long> {
    List<AlertWorkflow> findByCategoryAndEnabled(String category, boolean enabled);
    
    List<AlertWorkflow> findByPriorityAndEnabled(String priority, boolean enabled);
    
    List<AlertWorkflow> findByDepartmentAndEnabled(String department, boolean enabled);
    
    List<AlertWorkflow> findByRoleAndEnabled(String role, boolean enabled);
    
    AlertWorkflow findByName(String name);
    
    List<AlertWorkflow> findByEnabledTrue();
}
