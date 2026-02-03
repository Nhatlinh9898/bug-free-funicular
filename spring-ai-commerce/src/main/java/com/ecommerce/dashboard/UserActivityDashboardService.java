package com.ecommerce.dashboard;

import com.ecommerce.model.UserActivity;
import com.ecommerce.repository.UserActivityRepository;
import com.ecommerce.service.AnomalyDetectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class UserActivityDashboardService {
    
    @Autowired
    private UserActivityRepository userActivityRepository;
    
    @Autowired
    private AnomalyDetectionService anomalyDetectionService;
    
    public Map<String, Object> getDashboardData() {
        Map<String, Object> dashboard = new HashMap<>();
        
        // Get current time
        OffsetDateTime now = OffsetDateTime.now();
        
        // Add summary statistics
        dashboard.putAll(getSummaryStatistics());
        
        // Add activity trends
        dashboard.putAll(getActivityTrends(now));
        
        // Add user statistics
        dashboard.putAll(getUserStatistics(now));
        
        // Add device statistics
        dashboard.putAll(getDeviceStatistics(now));
        
        // Add compliance statistics
        dashboard.putAll(getComplianceStatistics(now));
        
        // Add anomaly statistics
        dashboard.putAll(getAnomalyStatistics(now));
        
        return dashboard;
    }
    
    private Map<String, Object> getSummaryStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        // Total activities
        long totalActivities = userActivityRepository.count();
        stats.put("totalActivities", totalActivities);
        
        // Active users
        long activeUsers = userActivityRepository.findAll().stream()
                .map(UserActivity::getUserId)
                .distinct()
                .count();
        stats.put("activeUsers", activeUsers);
        
        // Compliance rate
        double complianceRate = calculateComplianceRate();
        stats.put("complianceRate", complianceRate);
        
        return stats;
    }
    
    private Map<String, Object> getActivityTrends(OffsetDateTime now) {
        Map<String, Object> trends = new HashMap<>();
        
        // Hourly activity
        List<Map<String, Object>> hourlyTrend = getHourlyActivityTrend(now);
        trends.put("hourlyTrend", hourlyTrend);
        
        // Daily activity
        List<Map<String, Object>> dailyTrend = getDailyActivityTrend(now);
        trends.put("dailyTrend", dailyTrend);
        
        // Weekly activity
        List<Map<String, Object>> weeklyTrend = getWeeklyActivityTrend(now);
        trends.put("weeklyTrend", weeklyTrend);
        
        return trends;
    }
    
    private Map<String, Object> getUserStatistics(OffsetDateTime now) {
        Map<String, Object> stats = new HashMap<>();
        
        // Top users by activity
        List<Map<String, Object>> topUsers = getTopUsers(now);
        stats.put("topUsers", topUsers);
        
        // User activity distribution
        Map<String, Long> userDistribution = getUserActivityDistribution(now);
        stats.put("userDistribution", userDistribution);
        
        // User compliance
        Map<String, Double> userCompliance = getUserCompliance(now);
        stats.put("userCompliance", userCompliance);
        
        return stats;
    }
    
    private Map<String, Object> getDeviceStatistics(OffsetDateTime now) {
        Map<String, Object> stats = new HashMap<>();
        
        // Device distribution
        Map<String, Long> deviceDist = getDeviceDistribution(now);
        stats.put("deviceDistribution", deviceDist);
        
        // Browser distribution
        Map<String, Long> browserDist = getBrowserDistribution(now);
        stats.put("browserDistribution", browserDist);
        
        // OS distribution
        Map<String, Long> osDist = getOSDistribution(now);
        stats.put("osDistribution", osDist);
        
        return stats;
    }
    
    private Map<String, Object> getComplianceStatistics(OffsetDateTime now) {
        Map<String, Object> stats = new HashMap<>();
        
        // Compliance by department
        Map<String, Double> deptCompliance = getComplianceByDepartment(now);
        stats.put("deptCompliance", deptCompliance);
        
        // Compliance by role
        Map<String, Double> roleCompliance = getComplianceByRole(now);
        stats.put("roleCompliance", roleCompliance);
        
        // Recent violations
        List<Map<String, Object>> recentViolations = getRecentViolations(now);
        stats.put("recentViolations", recentViolations);
        
        return stats;
    }
    
    private Map<String, Object> getAnomalyStatistics(OffsetDateTime now) {
        Map<String, Object> stats = new HashMap<>();
        
        // Recent anomalies
        List<Map<String, Object>> recentAnomalies = getRecentAnomalies(now);
        stats.put("recentAnomalies", recentAnomalies);
        
        // Anomaly distribution
        Map<String, Long> anomalyDist = getAnomalyDistribution(now);
        stats.put("anomalyDistribution", anomalyDist);
        
        // Threat level distribution
        Map<String, Long> threatDist = getThreatLevelDistribution(now);
        stats.put("threatDistribution", threatDist);
        
        return stats;
    }
    
    private double calculateComplianceRate() {
        long totalActivities = userActivityRepository.count();
        long violations = userActivityRepository.findByComplianceStatus("VIOLATION").size();
        return (totalActivities - violations) / (double) totalActivities * 100;
    }
    
    private List<Map<String, Object>> getHourlyActivityTrend(OffsetDateTime now) {
        return userActivityRepository.findAll().stream()
                .collect(Collectors.groupingBy(
                        activity -> activity.getTimestamp().getHour() + "h",
                        Collectors.counting()
                ))
                .entrySet()
                .stream()
                .map(entry -> {
                    Map<String, Object> trend = new HashMap<>();
                    trend.put("hour", entry.getKey());
                    trend.put("count", entry.getValue());
                    return trend;
                })
                .collect(Collectors.toList());
    }
    
    private List<Map<String, Object>> getDailyActivityTrend(OffsetDateTime now) {
        OffsetDateTime weekAgo = now.minus(7, ChronoUnit.DAYS);
        List<UserActivity> activities = userActivityRepository.findByTimestampBetween(weekAgo, now);
        
        return activities.stream()
                .collect(Collectors.groupingBy(
                        activity -> activity.getTimestamp().getDayOfWeek().toString(),
                        Collectors.counting()
                ))
                .entrySet()
                .stream()
                .map(entry -> {
                    Map<String, Object> trend = new HashMap<>();
                    trend.put("day", entry.getKey());
                    trend.put("count", entry.getValue());
                    return trend;
                })
                .collect(Collectors.toList());
    }
    
    private List<Map<String, Object>> getWeeklyActivityTrend(OffsetDateTime now) {
        OffsetDateTime monthAgo = now.minus(30, ChronoUnit.DAYS);
        List<UserActivity> activities = userActivityRepository.findByTimestampBetween(monthAgo, now);
        
        return activities.stream()
                .collect(Collectors.groupingBy(
                        activity -> activity.getTimestamp().getWeekOfWeekBasedYear(),
                        Collectors.counting()
                ))
                .entrySet()
                .stream()
                .map(entry -> {
                    Map<String, Object> trend = new HashMap<>();
                    trend.put("week", entry.getKey());
                    trend.put("count", entry.getValue());
                    return trend;
                })
                .collect(Collectors.toList());
    }
    
    private List<Map<String, Object>> getTopUsers(OffsetDateTime now) {
        OffsetDateTime weekAgo = now.minus(7, ChronoUnit.DAYS);
        List<UserActivity> activities = userActivityRepository.findByTimestampBetween(weekAgo, now);
        
        return activities.stream()
                .collect(Collectors.groupingBy(
                        UserActivity::getUsername,
                        Collectors.counting()
                ))
                .entrySet()
                .stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(10)
                .map(entry -> {
                    Map<String, Object> user = new HashMap<>();
                    user.put("username", entry.getKey());
                    user.put("activityCount", entry.getValue());
                    return user;
                })
                .collect(Collectors.toList());
    }
    
    private Map<String, Long> getUserActivityDistribution(OffsetDateTime now) {
        OffsetDateTime weekAgo = now.minus(7, ChronoUnit.DAYS);
        List<UserActivity> activities = userActivityRepository.findByTimestampBetween(weekAgo, now);
        
        return activities.stream()
                .collect(Collectors.groupingBy(
                        UserActivity::getUsername,
                        Collectors.counting()
                ));
    }
    
    private Map<String, Double> getUserCompliance(OffsetDateTime now) {
        OffsetDateTime weekAgo = now.minus(7, ChronoUnit.DAYS);
        List<UserActivity> activities = userActivityRepository.findByTimestampBetween(weekAgo, now);
        
        return activities.stream()
                .collect(Collectors.groupingBy(
                        UserActivity::getUsername,
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                list -> {
                                    long total = list.size();
                                    long violations = (long) list.stream()
                                            .filter(activity -> "VIOLATION".equals(activity.getComplianceStatus()))
                                            .count();
                                    return (total - violations) / (double) total * 100;
                                }
                        )
                ));
    }
    
    private Map<String, Long> getDeviceDistribution(OffsetDateTime now) {
        OffsetDateTime weekAgo = now.minus(7, ChronoUnit.DAYS);
        List<UserActivity> activities = userActivityRepository.findByTimestampBetween(weekAgo, now);
        
        return activities.stream()
                .collect(Collectors.groupingBy(
                        UserActivity::getDeviceType,
                        Collectors.counting()
                ));
    }
    
    private Map<String, Long> getBrowserDistribution(OffsetDateTime now) {
        OffsetDateTime weekAgo = now.minus(7, ChronoUnit.DAYS);
        List<UserActivity> activities = userActivityRepository.findByTimestampBetween(weekAgo, now);
        
        return activities.stream()
                .collect(Collectors.groupingBy(
                        UserActivity::getBrowser,
                        Collectors.counting()
                ));
    }
    
    private Map<String, Long> getOSDistribution(OffsetDateTime now) {
        OffsetDateTime weekAgo = now.minus(7, ChronoUnit.DAYS);
        List<UserActivity> activities = userActivityRepository.findByTimestampBetween(weekAgo, now);
        
        return activities.stream()
                .collect(Collectors.groupingBy(
                        UserActivity::getOs,
                        Collectors.counting()
                ));
    }
    
    private Map<String, Double> getComplianceByDepartment(OffsetDateTime now) {
        OffsetDateTime weekAgo = now.minus(7, ChronoUnit.DAYS);
        List<UserActivity> activities = userActivityRepository.findByTimestampBetween(weekAgo, now);
        
        return activities.stream()
                .collect(Collectors.groupingBy(
                        UserActivity::getDepartment,
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                list -> {
                                    long total = list.size();
                                    long violations = (long) list.stream()
                                            .filter(activity -> "VIOLATION".equals(activity.getComplianceStatus()))
                                            .count();
                                    return (total - violations) / (double) total * 100;
                                }
                        )
                ));
    }
    
    private Map<String, Double> getComplianceByRole(OffsetDateTime now) {
        OffsetDateTime weekAgo = now.minus(7, ChronoUnit.DAYS);
        List<UserActivity> activities = userActivityRepository.findByTimestampBetween(weekAgo, now);
        
        return activities.stream()
                .collect(Collectors.groupingBy(
                        UserActivity::getRole,
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                list -> {
                                    long total = list.size();
                                    long violations = (long) list.stream()
                                            .filter(activity -> "VIOLATION".equals(activity.getComplianceStatus()))
                                            .count();
                                    return (total - violations) / (double) total * 100;
                                }
                        )
                ));
    }
    
    private List<Map<String, Object>> getRecentViolations(OffsetDateTime now) {
        OffsetDateTime dayAgo = now.minus(1, ChronoUnit.DAYS);
        List<UserActivity> violations = userActivityRepository.findByComplianceStatus("VIOLATION");
        
        return violations.stream()
                .filter(activity -> activity.getTimestamp().isAfter(dayAgo))
                .map(activity -> {
                    Map<String, Object> violation = new HashMap<>();
                    violation.put("username", activity.getUsername());
                    violation.put("action", activity.getAction());
                    violation.put("resource", activity.getResourceType());
                    violation.put("timestamp", activity.getTimestamp());
                    violation.put("details", activity.getDetails());
                    return violation;
                })
                .collect(Collectors.toList());
    }
    
    private List<Map<String, Object>> getRecentAnomalies(OffsetDateTime now) {
        OffsetDateTime dayAgo = now.minus(1, ChronoUnit.DAYS);
        List<UserActivity> activities = userActivityRepository.findAll();
        
        return activities.stream()
                .filter(activity -> activity.getTimestamp().isAfter(dayAgo))
                .map(activity -> {
                    Map<String, Object> anomaly = new HashMap<>();
                    anomaly.put("username", activity.getUsername());
                    anomaly.put("action", activity.getAction());
                    anomaly.put("resource", activity.getResourceType());
                    anomaly.put("timestamp", activity.getTimestamp());
                    anomaly.put("anomalyScore", activity.getAnomalyScore());
                    anomaly.put("threatLevel", activity.getThreatLevel());
                    return anomaly;
                })
                .collect(Collectors.toList());
    }
    
    private Map<String, Long> getAnomalyDistribution(OffsetDateTime now) {
        OffsetDateTime weekAgo = now.minus(7, ChronoUnit.DAYS);
        List<UserActivity> activities = userActivityRepository.findAll();
        
        return activities.stream()
                .filter(activity -> activity.getAnomalyScore() != null && Double.parseDouble(activity.getAnomalyScore()) > 0.5)
                .collect(Collectors.groupingBy(
                        activity -> activity.getTimestamp().getDayOfWeek().toString(),
                        Collectors.counting()
                ));
    }
    
    private Map<String, Long> getThreatLevelDistribution(OffsetDateTime now) {
        OffsetDateTime weekAgo = now.minus(7, ChronoUnit.DAYS);
        List<UserActivity> activities = userActivityRepository.findAll();
        
        return activities.stream()
                .filter(activity -> activity.getThreatLevel() != null)
                .collect(Collectors.groupingBy(
                        UserActivity::getThreatLevel,
                        Collectors.counting()
                ));
    }
}
