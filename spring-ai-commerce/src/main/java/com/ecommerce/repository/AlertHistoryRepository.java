package com.ecommerce.repository;

import com.ecommerce.model.AlertHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;

@Repository
public interface AlertHistoryRepository extends JpaRepository<AlertHistory, Long> {
    List<AlertHistory> findByAlertId(String alertId);
    
    List<AlertHistory> findByRuleIdAndStatus(Long ruleId, String status);
    
    List<AlertHistory> findByStatus(String status);
    
    List<AlertHistory> findByTriggeredAtBetween(
            OffsetDateTime startDate,
            OffsetDateTime endDate
    );
    
    List<AlertHistory> findBySeverityAndStatus(
            String severity,
            String status
    );
    
    List<AlertHistory> findByNotificationTypeAndStatus(
            String notificationType,
            String status
    );
    
    List<AlertHistory> findByRuleTypeAndStatus(
            String ruleType,
            String status
    );
}
