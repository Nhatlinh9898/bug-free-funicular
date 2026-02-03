package com.ecommerce.verification.monitoring.consistency;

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
public class MonitoringConsistencyVerificationService {
    
    @Autowired
    private MonitoringProperties properties;
    
    private final Map<String, Employee> employeesCache = new ConcurrentHashMap<>();
    private final Map<String, Department> departmentsCache = new ConcurrentHashMap<>();
    
    public boolean verifyEmployeeConsistency(Employee employee) {
        if (employee == null) {
            throw new IllegalArgumentException("Employee cannot be null");
        }
        
        // Basic validation
        validateEmployeeConsistencyType(employee);
        validateEmployeeConsistencySubtype(employee);
        validateEmployeeConsistencyValue(employee);
        validateEmployeeConsistencyTimestamp(employee);
        validateEmployeeConsistencyTags(employee);
        
        // Consistency checks
        if (!checkEmployeeDataConsistency(employee)) {
            return false;
        }
        
        if (!checkEmployeeRelationshipConsistency(employee)) {
            return false;
        }
        
        if (!checkEmployeeTemporalConsistency(employee)) {
            return false;
        }
        
        if (!checkEmployeeReferenceConsistency(employee)) {
            return false;
        }
        
        // Store in cache
        String employeeKey = generateEmployeeKey(employee);
        employeesCache.put(employeeKey, employee);
        
        return true;
    }
    
    public boolean verifyDepartmentConsistency(Department department) {
        if (department == null) {
            throw new IllegalArgumentException("Department cannot be null");
        }
        
        // Basic validation
        validateDepartmentConsistencyType(department);
        validateDepartmentConsistencySubtype(department);
        validateDepartmentConsistencyValue(department);
        validateDepartmentConsistencyTimestamp(department);
        validateDepartmentConsistencyTags(department);
        
        // Consistency checks
        if (!checkDepartmentDataConsistency(department)) {
            return false;
        }
        
        if (!checkDepartmentRelationshipConsistency(department)) {
            return false;
        }
        
        if (!checkDepartmentTemporalConsistency(department)) {
            return false;
        }
        
        if (!checkDepartmentReferenceConsistency(department)) {
            return false;
        }
        
        // Store in cache
        String departmentKey = generateDepartmentKey(department);
        departmentsCache.put(departmentKey, department);
        
        return true;
    }
    
    private boolean checkEmployeeDataConsistency(Employee employee) {
        // Check for null or empty required fields
        if (employee.getFirstName() == null || employee.getFirstName().trim().isEmpty()) {
            return false;
        }
        if (employee.getLastName() == null || employee.getLastName().trim().isEmpty()) {
            return false;
        }
        if (employee.getEmail() == null || employee.getEmail().trim().isEmpty()) {
            return false;
        }
        
        // Check email format
        if (!employee.getEmail().matches(properties.getConsistency().getEmailPattern())) {
            return false;
        }
        
        // Check phone number format
        if (employee.getPhoneNumber() != null && 
            !employee.getPhoneNumber().matches(properties.getConsistency().getPhonePattern())) {
            return false;
        }
        
        return true;
    }
    
    private boolean checkDepartmentDataConsistency(Department department) {
        // Check for null or empty required fields
        if (department.getName() == null || department.getName().trim().isEmpty()) {
            return false;
        }
        if (department.getCompanyId() == null || department.getCompanyId().trim().isEmpty()) {
            return false;
        }
        
        // Check department code format
        if (department.getCode() != null && 
            !department.getCode().matches(properties.getConsistency().getDepartmentCodePattern())) {
            return false;
        }
        
        return true;
    }
    
    private boolean checkEmployeeRelationshipConsistency(Employee employee) {
        // Check manager relationship
        if (employee.getManagerId() != null) {
            Employee manager = employeesCache.get(employee.getManagerId());
            if (manager == null) {
                return false;
            }
            if (!manager.getPosition().equals("MANAGER") && !manager.getPosition().equals("DIRECTOR")) {
                return false;
            }
        }
        
        // Check department relationship
        if (employee.getDepartmentId() != null) {
            Department department = departmentsCache.get(employee.getDepartmentId());
            if (department == null) {
                return false;
            }
            if (!department.getCompanyId().equals(employee.getCompanyId())) {
                return false;
            }
        }
        
        return true;
    }
    
    private boolean checkDepartmentRelationshipConsistency(Department department) {
        // Check parent department relationship
        if (department.getParentDepartmentId() != null) {
            Department parent = departmentsCache.get(department.getParentDepartmentId());
            if (parent == null) {
                return false;
            }
            if (!parent.getCompanyId().equals(department.getCompanyId())) {
                return false;
            }
            if (parent.getDepartmentLevel() >= department.getDepartmentLevel()) {
                return false;
            }
        }
        
        // Check employee relationships
        if (department.getEmployeeIds() != null) {
            for (String employeeId : department.getEmployeeIds()) {
                Employee employee = employeesCache.get(employeeId);
                if (employee == null) {
                    return false;
                }
                if (!employee.getDepartmentId().equals(department.getId())) {
                    return false;
                }
            }
        }
        
        return true;
    }
    
    private boolean checkEmployeeTemporalConsistency(Employee employee) {
        // Check hire date
        if (employee.getHireDate() != null) {
            if (employee.getHireDate().isAfter(Instant.now())) {
                return false;
            }
            if (employee.getHireDate().isBefore(Instant.now().minusSeconds(properties.getConsistency().getMaxHireDateAge()))) {
                return false;
            }
        }
        
        // Check last updated
        if (employee.getLastUpdated() != null) {
            if (employee.getLastUpdated().isAfter(Instant.now())) {
                return false;
            }
            if (employee.getLastUpdated().isBefore(employee.getHireDate())) {
                return false;
            }
        }
        
        return true;
    }
    
    private boolean checkDepartmentTemporalConsistency(Department department) {
        // Check creation date
        if (department.getCreatedAt() != null) {
            if (department.getCreatedAt().isAfter(Instant.now())) {
                return false;
            }
            if (department.getCreatedAt().isBefore(Instant.now().minusSeconds(properties.getConsistency().getMaxCreationDateAge()))) {
                return false;
            }
        }
        
        // Check last updated
        if (department.getUpdatedAt() != null) {
            if (department.getUpdatedAt().isAfter(Instant.now())) {
                return false;
            }
            if (department.getUpdatedAt().isBefore(department.getCreatedAt())) {
                return false;
            }
        }
        
        return true;
    }
    
    private boolean checkEmployeeReferenceConsistency(Employee employee) {
        // Check company reference
        if (employee.getCompanyId() == null || employee.getCompanyId().trim().isEmpty()) {
            return false;
        }
        
        // Check department reference
        if (employee.getDepartmentId() == null || employee.getDepartmentId().trim().isEmpty()) {
            return false;
        }
        
        // Check role reference
        if (employee.getRoles() != null && !employee.getRoles().isEmpty()) {
            for (String role : employee.getRoles()) {
                if (!properties.getConsistency().getValidRoles().contains(role)) {
                    return false;
                }
            }
        }
        
        return true;
    }
    
    private boolean checkDepartmentReferenceConsistency(Department department) {
        // Check company reference
        if (department.getCompanyId() == null || department.getCompanyId().trim().isEmpty()) {
            return false;
        }
        
        // Check department type reference
        if (department.getDepartmentType() != null && 
            !properties.getConsistency().getValidDepartmentTypes().contains(department.getDepartmentType())) {
            return false;
        }
        
        // Check department status reference
        if (department.getDepartmentStatus() != null && 
            !properties.getConsistency().getValidDepartmentStatuses().contains(department.getDepartmentStatus())) {
            return false;
        }
        
        return true;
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
    
    public Map<String, Object> getConsistencyMetrics() {
        return Map.of(
            "employeeConsistencyChecks", employeesCache.size(),
            "departmentConsistencyChecks", departmentsCache.size(),
            "recentEmployeeConsistency", getRecentEmployeeConsistency(),
            "recentDepartmentConsistency", getRecentDepartmentConsistency()
        );
    }
    
    private Map<String, Long> getRecentEmployeeConsistency() {
        Instant now = Instant.now();
        Instant lastCheck = now.minusSeconds(properties.getConsistency().getCheckWindow());
        
        return employeesCache.entrySet().stream()
            .collect(Collectors.toMap(
                entry -> entry.getKey(),
                entry -> entry.getValue().getLastUpdated() != null ? 
                    entry.getValue().getLastUpdated().isAfter(lastCheck) ? 1L : 0L : 0L
            ));
    }
    
    private Map<String, Long> getRecentDepartmentConsistency() {
        Instant now = Instant.now();
        Instant lastCheck = now.minusSeconds(properties.getConsistency().getCheckWindow());
        
        return departmentsCache.entrySet().stream()
            .collect(Collectors.toMap(
                entry -> entry.getKey(),
                entry -> entry.getValue().getUpdatedAt() != null ? 
                    entry.getValue().getUpdatedAt().isAfter(lastCheck) ? 1L : 0L : 0L
            ));
    }
    
    public void clearCache() {
        employeesCache.clear();
        departmentsCache.clear();
    }
    
    public void cleanupOldData() {
        Instant now = Instant.now();
        
        employeesCache.entrySet().removeIf(entry -> 
            entry.getValue().getLastUpdated().isBefore(now.minusSeconds(properties.getMaxRetention())));
        
        departmentsCache.entrySet().removeIf(entry -> 
            entry.getValue().getUpdatedAt().isBefore(now.minusSeconds(properties.getMaxRetention())));
    }
}
