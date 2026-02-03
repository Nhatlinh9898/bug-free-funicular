package com.ecommerce.repository;

import com.ecommerce.model.AlertDeduplicationRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlertDeduplicationRuleRepository extends JpaRepository<AlertDeduplicationRule, Long> {
    List<AlertDeduplicationRule> findByTypeAndEnabled(String type, boolean enabled);
    
    List<AlertDeduplicationRule> findByDepartmentAndEnabled(String department, boolean enabled);
    
    List<AlertDeduplicationRule> findByRoleAndEnabled(String role, boolean enabled);
    
    List<AlertDeduplicationRule> findByActionTypeAndEnabled(String actionType, boolean enabled);
    
    AlertDeduplicationRule findByName(String name);
    
    List<AlertDeduplicationRule> findByEnabledTrue();
}
