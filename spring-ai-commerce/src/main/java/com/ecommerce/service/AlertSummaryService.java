package com.ecommerce.service;

import com.ecommerce.model.*;
import com.ecommerce.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AlertSummaryService {
    
    @Autowired
    private AlertSummaryRepository summaryRepository;
    
    @Autowired
    private AlertPriorityRuleRepository priorityRuleRepository;
    
    @Autowired
    private AlertAggregationService aggregationService;
    
    @Autowired
    private AlertRuleService alertRuleService;
    
    private Map<String, AlertSummary> activeSummaries = new HashMap<>();
    
    public AlertSummary createSummary(AlertHistory alert) {
        AlertSummary existingSummary = findExistingSummary(alert);
        
        if (existingSummary != null) {
            return updateSummary(existingSummary, alert);
        }
        
        return createNewSummary(alert);
    }
    
    private AlertSummary findExistingSummary(AlertHistory alert) {
        List<AlertSummary> summaries = summaryRepository.findByDepartment(alert.getDetails().get("department"));
        
        return summaries.stream()
            .filter(summary -> summary.getStatus().equals("OPEN")
                && summary.getCategory().equals(alert.getDetails().get("category"))
                && summary.getPriority().equals(determinePriority(alert)))
            .findFirst()
            .orElse(null);
    }
    
    private AlertSummary createNewSummary(AlertHistory alert) {
        AlertSummary summary = new AlertSummary();
        summary.setTitle(generateSummaryTitle(alert));
        summary.setDescription(generateSummaryDescription(alert));
        summary.setSeverity(alert.getSeverity());
        summary.setPriority(determinePriority(alert));
        summary.setCategory(determineCategory(alert));
        summary.setAlertCount(1);
        summary.setStatus("OPEN");
        summary.setAssignedTo(getDefaultAssignee(alert));
        summary.setDepartment(alert.getDetails().get("department"));
        summary.setNotificationType(alert.getNotificationType());
        summary.setNotificationTarget(alert.getNotificationTarget());
        summary.setFirstAlertTime(alert.getTriggeredAt());
        summary.setLastAlertTime(alert.getTriggeredAt());
        
        AlertSummary saved = summaryRepository.save(summary);
        activeSummaries.put(saved.getSummaryId(), saved);
        return saved;
    }
    
    private AlertSummary updateSummary(AlertSummary summary, AlertHistory alert) {
        summary.setAlertCount(summary.getAlertCount() + 1);
        summary.setLastAlertTime(alert.getTriggeredAt());
        summary.setUpdatedAt(OffsetDateTime.now());
        
        AlertSummary saved = summaryRepository.save(summary);
        activeSummaries.put(saved.getSummaryId(), saved);
        return saved;
    }
    
    private String determinePriority(AlertHistory alert) {
        List<AlertPriorityRule> rules = priorityRuleRepository.findByEnabledTrue();
        
        for (AlertPriorityRule rule : rules) {
            if (matchesRule(rule, alert)) {
                return rule.getPriority();
            }
        }
        
        return "MEDIUM"; // Default priority
    }
    
    private String determineCategory(AlertHistory alert) {
        // Implement category determination logic
        return "SECURITY"; // Default category
    }
    
    private String getDefaultAssignee(AlertHistory alert) {
        // Implement default assignee logic
        return "security-team"; // Default assignee
    }
    
    private boolean matchesRule(AlertPriorityRule rule, AlertHistory alert) {
        try {
            return evaluateCondition(rule.getCondition(), alert);
        } catch (Exception e) {
            return false;
        }
    }
    
    private boolean evaluateCondition(String condition, AlertHistory alert) {
        // Implement JSON condition evaluation
        return true; // Placeholder implementation
    }
    
    private String generateSummaryTitle(AlertHistory alert) {
        return String.format("[%s] %s Alert - %s",
            alert.getSeverity(),
            alert.getDetails().get("category"),
            alert.getDetails().get("description")
        );
    }
    
    private String generateSummaryDescription(AlertHistory alert) {
        return String.format("""
            Alert Details:
            - Type: %s
            - Severity: %s
            - Department: %s
            - User: %s
            - Action: %s
            - Time: %s
            - IP: %s
            - User Agent: %s
            """,
            alert.getDetails().get("type"),
            alert.getSeverity(),
            alert.getDetails().get("department"),
            alert.getDetails().get("user"),
            alert.getDetails().get("action"),
            alert.getTriggeredAt(),
            alert.getDetails().get("ip"),
            alert.getDetails().get("userAgent")
        );
    }
    
    public void assignToUser(String summaryId, String userId) {
        AlertSummary summary = activeSummaries.get(summaryId);
        if (summary != null) {
            summary.setAssignedTo(userId);
            summaryRepository.save(summary);
        }
    }
    
    public void updateStatus(String summaryId, String status) {
        AlertSummary summary = activeSummaries.get(summaryId);
        if (summary != null) {
            summary.setStatus(status);
            summaryRepository.save(summary);
        }
    }
    
    @Scheduled(fixedRate = 3600000) // Every hour
    public void cleanupResolvedSummaries() {
        OffsetDateTime now = OffsetDateTime.now();
        
        List<AlertSummary> resolvedSummaries = summaryRepository.findByStatus("RESOLVED");
        
        for (AlertSummary summary : resolvedSummaries) {
            if (now.isAfter(summary.getLastAlertTime().plusDays(7))) { // Remove after 7 days
                summaryRepository.delete(summary);
                activeSummaries.remove(summary.getSummaryId());
            }
        }
    }
    
    public List<AlertSummary> getActiveSummaries() {
        return summaryRepository.findByStatus("OPEN");
    }
    
    public List<AlertSummary> getSummariesByPriority(String priority) {
        return summaryRepository.findByPriorityAndStatus(priority, "OPEN");
    }
    
    public List<AlertSummary> getSummariesByCategory(String category) {
        return summaryRepository.findByCategoryAndStatus(category, "OPEN");
    }
    
    public List<AlertSummary> getSummariesByDepartment(String department) {
        return summaryRepository.findByDepartmentAndStatus(department, "OPEN");
    }
}
