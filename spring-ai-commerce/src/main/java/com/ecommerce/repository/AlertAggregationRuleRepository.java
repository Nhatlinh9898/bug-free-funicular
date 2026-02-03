package com.ecommerce.repository;

import com.ecommerce.model.AlertAggregationRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlertAggregationRuleRepository extends JpaRepository<AlertAggregationRule, Long> {
    List<AlertAggregationRule> findByTypeAndEnabled(String type, boolean enabled);
    
    List<AlertAggregationRule> findByDepartmentAndEnabled(String department, boolean enabled);
    
    List<AlertAggregationRule> findByRoleAndEnabled(String role, boolean enabled);
    
    List<AlertAggregationRule> findByActionTypeAndEnabled(String actionType, boolean enabled);
    
    AlertAggregationRule findByName(String name);
    
    List<AlertAggregationRule> findByEnabledTrue();
}
