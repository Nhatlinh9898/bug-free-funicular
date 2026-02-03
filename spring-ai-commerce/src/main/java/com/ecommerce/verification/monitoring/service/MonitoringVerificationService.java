package com.ecommerce.verification.monitoring.service;

import com.ecommerce.verification.monitoring.employee.Employee;
import com.ecommerce.verification.monitoring.employee.Department;
import com.ecommerce.verification.monitoring.model.VerificationResult;
import com.ecommerce.verification.monitoring.model.VerificationMetrics;

public interface MonitoringVerificationService {
    
    boolean verifyEmployee(Employee employee);
    boolean verifyDepartment(Department department);
    VerificationResult getVerificationResult();
    VerificationMetrics getVerificationMetrics();
    void clearCache();
    void cleanupOldData();
    
    // Employee-specific verification
    boolean verifyEmployeeDataQuality(Employee employee);
    boolean verifyEmployeePerformance(Employee employee);
    boolean verifyEmployeeSecurity(Employee employee);
    boolean verifyEmployeeAnomaly(Employee employee);
    boolean verifyEmployeeCompliance(Employee employee);
    boolean verifyEmployeeAudit(Employee employee);
    boolean verifyEmployeeConsistency(Employee employee);
    boolean verifyEmployeeAnalytics(Employee employee);
    
    // Department-specific verification
    boolean verifyDepartmentDataQuality(Department department);
    boolean verifyDepartmentPerformance(Department department);
    boolean verifyDepartmentSecurity(Department department);
    boolean verifyDepartmentAnomaly(Department department);
    boolean verifyDepartmentCompliance(Department department);
    boolean verifyDepartmentAudit(Department department);
    boolean verifyDepartmentConsistency(Department department);
    boolean verifyDepartmentAnalytics(Department department);
    
    // Metrics collection
    Map<String, Object> getEmployeeMetrics();
    Map<String, Object> getDepartmentMetrics();
    Map<String, Object> getAuditMetrics();
    Map<String, Object> getAnalyticsMetrics();
    Map<String, Object> getConsistencyMetrics();
    
    // Cache management
    void cacheEmployee(Employee employee);
    void cacheDepartment(Department department);
    Employee getEmployeeFromCache(String id);
    Department getDepartmentFromCache(String id);
    
    // Error handling
    void handleError(Exception e);
    void logVerificationFailure(String type, String id, String reason);
    void logVerificationSuccess(String type, String id);
}
