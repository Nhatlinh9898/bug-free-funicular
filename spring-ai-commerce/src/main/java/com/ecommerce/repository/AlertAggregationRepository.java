package com.ecommerce.repository;

import com.ecommerce.model.AlertAggregation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlertAggregationRepository extends JpaRepository<AlertAggregation, Long> {
    List<AlertAggregation> findByAggregationId(String aggregationId);
    
    List<AlertAggregation> findByRuleIdAndStatus(String ruleId, String status);
    
    List<AlertAggregation> findByStatus(String status);
    
    List<AlertAggregation> findBySeverityAndStatus(
            String severity,
            String status
    );
    
    List<AlertAggregation> findByNotificationTypeAndStatus(
            String notificationType,
            String status
    );
    
    List<AlertAggregation> findByAggregationFieldAndFieldValue(
            String field,
            String value
    );
}
