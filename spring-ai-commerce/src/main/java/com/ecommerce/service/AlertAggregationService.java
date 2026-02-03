package com.ecommerce.service;

import com.ecommerce.model.AlertAggregation;
import com.ecommerce.model.AlertHistory;
import com.ecommerce.repository.AlertAggregationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AlertAggregationService {
    
    @Autowired
    private AlertAggregationRepository aggregationRepository;
    
    @Autowired
    private AlertHistoryService alertHistoryService;
    
    @Autowired
    private AlertRuleService alertRuleService;
    
    private Map<String, AlertAggregation> activeAggregations = new HashMap<>();
    
    public AlertAggregation aggregateAlert(AlertHistory alert) {
        AlertAggregation existingAggregation = findExistingAggregation(alert);
        
        if (existingAggregation != null) {
            return updateAggregation(existingAggregation, alert);
        }
        
        return createNewAggregation(alert);
    }
    
    private AlertAggregation findExistingAggregation(AlertHistory alert) {
        List<AlertAggregation> aggregations = aggregationRepository.findByAggregationFieldAndFieldValue(
            alert.getDetails().get("aggregationField"),
            alert.getDetails().get("fieldValue")
        );
        
        return aggregations.stream()
            .filter(agg -> agg.getStatus().equals("ACTIVE")
                && agg.getRuleId().equals(alert.getRuleId()))
            .findFirst()
            .orElse(null);
    }
    
    private AlertAggregation createNewAggregation(AlertHistory alert) {
        AlertAggregation aggregation = new AlertAggregation();
        aggregation.setRuleId(alert.getRuleId());
        aggregation.setRuleName(alert.getRuleName());
        aggregation.setRuleType(alert.getRuleType());
        aggregation.setAggregationField(alert.getDetails().get("aggregationField"));
        aggregation.setFieldValue(alert.getDetails().get("fieldValue"));
        aggregation.setAlertCount(1);
        aggregation.setSeverity(alert.getSeverity());
        aggregation.setNotificationType(alert.getNotificationType());
        aggregation.setNotificationTarget(alert.getNotificationTarget());
        aggregation.setFirstAlertTime(alert.getTriggeredAt());
        aggregation.setLastAlertTime(alert.getTriggeredAt());
        
        AlertAggregation saved = aggregationRepository.save(aggregation);
        activeAggregations.put(saved.getAggregationId(), saved);
        return saved;
    }
    
    private AlertAggregation updateAggregation(AlertAggregation aggregation, AlertHistory alert) {
        aggregation.setAlertCount(aggregation.getAlertCount() + 1);
        aggregation.setLastAlertTime(alert.getTriggeredAt());
        aggregation.setUpdatedAt(OffsetDateTime.now());
        
        AlertAggregation saved = aggregationRepository.save(aggregation);
        activeAggregations.put(saved.getAggregationId(), saved);
        return saved;
    }
    
    public void resolveAggregation(String aggregationId) {
        AlertAggregation aggregation = activeAggregations.get(aggregationId);
        if (aggregation != null) {
            aggregation.setStatus("RESOLVED");
            aggregationRepository.save(aggregation);
            activeAggregations.remove(aggregationId);
        }
    }
    
    @Scheduled(fixedRate = 3600000) // Every hour
    public void cleanupResolvedAggregations() {
        OffsetDateTime now = OffsetDateTime.now();
        
        List<AlertAggregation> resolvedAggregations = aggregationRepository.findByStatus("RESOLVED");
        
        for (AlertAggregation agg : resolvedAggregations) {
            if (now.isAfter(agg.getLastAlertTime().plusDays(7))) { // Remove after 7 days
                aggregationRepository.delete(agg);
                activeAggregations.remove(agg.getAggregationId());
            }
        }
    }
    
    public List<AlertAggregation> getActiveAggregations() {
        return aggregationRepository.findByStatus("ACTIVE");
    }
    
    public List<AlertAggregation> getAggregationsBySeverity(String severity) {
        return aggregationRepository.findBySeverityAndStatus(severity, "ACTIVE");
    }
    
    public List<AlertAggregation> getAggregationsByNotificationType(String type) {
        return aggregationRepository.findByNotificationTypeAndStatus(type, "ACTIVE");
    }
}
