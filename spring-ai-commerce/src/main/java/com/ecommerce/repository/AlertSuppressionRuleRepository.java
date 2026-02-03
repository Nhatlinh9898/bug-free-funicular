package com.ecommerce.repository;

import com.ecommerce.model.AlertSuppressionRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlertSuppressionRuleRepository extends JpaRepository<AlertSuppressionRule, Long> {
    List<AlertSuppressionRule> findByTypeAndEnabled(String type, boolean enabled);
    
    List<AlertSuppressionRule> findByDepartmentAndEnabled(String department, boolean enabled);
    
    List<AlertSuppressionRule> findByRoleAndEnabled(String role, boolean enabled);
    
    List<AlertSuppressionRule> findByActionTypeAndEnabled(String actionType, boolean enabled);
    
    AlertSuppressionRule findByName(String name);
    
    List<AlertSuppressionRule> findByEnabledTrue();
}
