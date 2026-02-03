package com.ecommerce.verification.monitoring.audit;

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
public class MonitoringAuditVerificationService {
    
    @Autowired
    private MonitoringProperties properties;
    
    private final Map<String, Employee> employeesAudit = new ConcurrentHashMap<>();
    private final Map<String, Department> departmentsAudit = new ConcurrentHashMap<>();
    
    private final Map<String, List<AuditLog>> employeeAuditLogs = new ConcurrentHashMap<>();
    private final Map<String, List<AuditLog>> departmentAuditLogs = new ConcurrentHashMap<>();
    
    public boolean verifyEmployeeAudit(Employee employee) {
        if (employee == null) {
            throw new IllegalArgumentException("Employee cannot be null");
        }
        
        // Basic validation
        validateEmployeeAuditType(employee);
        validateEmployeeAuditSubtype(employee);
        validateEmployeeAuditValue(employee);
        validateEmployeeAuditTimestamp(employee);
        validateEmployeeAuditTags(employee);
        
        // Audit checks
        if (!checkEmployeeAuditTrail(employee)) {
            return false;
        }
        
        if (!checkEmployeeAuditPermissions(employee)) {
            return false;
        }
        
        if (!checkEmployeeAuditAccess(employee)) {
            return false;
        }
        
        if (!checkEmployeeAuditActivity(employee)) {
            return false;
        }
        
        // Store in audit
        String employeeKey = generateEmployeeKey(employee);
        employeesAudit.put(employeeKey, employee);
        
        // Create audit log
        AuditLog auditLog = createEmployeeAuditLog(employee);
        employeeAuditLogs.computeIfAbsent(employeeKey, k -> new ArrayList<>())
            .add(auditLog);
        
        return true;
    }
    
    public boolean verifyDepartmentAudit(Department department) {
        if (department == null) {
            throw new IllegalArgumentException("Department cannot be null");
        }
        
        // Basic validation
        validateDepartmentAuditType(department);
        validateDepartmentAuditSubtype(department);
        validateDepartmentAuditValue(department);
        validateDepartmentAuditTimestamp(department);
        validateDepartmentAuditTags(department);
        
        // Audit checks
        if (!checkDepartmentAuditTrail(department)) {
            return false;
        }
        
        if (!checkDepartmentAuditPermissions(department)) {
            return false;
        }
        
        if (!checkDepartmentAuditAccess(department)) {
            return false;
        }
        
        if (!checkDepartmentAuditActivity(department)) {
            return false;
        }
        
        // Store in audit
        String departmentKey = generateDepartmentKey(department);
        departmentsAudit.put(departmentKey, department);
        
        // Create audit log
        AuditLog auditLog = createDepartmentAuditLog(department);
        departmentAuditLogs.computeIfAbsent(departmentKey, k -> new ArrayList<>())
            .add(auditLog);
        
        return true;
    }
    
    private boolean checkEmployeeAuditTrail(Employee employee) {
        String employeeKey = generateEmployeeKey(employee);
        List<AuditLog> auditLogs = employeeAuditLogs.getOrDefault(employeeKey, new ArrayList<>());
        
        // Check audit trail completeness
        if (auditLogs.isEmpty()) {
            return false;
        }
        
        // Check audit trail consistency
        AuditLog latestLog = auditLogs.stream()
            .max(Comparator.comparing(AuditLog::getTimestamp))
            .orElse(null);
        
        if (latestLog == null || 
            !latestLog.getEmployeeId().equals(employee.getId()) ||
            !latestLog.getCompanyId().equals(employee.getCompanyId())) {
            return false;
        }
        
        return true;
    }
    
    private boolean checkDepartmentAuditTrail(Department department) {
        String departmentKey = generateDepartmentKey(department);
        List<AuditLog> auditLogs = departmentAuditLogs.getOrDefault(departmentKey, new ArrayList<>());
        
        // Check audit trail completeness
        if (auditLogs.isEmpty()) {
            return false;
        }
        
        // Check audit trail consistency
        AuditLog latestLog = auditLogs.stream()
            .max(Comparator.comparing(AuditLog::getTimestamp))
            .orElse(null);
        
        if (latestLog == null || 
            !latestLog.getDepartmentId().equals(department.getId()) ||
            !latestLog.getCompanyId().equals(department.getCompanyId())) {
            return false;
        }
        
        return true;
    }
    
    private boolean checkEmployeeAuditPermissions(Employee employee) {
        // Check permission consistency
        if (employee.getPermissions() == null || employee.getPermissions().isEmpty()) {
            return false;
        }
        
        // Check role-based permissions
        if (employee.getRoles() != null) {
            for (String role : employee.getRoles()) {
                if (!properties.getAudit().getRolePermissions().containsKey(role)) {
                    return false;
                }
                
                Set<String> requiredPermissions = 
                    properties.getAudit().getRolePermissions().get(role);
                
                if (requiredPermissions.stream()
                    .noneMatch(employee.getPermissions()::contains)) {
                    return false;
                }
            }
        }
        
        return true;
    }
    
    private boolean checkDepartmentAuditPermissions(Department department) {
        // Check department permissions
        if (department.getPermissions() == null || department.getPermissions().isEmpty()) {
            return false;
        }
        
        // Check role-based permissions
        if (department.getRoles() != null) {
            for (String role : department.getRoles()) {
                if (!properties.getAudit().getRolePermissions().containsKey(role)) {
                    return false;
                }
                
                Set<String> requiredPermissions = 
                    properties.getAudit().getRolePermissions().get(role);
                
                if (requiredPermissions.stream()
                    .noneMatch(department.getPermissions()::contains)) {
                    return false;
                }
            }
        }
        
        return true;
    }
    
    private boolean checkEmployeeAuditAccess(Employee employee) {
        // Check access control
        if (employee.getAccessLevel() == null || 
            !properties.getAudit().getAccessLevels().contains(employee.getAccessLevel())) {
            return false;
        }
        
        // Check department access
        if (employee.getDepartment() != null && 
            !properties.getAudit().getDepartmentAccess().contains(employee.getDepartment().getId())) {
            return false;
        }
        
        return true;
    }
    
    private boolean checkDepartmentAuditAccess(Department department) {
        // Check department access control
        if (department.getAccessLevel() == null || 
            !properties.getAudit().getAccessLevels().contains(department.getAccessLevel())) {
            return false;
        }
        
        // Check parent department access
        if (department.getParentDepartmentId() != null && 
            !properties.getAudit().getDepartmentAccess().contains(department.getParentDepartmentId())) {
            return false;
        }
        
        return true;
    }
    
    private boolean checkEmployeeAuditActivity(Employee employee) {
        // Check activity patterns
        Instant now = Instant.now();
        Instant lastActivity = now.minusSeconds(properties.getAudit().getActivityWindow());
        
        String employeeKey = generateEmployeeKey(employee);
        List<AuditLog> auditLogs = employeeAuditLogs.getOrDefault(employeeKey, new ArrayList<>());
        
        // Check recent activity
        long recentActivityCount = auditLogs.stream()
            .filter(log -> log.getTimestamp().isAfter(lastActivity))
            .count();
        
        if (recentActivityCount < properties.getAudit().getMinActivityCount()) {
            return false;
        }
        
        return true;
    }
    
    private boolean checkDepartmentAuditActivity(Department department) {
        // Check department activity
        Instant now = Instant.now();
        Instant lastActivity = now.minusSeconds(properties.getAudit().getActivityWindow());
        
        String departmentKey = generateDepartmentKey(department);
        List<AuditLog> auditLogs = departmentAuditLogs.getOrDefault(departmentKey, new ArrayList<>());
        
        // Check recent activity
        long recentActivityCount = auditLogs.stream()
            .filter(log -> log.getTimestamp().isAfter(lastActivity))
            .count();
        
        if (recentActivityCount < properties.getAudit().getMinActivityCount()) {
            return false;
        }
        
        return true;
    }
    
    private AuditLog createEmployeeAuditLog(Employee employee) {
        return AuditLog.builder()
            .type("EMPLOYEE")
            .subtype("AUDIT")
            .employeeId(employee.getId())
            .companyId(employee.getCompanyId())
            .departmentId(employee.getDepartmentId())
            .action("VERIFY")
            .status("SUCCESS")
            .timestamp(Instant.now())
            .details(Map.of(
                "firstName", employee.getFirstName(),
                "lastName", employee.getLastName(),
                "position", employee.getPosition(),
                "email", employee.getEmail()
            ))
            .build();
    }
    
    private AuditLog createDepartmentAuditLog(Department department) {
        return AuditLog.builder()
            .type("DEPARTMENT")
            .subtype("AUDIT")
            .departmentId(department.getId())
            .companyId(department.getCompanyId())
            .action("VERIFY")
            .status("SUCCESS")
            .timestamp(Instant.now())
            .details(Map.of(
                "name", department.getName(),
                "managerId", department.getManagerId(),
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
    
    public Map<String, Object> getAuditMetrics() {
        return Map.of(
            "employeeAuditCount", employeeAuditLogs.size(),
            "departmentAuditCount", departmentAuditLogs.size(),
            "recentEmployeeActivity", getRecentEmployeeActivity(),
            "recentDepartmentActivity", getRecentDepartmentActivity()
        );
    }
    
    private Map<String, Long> getRecentEmployeeActivity() {
        Instant now = Instant.now();
        Instant lastActivity = now.minusSeconds(properties.getAudit().getActivityWindow());
        
        return employeeAuditLogs.entrySet().stream()
            .collect(Collectors.toMap(
                entry -> entry.getKey(),
                entry -> entry.getValue().stream()
                    .filter(log -> log.getTimestamp().isAfter(lastActivity))
                    .count()
            ));
    }
    
    private Map<String, Long> getRecentDepartmentActivity() {
        Instant now = Instant.now();
        Instant lastActivity = now.minusSeconds(properties.getAudit().getActivityWindow());
        
        return departmentAuditLogs.entrySet().stream()
            .collect(Collectors.toMap(
                entry -> entry.getKey(),
                entry -> entry.getValue().stream()
                    .filter(log -> log.getTimestamp().isAfter(lastActivity))
                    .count()
            ));
    }
    
    public void clearAudit() {
        employeesAudit.clear();
        departmentsAudit.clear();
        employeeAuditLogs.clear();
        departmentAuditLogs.clear();
    }
    
    public void cleanupOldAudit() {
        Instant now = Instant.now();
        
        employeesAudit.entrySet().removeIf(entry -> 
            entry.getValue().getLastUpdated().isBefore(now.minusSeconds(properties.getMaxRetention())));
        
        departmentsAudit.entrySet().removeIf(entry -> 
            entry.getValue().getUpdatedAt().isBefore(now.minusSeconds(properties.getMaxRetention())));
        
        employeeAuditLogs.entrySet().removeIf(entry -> {
            List<AuditLog> logs = entry.getValue();
            return logs.isEmpty() || 
                logs.stream()
                    .map(AuditLog::getTimestamp)
                    .max(Comparator.naturalOrder())
                    .orElse(Instant.MIN)
                    .isBefore(now.minusSeconds(properties.getMaxRetention()));
        });
        
        departmentAuditLogs.entrySet().removeIf(entry -> {
            List<AuditLog> logs = entry.getValue();
            return logs.isEmpty() || 
                logs.stream()
                    .map(AuditLog::getTimestamp)
                    .max(Comparator.naturalOrder())
                    .orElse(Instant.MIN)
                    .isBefore(now.minusSeconds(properties.getMaxRetention()));
        });
    }
}
