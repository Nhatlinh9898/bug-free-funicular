package com.ecommerce.verification.monitoring.analytics;

import com.ecommerce.verification.monitoring.employee.Employee;
import com.ecommerce.verification.monitoring.employee.Department;
import com.ecommerce.logistics.monitoring.config.MonitoringProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
@Validated
public class MonitoringAnalyticsVerificationService {
    
    @Autowired
    private MonitoringProperties properties;
    
    private final Map<String, Employee> employeesCache = new ConcurrentHashMap<>();
    private final Map<String, Department> departmentsCache = new ConcurrentHashMap<>();
    
    private final Map<String, List<AnalyticsLog>> employeeAnalyticsLogs = new ConcurrentHashMap<>();
    private final Map<String, List<AnalyticsLog>> departmentAnalyticsLogs = new ConcurrentHashMap<>();
    
    public boolean verifyEmployeeAnalytics(Employee employee) {
        if (employee == null) {
            throw new IllegalArgumentException("Employee cannot be null");
        }
        
        // Basic validation
        validateEmployeeAnalyticsType(employee);
        validateEmployeeAnalyticsSubtype(employee);
        validateEmployeeAnalyticsValue(employee);
        validateEmployeeAnalyticsTimestamp(employee);
        validateEmployeeAnalyticsTags(employee);
        
        // Analytics checks
        if (!checkEmployeeAnalyticsPatterns(employee)) {
            return false;
        }
        
        if (!checkEmployeeAnalyticsMetrics(employee)) {
            return false;
        }
        
        if (!checkEmployeeAnalyticsTrends(employee)) {
            return false;
        }
        
        if (!checkEmployeeAnalyticsPerformance(employee)) {
            return false;
        }
        
        // Store in analytics
        String employeeKey = generateEmployeeKey(employee);
        employeesCache.put(employeeKey, employee);
        
        // Create analytics log
        AnalyticsLog analyticsLog = createEmployeeAnalyticsLog(employee);
        employeeAnalyticsLogs.computeIfAbsent(employeeKey, k -> new ArrayList<>())
            .add(analyticsLog);
        
        return true;
    }
    
    public boolean verifyDepartmentAnalytics(Department department) {
        if (department == null) {
            throw new IllegalArgumentException("Department cannot be null");
        }
        
        // Basic validation
        validateDepartmentAnalyticsType(department);
        validateDepartmentAnalyticsSubtype(department);
        validateDepartmentAnalyticsValue(department);
        validateDepartmentAnalyticsTimestamp(department);
        validateDepartmentAnalyticsTags(department);
        
        // Analytics checks
        if (!checkDepartmentAnalyticsPatterns(department)) {
            return false;
        }
        
        if (!checkDepartmentAnalyticsMetrics(department)) {
            return false;
        }
        
        if (!checkDepartmentAnalyticsTrends(department)) {
            return false;
        }
        
        if (!checkDepartmentAnalyticsPerformance(department)) {
            return false;
        }
        
        // Store in analytics
        String departmentKey = generateDepartmentKey(department);
        departmentsCache.put(departmentKey, department);
        
        // Create analytics log
        AnalyticsLog analyticsLog = createDepartmentAnalyticsLog(department);
        departmentAnalyticsLogs.computeIfAbsent(departmentKey, k -> new ArrayList<>())
            .add(analyticsLog);
        
        return true;
    }
    
    private boolean checkEmployeeAnalyticsPatterns(Employee employee) {
        // Check activity patterns
        String employeeKey = generateEmployeeKey(employee);
        List<AnalyticsLog> analyticsLogs = employeeAnalyticsLogs.getOrDefault(employeeKey, new ArrayList<>());
        
        // Check login patterns
        long loginCount = analyticsLogs.stream()
            .filter(log -> log.getAction().equals("LOGIN"))
            .count();
            
        if (loginCount > properties.getAnalytics().getMaxLoginAttempts()) {
            return false;
        }
        
        // Check access patterns
        long accessCount = analyticsLogs.stream()
            .filter(log -> log.getAction().equals("ACCESS"))
            .count();
            
        if (accessCount < properties.getAnalytics().getMinAccessCount()) {
            return false;
        }
        
        return true;
    }
    
    private boolean checkDepartmentAnalyticsPatterns(Department department) {
        // Check department activity patterns
        String departmentKey = generateDepartmentKey(department);
        List<AnalyticsLog> analyticsLogs = departmentAnalyticsLogs.getOrDefault(departmentKey, new ArrayList<>());
        
        // Check employee activity
        long employeeCount = analyticsLogs.stream()
            .filter(log -> log.getAction().equals("EMPLOYEE_ACTIVITY"))
            .count();
            
        if (employeeCount < properties.getAnalytics().getMinEmployeeActivity()) {
            return false;
        }
        
        // Check budget activity
        long budgetCount = analyticsLogs.stream()
            .filter(log -> log.getAction().equals("BUDGET_UPDATE"))
            .count();
            
        if (budgetCount > properties.getAnalytics().getMaxBudgetUpdates()) {
            return false;
        }
        
        return true;
    }
    
    private boolean checkEmployeeAnalyticsMetrics(Employee employee) {
        // Check performance metrics
        if (employee.getPerformanceScore() < properties.getAnalytics().getMinPerformanceScore()) {
            return false;
        }
        
        if (employee.getAttendanceRate() < properties.getAnalytics().getMinAttendanceRate()) {
            return false;
        }
        
        // Check engagement metrics
        if (employee.getEngagementScore() < properties.getAnalytics().getMinEngagementScore()) {
            return false;
        }
        
        return true;
    }
    
    private boolean checkDepartmentAnalyticsMetrics(Department department) {
        // Check department metrics
        if (department.getBudgetUtilization() > properties.getAnalytics().getMaxBudgetUtilization()) {
            return false;
        }
        
        if (department.getEmployeeTurnoverRate() > properties.getAnalytics().getMaxTurnoverRate()) {
            return false;
        }
        
        // Check performance metrics
        double avgPerformance = department.getEmployeeIds().stream()
            .map(id -> employeesCache.get(id))
            .filter(Objects::nonNull)
            .mapToDouble(Employee::getPerformanceScore)
            .average()
            .orElse(0.0);
            
        if (avgPerformance < properties.getAnalytics().getMinDepartmentPerformance()) {
            return false;
        }
        
        return true;
    }
    
    private boolean checkEmployeeAnalyticsTrends(Employee employee) {
        // Check performance trends
        String employeeKey = generateEmployeeKey(employee);
        List<AnalyticsLog> analyticsLogs = employeeAnalyticsLogs.getOrDefault(employeeKey, new ArrayList<>());
        
        // Check performance improvement
        double currentPerformance = employee.getPerformanceScore();
        double previousPerformance = analyticsLogs.stream()
            .filter(log -> log.getAction().equals("PERFORMANCE_UPDATE"))
            .mapToDouble(log -> log.getDetails().get("performanceScore").toString())
            .max()
            .orElse(0.0);
            
        if (currentPerformance < previousPerformance) {
            return false;
        }
        
        return true;
    }
    
    private boolean checkDepartmentAnalyticsTrends(Department department) {
        // Check department trends
        String departmentKey = generateDepartmentKey(department);
        List<AnalyticsLog> analyticsLogs = departmentAnalyticsLogs.getOrDefault(departmentKey, new ArrayList<>());
        
        // Check budget trends
        double currentBudget = department.getDepartmentBudget();
        double previousBudget = analyticsLogs.stream()
            .filter(log -> log.getAction().equals("BUDGET_UPDATE"))
            .mapToDouble(log -> log.getDetails().get("budget").toString())
            .max()
            .orElse(0.0);
            
        if (currentBudget < previousBudget) {
            return false;
        }
        
        return true;
    }
    
    private boolean checkEmployeeAnalyticsPerformance(Employee employee) {
        // Check performance metrics
        if (employee.getPerformanceScore() < properties.getAnalytics().getMinPerformanceScore()) {
            return false;
        }
        
        if (employee.getAttendanceRate() < properties.getAnalytics().getMinAttendanceRate()) {
            return false;
        }
        
        // Check engagement metrics
        if (employee.getEngagementScore() < properties.getAnalytics().getMinEngagementScore()) {
            return false;
        }
        
        return true;
    }
    
    private boolean checkDepartmentAnalyticsPerformance(Department department) {
        // Check department performance
        if (department.getBudgetUtilization() > properties.getAnalytics().getMaxBudgetUtilization()) {
            return false;
        }
        
        if (department.getEmployeeTurnoverRate() > properties.getAnalytics().getMaxTurnoverRate()) {
            return false;
        }
        
        // Check performance metrics
        double avgPerformance = department.getEmployeeIds().stream()
            .map(id -> employeesCache.get(id))
            .filter(Objects::nonNull)
            .mapToDouble(Employee::getPerformanceScore)
            .average()
            .orElse(0.0);
            
        if (avgPerformance < properties.getAnalytics().getMinDepartmentPerformance()) {
            return false;
        }
        
        return true;
    }
    
    private AnalyticsLog createEmployeeAnalyticsLog(Employee employee) {
        return AnalyticsLog.builder()
            .type("EMPLOYEE")
            .subtype("ANALYTICS")
            .employeeId(employee.getId())
            .companyId(employee.getCompanyId())
            .departmentId(employee.getDepartmentId())
            .action("VERIFY")
            .status("SUCCESS")
            .timestamp(Instant.now())
            .details(Map.of(
                "performanceScore", employee.getPerformanceScore(),
                "attendanceRate", employee.getAttendanceRate(),
                "engagementScore", employee.getEngagementScore()
            ))
            .build();
    }
    
    private AnalyticsLog createDepartmentAnalyticsLog(Department department) {
        return AnalyticsLog.builder()
            .type("DEPARTMENT")
            .subtype("ANALYTICS")
            .departmentId(department.getId())
            .companyId(department.getCompanyId())
            .action("VERIFY")
            .status("SUCCESS")
            .timestamp(Instant.now())
            .details(Map.of(
                "budgetUtilization", department.getBudgetUtilization(),
                "turnoverRate", department.getEmployeeTurnoverRate(),
                "employeeCount", department.getEmployeeIds() != null ? department.getEmployeeIds().size() : 0
            ))
            .build();
    }
    
    private String generateEmployeeKey(Employee employee) {
        return String.format("%s:%s:%s", 
            employee.getCompanyId(), 
            employee.getDepartmentId(), 
            employee.getId());
    }
    
    private String generateDepartmentKey(Department department) {
        return String.format("%s:%s", 
            department.getCompanyId(), 
            department.getId());
    }
    
    public Map<String, Object> getAnalyticsMetrics() {
        return Map.of(
            "employeeAnalyticsChecks", employeeAnalyticsLogs.size(),
            "departmentAnalyticsChecks", departmentAnalyticsLogs.size(),
            "recentEmployeeAnalytics", getRecentEmployeeAnalytics(),
            "recentDepartmentAnalytics", getRecentDepartmentAnalytics(),
            "performanceMetrics", getPerformanceMetrics(),
            "engagementMetrics", getEngagementMetrics()
        );
    }
    
    private Map<String, Long> getRecentEmployeeAnalytics() {
        Instant now = Instant.now();
        Instant lastActivity = now.minusSeconds(properties.getAnalytics().getActivityWindow());
        
        return employeeAnalyticsLogs.entrySet().stream()
            .collect(Collectors.toMap(
                entry -> entry.getKey(),
                entry -> entry.getValue().stream()
                    .filter(log -> log.getTimestamp().isAfter(lastActivity))
                    .count()
            ));
    }
    
    private Map<String, Long> getRecentDepartmentAnalytics() {
        Instant now = Instant.now();
        Instant lastActivity = now.minusSeconds(properties.getAnalytics().getActivityWindow());
        
        return departmentAnalyticsLogs.entrySet().stream()
            .collect(Collectors.toMap(
                entry -> entry.getKey(),
                entry -> entry.getValue().stream()
                    .filter(log -> log.getTimestamp().isAfter(lastActivity))
                    .count()
            ));
    }
    
    private Map<String, Double> getPerformanceMetrics() {
        return employeesCache.values().stream()
            .collect(Collectors.toMap(
                Employee::getId,
                e -> Map.of(
                    "performanceScore", e.getPerformanceScore(),
                    "attendanceRate", e.getAttendanceRate(),
                    "engagementScore", e.getEngagementScore()
                )
            ));
    }
    
    private Map<String, Double> getEngagementMetrics() {
        return employeesCache.values().stream()
            .collect(Collectors.toMap(
                Employee::getId,
                e -> Map.of(
                    "engagementScore", e.getEngagementScore(),
                    "activityLevel", e.getActivityLevel(),
                    "participationRate", e.getParticipationRate()
                )
            ));
    }
    
    public void clearAnalytics() {
        employeesCache.clear();
        departmentsCache.clear();
        employeeAnalyticsLogs.clear();
        departmentAnalyticsLogs.clear();
    }
    
    public void cleanupOldAnalytics() {
        Instant now = Instant.now();
        
        employeesCache.entrySet().removeIf(entry -> 
            entry.getValue().getLastUpdated().isBefore(now.minusSeconds(properties.getMaxRetention())));
        
        departmentsCache.entrySet().removeIf(entry -> 
            entry.getValue().getUpdatedAt().isBefore(now.minusSeconds(properties.getMaxRetention())));
        
        employeeAnalyticsLogs.entrySet().removeIf(entry -> {
            List<AnalyticsLog> logs = entry.getValue();
            return logs.isEmpty() || 
                logs.stream()
                    .map(AnalyticsLog::getTimestamp)
                    .max(Comparator.naturalOrder())
                    .orElse(Instant.MIN)
                    .isBefore(now.minusSeconds(properties.getMaxRetention()));
        });
        
        departmentAnalyticsLogs.entrySet().removeIf(entry -> {
            List<AnalyticsLog> logs = entry.getValue();
            return logs.isEmpty() || 
                logs.stream()
                    .map(AnalyticsLog::getTimestamp)
                    .max(Comparator.naturalOrder())
                    .orElse(Instant.MIN)
                    .isBefore(now.minusSeconds(properties.getMaxRetention()));
        });
    }
}
