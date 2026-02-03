package com.ecommerce.repository;

import com.ecommerce.model.NotificationTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationTemplateRepository extends JpaRepository<NotificationTemplate, Long> {
    List<NotificationTemplate> findByTypeAndEnabledTrue(String type);
    
    List<NotificationTemplate> findByCategoryAndEnabledTrue(String category);
    
    List<NotificationTemplate> findBySeverityAndEnabledTrue(String severity);
    
    List<NotificationTemplate> findByDepartmentAndEnabledTrue(String department);
    
    List<NotificationTemplate> findByRoleAndEnabledTrue(String role);
    
    List<NotificationTemplate> findByActionTypeAndEnabledTrue(String actionType);
    
    NotificationTemplate findByNameAndEnabledTrue(String name);
    
    List<NotificationTemplate> findByEnabledTrue();
    
    List<NotificationTemplate> findByCreatedAtBetween(
            OffsetDateTime start,
            OffsetDateTime end
    );
}
