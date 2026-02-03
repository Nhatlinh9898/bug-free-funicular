package com.ecommerce.report;

import com.ecommerce.model.UserActivity;
import com.ecommerce.service.UserActivityAnalyzer;
import com.ecommerce.service.UserActivityAuditService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import javax.mail.MessagingException;
import java.io.IOException;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class UserActivityReportGenerator {
    
    @Autowired
    private UserActivityAnalyzer activityAnalyzer;
    
    @Autowired
    private UserActivityAuditService auditService;
    
    @Autowired
    private TemplateEngine templateEngine;
    
    public String generateDailyReport() {
        Context context = new Context();
        
        // Add report data
        context.setVariable("date", OffsetDateTime.now());
        context.setVariable("activeUsers", activityAnalyzer.getActiveUsersByHour());
        context.setVariable("topActions", activityAnalyzer.getTopActions(10));
        context.setVariable("deviceDistribution", activityAnalyzer.getDeviceUsageDistribution());
        context.setVariable("browserDistribution", activityAnalyzer.getBrowserUsageDistribution());
        context.setVariable("complianceViolations", activityAnalyzer.getComplianceViolationsByDepartment());
        context.setVariable("anomalies", activityAnalyzer.getAnomaliesByUser());
        
        return templateEngine.process("daily-report", context);
    }
    
    public String generateWeeklyReport() {
        Context context = new Context();
        
        // Calculate weekly data
        OffsetDateTime now = OffsetDateTime.now();
        OffsetDateTime weekStart = now.minusDays(7);
        
        // Add report data
        context.setVariable("startDate", weekStart);
        context.setVariable("endDate", now);
        context.setVariable("weeklySummary", getWeeklySummary(weekStart, now));
        context.setVariable("trendAnalysis", getTrendAnalysis(weekStart, now));
        context.setVariable("complianceStats", getComplianceStatistics(weekStart, now));
        
        return templateEngine.process("weekly-report", context);
    }
    
    public String generateCustomReport(OffsetDateTime start, OffsetDateTime end) {
        Context context = new Context();
        
        // Add report data
        context.setVariable("startDate", start);
        context.setVariable("endDate", end);
        context.setVariable("activitySummary", getActivitySummary(start, end));
        context.setVariable("userStats", getUserStatistics(start, end));
        context.setVariable("deviceStats", getDeviceStatistics(start, end));
        context.setVariable("complianceStats", getComplianceStatistics(start, end));
        
        return templateEngine.process("custom-report", context);
    }
    
    private Map<String, Object> getWeeklySummary(OffsetDateTime start, OffsetDateTime end) {
        Map<String, Object> summary = new HashMap<>();
        
        // Calculate total activities
        long totalActivities = auditService.getAuditTrailForTimeRange(start, end).size();
        
        // Calculate compliance violations
        long violations = auditService.getAuditTrailForComplianceViolations().stream()
                .filter(activity -> activity.getTimestamp().isAfter(start))
                .count();
        
        // Calculate anomalies
        long anomalies = activityAnalyzer.getAnomaliesByUser().size();
        
        summary.put("totalActivities", totalActivities);
        summary.put("violations", violations);
        summary.put("anomalies", anomalies);
        
        return summary;
    }
    
    private Map<String, Object> getTrendAnalysis(OffsetDateTime start, OffsetDateTime end) {
        Map<String, Object> trends = new HashMap<>();
        
        // Calculate daily activity trends
        Map<String, Long> dailyTrends = auditService.getAuditTrailForTimeRange(start, end).stream()
                .collect(Collectors.groupingBy(
                        activity -> activity.getTimestamp().getDayOfWeek().toString(),
                        Collectors.counting()
                ));
        
        // Calculate action trends
        Map<String, Long> actionTrends = auditService.getAuditTrailForTimeRange(start, end).stream()
                .collect(Collectors.groupingBy(
                        UserActivity::getAction,
                        Collectors.counting()
                ));
        
        trends.put("dailyTrends", dailyTrends);
        trends.put("actionTrends", actionTrends);
        
        return trends;
    }
    
    private Map<String, Object> getComplianceStatistics(OffsetDateTime start, OffsetDateTime end) {
        Map<String, Object> stats = new HashMap<>();
        
        // Calculate compliance violations by department
        Map<String, Long> violationsByDept = activityAnalyzer.getComplianceViolationsByDepartment();
        
        // Calculate compliance rate
        long totalActivities = auditService.getAuditTrailForTimeRange(start, end).size();
        long violations = violationsByDept.values().stream().mapToLong(Long::longValue).sum();
        double complianceRate = (totalActivities - violations) / (double) totalActivities * 100;
        
        stats.put("violationsByDept", violationsByDept);
        stats.put("complianceRate", complianceRate);
        
        return stats;
    }
    
    private Map<String, Object> getActivitySummary(OffsetDateTime start, OffsetDateTime end) {
        Map<String, Object> summary = new HashMap<>();
        
        // Calculate total activities
        long totalActivities = auditService.getAuditTrailForTimeRange(start, end).size();
        
        // Calculate active users
        Set<String> activeUsers = auditService.getAuditTrailForTimeRange(start, end).stream()
                .map(UserActivity::getUserId)
                .collect(Collectors.toSet());
        
        summary.put("totalActivities", totalActivities);
        summary.put("activeUsers", activeUsers.size());
        
        return summary;
    }
    
    private Map<String, Object> getUserStatistics(OffsetDateTime start, OffsetDateTime end) {
        Map<String, Object> stats = new HashMap<>();
        
        // Calculate user activity distribution
        Map<String, Long> userActivity = auditService.getAuditTrailForTimeRange(start, end).stream()
                .collect(Collectors.groupingBy(
                        UserActivity::getUsername,
                        Collectors.counting()
                ));
        
        // Calculate top users
        List<Map.Entry<String, Long>> topUsers = userActivity.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(10)
                .collect(Collectors.toList());
        
        stats.put("userActivity", userActivity);
        stats.put("topUsers", topUsers);
        
        return stats;
    }
    
    private Map<String, Object> getDeviceStatistics(OffsetDateTime start, OffsetDateTime end) {
        Map<String, Object> stats = new HashMap<>();
        
        // Calculate device distribution
        Map<String, Long> deviceDist = auditService.getAuditTrailForTimeRange(start, end).stream()
                .collect(Collectors.groupingBy(
                        UserActivity::getDeviceType,
                        Collectors.counting()
                ));
        
        // Calculate browser distribution
        Map<String, Long> browserDist = auditService.getAuditTrailForTimeRange(start, end).stream()
                .collect(Collectors.groupingBy(
                        UserActivity::getBrowser,
                        Collectors.counting()
                ));
        
        stats.put("deviceDist", deviceDist);
        stats.put("browserDist", browserDist);
        
        return stats;
    }
}
