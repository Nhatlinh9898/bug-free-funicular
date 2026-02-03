package com.ecommerce.service;

import com.ecommerce.model.AlertSuppressionRule;
import com.ecommerce.model.AlertHistory;
import com.ecommerce.repository.AlertSuppressionRuleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AlertSuppressionService {
    
    @Autowired
    private AlertSuppressionRuleRepository suppressionRuleRepository;
    
    @Autowired
    private AlertHistoryService alertHistoryService;
    
    @Autowired
    private AlertRuleService alertRuleService;
    
    private Map<String, OffsetDateTime> suppressionCache = new HashMap<>();
    
    public boolean shouldSuppressAlert(AlertHistory alert) {
        List<AlertSuppressionRule> rules = suppressionRuleRepository.findByEnabledTrue();
        
        for (AlertSuppressionRule rule : rules) {
            if (matchesRule(rule, alert)) {
                String suppressionKey = generateSuppressionKey(rule, alert);
                
                if (isSuppressed(suppressionKey, rule)) {
                    return true;
                }
            }
        }
        
        return false;
    }
    
    private boolean matchesRule(AlertSuppressionRule rule, AlertHistory alert) {
        // Check type match
        if (!rule.getType().equals(alert.getRuleType())) {
            return false;
        }
        
        // Check department filter if specified
        if (rule.getDepartment() != null && !rule.getDepartment().equals(alert.getDetails().get("department"))) {
            return false;
        }
        
        // Check role filter if specified
        if (rule.getRole() != null && !rule.getRole().equals(alert.getDetails().get("role"))) {
            return false;
        }
        
        // Check action type filter if specified
        if (rule.getActionType() != null && !rule.getActionType().equals(alert.getDetails().get("action"))) {
            return false;
        }
        
        // Evaluate condition
        try {
            return evaluateCondition(rule.getCondition(), alert);
        } catch (Exception e) {
            // If condition evaluation fails, don't suppress
            return false;
        }
    }
    
    private boolean evaluateCondition(String condition, AlertHistory alert) {
        // Implement JSON condition evaluation
        return true; // Placeholder implementation
    }
    
    private String generateSuppressionKey(AlertSuppressionRule rule, AlertHistory alert) {
        StringBuilder key = new StringBuilder();
        key.append(rule.getId());
        key.append("_");
        key.append(alert.getDetails().get(rule.getCorrelationField()));
        return key.toString();
    }
    
    private boolean isSuppressed(String key, AlertSuppressionRule rule) {
        OffsetDateTime now = OffsetDateTime.now();
        OffsetDateTime suppressionTime = suppressionCache.get(key);
        
        if (suppressionTime == null) {
            suppressionCache.put(key, now);
            return false;
        }
        
        OffsetDateTime suppressionEnd = suppressionTime.plusMinutes(rule.getSuppressionDurationMinutes());
        
        if (now.isBefore(suppressionEnd)) {
            return true;
        }
        
        // Remove expired suppression
        suppressionCache.remove(key);
        return false;
    }
    
    @Scheduled(fixedRate = 3600000) // Every hour
    public void cleanupSuppressionCache() {
        OffsetDateTime now = OffsetDateTime.now();
        
        suppressionCache.entrySet().removeIf(entry -> {
            OffsetDateTime suppressionTime = entry.getValue();
            return now.isAfter(suppressionTime.plusMinutes(1440)); // Remove entries older than 1 day
        });
    }
}
