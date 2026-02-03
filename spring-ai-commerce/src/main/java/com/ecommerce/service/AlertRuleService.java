package com.ecommerce.service;

import com.ecommerce.model.AlertRule;
import com.ecommerce.repository.AlertRuleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class AlertRuleService {
    
    @Autowired
    private AlertRuleRepository alertRuleRepository;
    
    @Autowired
    private EmailService emailService;
    
    public AlertRule createAlertRule(AlertRule rule) {
        return alertRuleRepository.save(rule);
    }
    
    public AlertRule updateAlertRule(AlertRule rule) {
        return alertRuleRepository.save(rule);
    }
    
    public void deleteAlertRule(Long id) {
        alertRuleRepository.deleteById(id);
    }
    
    public AlertRule getAlertRuleById(Long id) {
        return alertRuleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Alert rule not found"));
    }
    
    public List<AlertRule> getAllAlertRules() {
        return alertRuleRepository.findAll();
    }
    
    public List<AlertRule> getEnabledAlertRules() {
        return alertRuleRepository.findByEnabledTrue();
    }
    
    public List<AlertRule> getAlertRulesByType(String type) {
        return alertRuleRepository.findByTypeAndEnabled(type, true);
    }
    
    public List<AlertRule> getAlertRulesBySeverity(String severity) {
        return alertRuleRepository.findBySeverityAndEnabled(severity, true);
    }
    
    public List<AlertRule> getAlertRulesByNotificationType(String notificationType) {
        return alertRuleRepository.findByNotificationTypeAndEnabled(notificationType, true);
    }
    
    public void evaluateAlertRules(UserActivity activity) {
        List<AlertRule> rules = getEnabledAlertRules();
        
        for (AlertRule rule : rules) {
            if (evaluateCondition(rule, activity)) {
                triggerAlert(rule, activity);
            }
        }
    }
    
    private boolean evaluateCondition(AlertRule rule, UserActivity activity) {
        switch (rule.getType()) {
            case "ACTIVITY":
                return evaluateActivityCondition(rule.getCondition(), activity);
            case "COMPLIANCE":
                return evaluateComplianceCondition(rule.getCondition(), activity);
            case "ANOMALY":
                return evaluateAnomalyCondition(rule.getCondition(), activity);
            case "PERFORMANCE":
                return evaluatePerformanceCondition(rule.getCondition(), activity);
            default:
                return false;
        }
    }
    
    private boolean evaluateActivityCondition(String condition, UserActivity activity) {
        // Example: {"action":"LOGIN","frequency":"3","timeframe":"1h"}
        try {
            // Parse condition and evaluate activity
            return true; // Placeholder implementation
        } catch (Exception e) {
            return false;
        }
    }
    
    private boolean evaluateComplianceCondition(String condition, UserActivity activity) {
        // Example: {"status":"VIOLATION","department":"FINANCE"}
        try {
            // Parse condition and evaluate compliance
            return true; // Placeholder implementation
        } catch (Exception e) {
            return false;
        }
    }
    
    private boolean evaluateAnomalyCondition(String condition, UserActivity activity) {
        // Example: {"score":"0.8","threatLevel":"HIGH"}
        try {
            // Parse condition and evaluate anomaly
            return true; // Placeholder implementation
        } catch (Exception e) {
            return false;
        }
    }
    
    private boolean evaluatePerformanceCondition(String condition, UserActivity activity) {
        // Example: {"responseTime":"5000","frequency":"5"}
        try {
            // Parse condition and evaluate performance
            return true; // Placeholder implementation
        } catch (Exception e) {
            return false;
        }
    }
    
    private void triggerAlert(AlertRule rule, UserActivity activity) {
        switch (rule.getNotificationType()) {
            case "EMAIL":
                sendEmailAlert(rule, activity);
                break;
            // Add more notification types as needed
        }
    }
    
    private void sendEmailAlert(AlertRule rule, UserActivity activity) {
        String subject = String.format("[Alert] %s - %s", rule.getSeverity(), rule.getName());
        String body = String.format("""
            Alert Triggered: %s
            Severity: %s
            Description: %s
            
            Activity Details:
            User: %s
            Action: %s
            Resource: %s
            Time: %s
            """,
            rule.getName(),
            rule.getSeverity(),
            rule.getDescription(),
            activity.getUsername(),
            activity.getAction(),
            activity.getResourceType(),
            activity.getTimestamp());
        
        emailService.sendAlertNotification(
            rule.getNotificationTarget(),
            subject,
            body
        );
    }
}
