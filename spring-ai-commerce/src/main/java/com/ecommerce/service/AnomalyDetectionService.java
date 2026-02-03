package com.ecommerce.service;

import com.ecommerce.event.UserActivityEvent;
import com.ecommerce.event.UserActivityEventPublisher;
import com.ecommerce.model.UserActivity;
import com.ecommerce.repository.UserActivityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AnomalyDetectionService {
    
    @Autowired
    private UserActivityRepository userActivityRepository;
    
    @Autowired
    private UserActivityEventPublisher eventPublisher;
    
    private Map<String, Double> userActivityBaseline = new HashMap<>();
    private Map<String, Double> departmentActivityBaseline = new HashMap<>();
    private Map<String, Double> roleActivityBaseline = new HashMap<>();
    private Map<String, Double> timeOfDayBaseline = new HashMap<>();
    
    @Scheduled(cron = "0 0 * * * ?") // Every hour
    public void updateBaselines() {
        updateUserActivityBaseline();
        updateDepartmentActivityBaseline();
        updateRoleActivityBaseline();
        updateTimeOfDayBaseline();
    }
    
    private void updateUserActivityBaseline() {
        OffsetDateTime now = OffsetDateTime.now();
        OffsetDateTime weekAgo = now.minus(7, ChronoUnit.DAYS);
        
        List<UserActivity> activities = userActivityRepository.findByTimestampBetween(weekAgo, now);
        
        Map<String, Double> baseline = activities.stream()
                .collect(Collectors.groupingBy(
                        UserActivity::getUserId,
                        Collectors.averagingDouble(activity -> 1.0) // Count activities
                ));
        
        userActivityBaseline = baseline;
    }
    
    private void updateDepartmentActivityBaseline() {
        OffsetDateTime now = OffsetDateTime.now();
        OffsetDateTime weekAgo = now.minus(7, ChronoUnit.DAYS);
        
        List<UserActivity> activities = userActivityRepository.findByTimestampBetween(weekAgo, now);
        
        Map<String, Double> baseline = activities.stream()
                .collect(Collectors.groupingBy(
                        UserActivity::getDepartment,
                        Collectors.averagingDouble(activity -> 1.0) // Count activities
                ));
        
        departmentActivityBaseline = baseline;
    }
    
    private void updateRoleActivityBaseline() {
        OffsetDateTime now = OffsetDateTime.now();
        OffsetDateTime weekAgo = now.minus(7, ChronoUnit.DAYS);
        
        List<UserActivity> activities = userActivityRepository.findByTimestampBetween(weekAgo, now);
        
        Map<String, Double> baseline = activities.stream()
                .collect(Collectors.groupingBy(
                        UserActivity::getRole,
                        Collectors.averagingDouble(activity -> 1.0) // Count activities
                ));
        
        roleActivityBaseline = baseline;
    }
    
    private void updateTimeOfDayBaseline() {
        OffsetDateTime now = OffsetDateTime.now();
        OffsetDateTime weekAgo = now.minus(7, ChronoUnit.DAYS);
        
        List<UserActivity> activities = userActivityRepository.findByTimestampBetween(weekAgo, now);
        
        Map<String, Double> baseline = activities.stream()
                .collect(Collectors.groupingBy(
                        activity -> activity.getTimestamp().getHour() + "h",
                        Collectors.averagingDouble(activity -> 1.0) // Count activities
                ));
        
        timeOfDayBaseline = baseline;
    }
    
    public void detectAnomalies(UserActivity activity) {
        double anomalyScore = calculateAnomalyScore(activity);
        
        if (anomalyScore > 0.8) {
            UserActivityEvent event = new UserActivityEvent();
            event.setUserId(activity.getUserId());
            event.setUsername(activity.getUsername());
            event.setAction(activity.getAction());
            event.setResourceType(activity.getResourceType());
            event.setResourceId(activity.getResourceId());
            event.setDetails(activity.getDetails());
            event.setTimestamp(activity.getTimestamp());
            event.setIpAddress(activity.getIpAddress());
            event.setUserAgent(activity.getUserAgent());
            event.setStatus(activity.getStatus());
            event.setComplianceStatus(activity.getComplianceStatus());
            event.setThreatLevel(calculateThreatLevel(anomalyScore));
            event.setAnomalyScore(String.valueOf(anomalyScore));
            
            eventPublisher.publishUserActivityEvent(event);
        }
    }
    
    private double calculateAnomalyScore(UserActivity activity) {
        double score = 0.0;
        
        // User activity deviation
        double userScore = calculateDeviation(
                activity.getUserId(),
                userActivityBaseline,
                activity.getTimestamp()
        );
        
        // Department activity deviation
        double deptScore = calculateDeviation(
                activity.getDepartment(),
                departmentActivityBaseline,
                activity.getTimestamp()
        );
        
        // Role activity deviation
        double roleScore = calculateDeviation(
                activity.getRole(),
                roleActivityBaseline,
                activity.getTimestamp()
        );
        
        // Time of day deviation
        double timeScore = calculateDeviation(
                activity.getTimestamp().getHour() + "h",
                timeOfDayBaseline,
                activity.getTimestamp()
        );
        
        // Combine scores
        score = (userScore * 0.4) + // User behavior is most important
                (deptScore * 0.2) +  // Department context
                (roleScore * 0.2) +  // Role context
                (timeScore * 0.2);    // Time pattern
        
        return Math.min(1.0, score); // Cap at 1.0
    }
    
    private double calculateDeviation(String key, Map<String, Double> baseline, OffsetDateTime timestamp) {
        if (baseline.isEmpty()) return 0.0;
        
        double baselineValue = baseline.getOrDefault(key, 0.0);
        double currentValue = 1.0; // Each activity is counted as 1
        
        // Calculate z-score
        double mean = baseline.values().stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
        double stdDev = calculateStandardDeviation(baseline.values());
        
        if (stdDev == 0) return 0.0;
        
        double zScore = (currentValue - mean) / stdDev;
        
        // Convert z-score to anomaly score (0-1 range)
        return Math.min(1.0, Math.abs(zScore) / 3.0); // 3 standard deviations is considered high
    }
    
    private double calculateStandardDeviation(Collection<Double> values) {
        double mean = values.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
        double variance = values.stream()
                .mapToDouble(value -> Math.pow(value - mean, 2))
                .average()
                .orElse(0.0);
        return Math.sqrt(variance);
    }
    
    private String calculateThreatLevel(double anomalyScore) {
        if (anomalyScore >= 0.9) return "CRITICAL";
        if (anomalyScore >= 0.7) return "HIGH";
        if (anomalyScore >= 0.5) return "MEDIUM";
        return "LOW";
    }
}
