package com.ecommerce.repository;

import com.ecommerce.model.AlertCorrelationRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlertCorrelationRuleRepository extends JpaRepository<AlertCorrelationRule, Long> {
    List<AlertCorrelationRule> findByTypeAndEnabled(String type, boolean enabled);
    
    List<AlertCorrelationRule> findByDepartmentAndEnabled(String department, boolean enabled);
    
    List<AlertCorrelationRule> findByRoleAndEnabled(String role, boolean enabled);
    
    List<AlertCorrelationRule> findByActionTypeAndEnabled(String actionType, boolean enabled);
    
    AlertCorrelationRule findByName(String name);
    
    List<AlertCorrelationRule> findByEnabledTrue();
}
