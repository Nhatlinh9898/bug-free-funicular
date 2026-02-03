package com.ecommerce.service;

import com.ecommerce.model.UserActivity;
import com.ecommerce.repository.UserActivityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class UserActivityAnalyzer {
    
    @Autowired
    private UserActivityRepository userActivityRepository;
    
    public Map<String, Long> getTopActions(int limit) {
        List<UserActivity> activities = userActivityRepository.findAll();
        return activities.stream()
                .collect(Collectors.groupingBy(UserActivity::getAction))
                .entrySet().stream()
                .sorted(Map.Entry.<String, List<UserActivity>>comparingByValue(Comparator.comparing(List::size).reversed()))
                .limit(limit)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> (long) entry.getValue().size(),
                        (oldValue, newValue) -> oldValue,
                        LinkedHashMap::new
                ));
    }
    
    public Map<String, Long> getActiveUsersByHour() {
        OffsetDateTime now = OffsetDateTime.now();
        OffsetDateTime startOfDay = now.withHour(0).withMinute(0).withSecond(0);
        
        List<UserActivity> activities = userActivityRepository.findByTimestampBetween(startOfDay, now);
        
        return activities.stream()
                .collect(Collectors.groupingBy(
                        activity -> activity.getTimestamp().getHour() + "h",
                        Collectors.counting()
                ));
    }
    
    public Map<String, Long> getDeviceUsageDistribution() {
        List<UserActivity> activities = userActivityRepository.findAll();
        return activities.stream()
                .collect(Collectors.groupingBy(
                        UserActivity::getDeviceType,
                        Collectors.counting()
                ));
    }
    
    public Map<String, Long> getBrowserUsageDistribution() {
        List<UserActivity> activities = userActivityRepository.findAll();
        return activities.stream()
                .collect(Collectors.groupingBy(
                        UserActivity::getBrowser,
                        Collectors.counting()
                ));
    }
    
    public Map<String, Long> getComplianceViolationsByDepartment() {
        List<UserActivity> violations = userActivityRepository.findByComplianceStatus("VIOLATION");
        return violations.stream()
                .collect(Collectors.groupingBy(
                        UserActivity::getDepartment,
                        Collectors.counting()
                ));
    }
    
    public Map<String, Long> getAnomaliesByUser() {
        List<UserActivity> anomalies = userActivityRepository.findByAnomalyScoreGreaterThan("0.7");
        return anomalies.stream()
                .collect(Collectors.groupingBy(
                        UserActivity::getUsername,
                        Collectors.counting()
                ));
    }
    
    public Map<String, Double> getAverageResponseTimeByHour() {
        OffsetDateTime now = OffsetDateTime.now();
        OffsetDateTime startOfDay = now.withHour(0).withMinute(0).withSecond(0);
        
        List<UserActivity> activities = userActivityRepository.findByTimestampBetween(startOfDay, now);
        
        return activities.stream()
                .collect(Collectors.groupingBy(
                        activity -> activity.getTimestamp().getHour() + "h",
                        Collectors.averagingDouble(activity -> Double.parseDouble(activity.getResponseTime()))
                ));
    }
}
