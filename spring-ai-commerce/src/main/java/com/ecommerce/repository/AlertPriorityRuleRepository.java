package com.ecommerce.repository;

import com.ecommerce.model.AlertPriorityRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlertPriorityRuleRepository extends JpaRepository<AlertPriorityRule, Long> {
    List<AlertPriorityRule> findByPriorityAndEnabled(String priority, boolean enabled);
    
    List<AlertPriorityRule> findByDepartmentAndEnabled(String department, boolean enabled);
    
    List<AlertPriorityRule> findByRoleAndEnabled(String role, boolean enabled);
    
    List<AlertPriorityRule> findByActionTypeAndEnabled(String actionType, boolean enabled);
    
    AlertPriorityRule findByName(String name);
    
    List<AlertPriorityRule> findByEnabledTrue();
}
