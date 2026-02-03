package com.ecommerce.repository;

import com.ecommerce.model.AlertAnalytics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlertAnalyticsRepository extends JpaRepository<AlertAnalytics, Long> {
    List<AlertAnalytics> findByCategory(String category);
    
    List<AlertAnalytics> findBySeverity(String severity);
    
    List<AlertAnalytics> findByPriority(String priority);
    
    List<AlertAnalytics> findByStatus(String status);
    
    List<AlertAnalytics> findByDepartment(String department);
    
    List<AlertAnalytics> findByWorkflow(String workflow);
    
    List<AlertAnalytics> findByCreatedAtBetween(
            OffsetDateTime start,
            OffsetDateTime end
    );
}
