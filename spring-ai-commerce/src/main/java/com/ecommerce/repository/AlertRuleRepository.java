package com.ecommerce.repository;

import com.ecommerce.model.AlertRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AlertRuleRepository extends JpaRepository<AlertRule, Long> {
    List<AlertRule> findByTypeAndEnabled(String type, boolean enabled);
    
    List<AlertRule> findBySeverityAndEnabled(String severity, boolean enabled);
    
    List<AlertRule> findByNotificationTypeAndEnabled(String notificationType, boolean enabled);
    
    AlertRule findByName(String name);
    
    List<AlertRule> findByEnabledTrue();
}
