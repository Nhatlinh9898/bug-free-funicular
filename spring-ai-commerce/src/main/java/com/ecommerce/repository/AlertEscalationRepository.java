package com.ecommerce.repository;

import com.ecommerce.model.AlertEscalation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlertEscalationRepository extends JpaRepository<AlertEscalation, Long> {
    List<AlertEscalation> findByTypeAndStatus(String type, String status);
    
    List<AlertEscalation> findByCategoryAndStatus(String category, String status);
    
    List<AlertEscalation> findBySeverityAndStatus(String severity, String status);
    
    List<AlertEscalation> findByDepartmentAndStatus(String department, String status);
    
    List<AlertEscalation> findByRoleAndStatus(String role, String status);
    
    List<AlertEscalation> findByActionTypeAndStatus(String actionType, String status);
    
    List<AlertEscalation> findByNotificationTypeAndStatus(String notificationType, String status);
    
    AlertEscalation findByNameAndStatus(String name, String status);
    
    List<AlertEscalation> findByStatus(String status);
    
    List<AlertEscalation> findByEnabledTrue();
}
