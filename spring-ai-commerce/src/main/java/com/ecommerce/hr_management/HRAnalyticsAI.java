package com.ecommerce.hr_management;

import com.ecommerce.verification.monitoring.employee.Employee;
import com.ecommerce.verification.monitoring.analytics.AnalyticsLog;
import lombok.Data;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class HRAnalyticsAI {
    
    private final Map<String, EmployeePerformance> employeePerformanceCache = new ConcurrentHashMap<>();
    private final Map<String, DepartmentPerformance> departmentPerformanceCache = new ConcurrentHashMap<>();
    
    public Map<String, Object> analyzeEmployeePerformance(Employee employee) {
        EmployeePerformance performance = getEmployeePerformance(employee);
        
        return Map.of(
            "performanceScore", performance.getPerformanceScore(),
            "engagementScore", performance.getEngagementScore(),
            "attendanceRate", performance.getAttendanceRate(),
            "productivity", performance.getProductivity(),
            "satisfaction", performance.getSatisfaction(),
            "turnoverRisk", calculateTurnoverRisk(performance),
            "recommendations", generateRecommendations(performance)
        );
    }
    
    public Map<String, Object> getOverallEmployeeAnalytics() {
        Map<String, Object> analytics = new HashMap<>();
        
        // Overall performance metrics
        analytics.put("overallPerformance", calculateOverallPerformance());
        
        // Department-wise metrics
        analytics.put("departmentMetrics", getDepartmentMetrics());
        
        // Risk analysis
        analytics.put("riskAnalysis", analyzeRisk());
        
        // Trend analysis
        analytics.put("trends", analyzeTrends());
        
        return analytics;
    }
    
    private EmployeePerformance getEmployeePerformance(Employee employee) {
        return employeePerformanceCache.computeIfAbsent(employee.getId(), id -> {
            EmployeePerformance performance = new EmployeePerformance();
            performance.setEmployeeId(employee.getId());
            performance.setPerformanceScore(calculatePerformanceScore(employee));
            performance.setEngagementScore(calculateEngagementScore(employee));
            performance.setAttendanceRate(calculateAttendanceRate(employee));
            performance.setProductivity(calculateProductivity(employee));
            performance.setSatisfaction(calculateSatisfaction(employee));
            return performance;
        });
    }
    
    private double calculatePerformanceScore(Employee employee) {
        // Calculate based on various factors
        return employee.getPerformanceScore() * 0.4 +
               employee.getAttendanceRate() * 0.3 +
               employee.getEngagementScore() * 0.3;
    }
    
    private double calculateEngagementScore(Employee employee) {
        // Calculate engagement based on activity and participation
        return (employee.getActivityLevel() + employee.getParticipationRate()) / 2.0;
    }
    
    private double calculateAttendanceRate(Employee employee) {
        // Calculate attendance rate
        return employee.getAttendanceRate();
    }
    
    private double calculateProductivity(Employee employee) {
        // Calculate productivity based on performance and engagement
        return employee.getPerformanceScore() * 0.7 + employee.getEngagementScore() * 0.3;
    }
    
    private double calculateSatisfaction(Employee employee) {
        // Calculate satisfaction based on feedback and engagement
        return employee.getFeedbackScore() * 0.6 + employee.getEngagementScore() * 0.4;
    }
    
    private double calculateTurnoverRisk(EmployeePerformance performance) {
        // Calculate turnover risk based on various factors
        return 1.0 - (performance.getPerformanceScore() * 0.4 +
                      performance.getEngagementScore() * 0.3 +
                      performance.getSatisfaction() * 0.3);
    }
    
    private List<String> generateRecommendations(EmployeePerformance performance) {
        List<String> recommendations = new ArrayList<>();
        
        if (performance.getPerformanceScore() < 70) {
            recommendations.add("Need to improve performance metrics");
        }
        
        if (performance.getEngagementScore() < 75) {
            recommendations.add("Need to increase employee engagement");
        }
        
        if (performance.getSatisfaction() < 80) {
            recommendations.add("Need to improve employee satisfaction");
        }
        
        return recommendations;
    }
    
    private double calculateOverallPerformance() {
        return employeePerformanceCache.values().stream()
            .mapToDouble(EmployeePerformance::getPerformanceScore)
            .average()
            .orElse(0.0);
    }
    
    private Map<String, Object> getDepartmentMetrics() {
        return departmentPerformanceCache.entrySet().stream()
            .collect(Collectors.toMap(
                Map.Entry::getKey,
                entry -> Map.of(
                    "performanceScore", entry.getValue().getPerformanceScore(),
                    "employeeCount", entry.getValue().getEmployeeCount(),
                    "turnoverRate", entry.getValue().getTurnoverRate(),
                    "satisfaction", entry.getValue().getSatisfaction()
                )
            ));
    }
    
    private Map<String, Object> analyzeRisk() {
        return Map.of(
            "highTurnoverRisk", getHighTurnoverRiskEmployees(),
            "lowPerformance", getLowPerformanceEmployees(),
            "engagementIssues", getEngagementIssues()
        );
    }
    
    private List<String> getHighTurnoverRiskEmployees() {
        return employeePerformanceCache.values().stream()
            .filter(p -> calculateTurnoverRisk(p) > 0.7)
            .map(EmployeePerformance::getEmployeeId)
            .collect(Collectors.toList());
    }
    
    private List<String> getLowPerformanceEmployees() {
        return employeePerformanceCache.values().stream()
            .filter(p -> p.getPerformanceScore() < 60)
            .map(EmployeePerformance::getEmployeeId)
            .collect(Collectors.toList());
    }
    
    private List<String> getEngagementIssues() {
        return employeePerformanceCache.values().stream()
            .filter(p -> p.getEngagementScore() < 65)
            .map(EmployeePerformance::getEmployeeId)
            .collect(Collectors.toList());
    }
    
    private Map<String, Object> analyzeTrends() {
        return Map.of(
            "performanceTrend", getPerformanceTrend(),
            "engagementTrend", getEngagementTrend(),
            "satisfactionTrend", getSatisfactionTrend()
        );
    }
    
    private Map<String, Object> getPerformanceTrend() {
        return Map.of(
            "current", calculateOverallPerformance(),
            "previous", getPreviousPerformance(),
            "trend", calculatePerformanceTrend()
        );
    }
    
    private double getPreviousPerformance() {
        // Get previous period performance
        return employeePerformanceCache.values().stream()
            .mapToDouble(p -> p.getPreviousPerformanceScore())
            .average()
            .orElse(0.0);
    }
    
    private String calculatePerformanceTrend() {
        double current = calculateOverallPerformance();
        double previous = getPreviousPerformance();
        
        if (current > previous) {
            return "UP";
        } else if (current < previous) {
            return "DOWN";
        } else {
            return "STABLE";
        }
    }
    
    @Data
    public static class EmployeePerformance {
        private String employeeId;
        private double performanceScore;
        private double engagementScore;
        private double attendanceRate;
        private double productivity;
        private double satisfaction;
        private double previousPerformanceScore;
        private Instant lastUpdated;
    }
    
    @Data
    public static class DepartmentPerformance {
        private String departmentId;
        private double performanceScore;
        private int employeeCount;
        private double turnoverRate;
        private double satisfaction;
        private Instant lastUpdated;
    }
}
