package com.ecommerce.repository;

import com.ecommerce.model.AlertEscalationPolicy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlertEscalationPolicyRepository extends JpaRepository<AlertEscalationPolicy, Long> {
    List<AlertEscalationPolicy> findBySeverityAndEnabled(String severity, boolean enabled);
    
    List<AlertEscalationPolicy> findByDepartmentAndEnabled(String department, boolean enabled);
    
    List<AlertEscalationPolicy> findByRoleAndEnabled(String role, boolean enabled);
    
    List<AlertEscalationPolicy> findByActionTypeAndEnabled(String actionType, boolean enabled);
    
    AlertEscalationPolicy findByName(String name);
    
    List<AlertEscalationPolicy> findByEnabledTrue();
}
