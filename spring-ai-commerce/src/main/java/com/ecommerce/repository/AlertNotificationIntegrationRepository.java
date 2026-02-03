package com.ecommerce.repository;

import com.ecommerce.model.AlertNotificationIntegration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlertNotificationIntegrationRepository extends JpaRepository<AlertNotificationIntegration, Long> {
    List<AlertNotificationIntegration> findByTypeAndStatus(String type, String status);
    
    List<AlertNotificationIntegration> findByProviderAndStatus(String provider, String status);
    
    List<AlertNotificationIntegration> findByCategoryAndStatus(String category, String status);
    
    List<AlertNotificationIntegration> findBySeverityAndStatus(String severity, String status);
    
    List<AlertNotificationIntegration> findByDepartmentAndStatus(String department, String status);
    
    List<AlertNotificationIntegration> findByRoleAndStatus(String role, String status);
    
    List<AlertNotificationIntegration> findByActionTypeAndStatus(String actionType, String status);
    
    AlertNotificationIntegration findByNameAndStatus(String name, String status);
    
    List<AlertNotificationIntegration> findByStatus(String status);
    
    List<AlertNotificationIntegration> findByLastTestStatus(String testStatus);
    
    List<AlertNotificationIntegration> findByEnabledTrue();
}
