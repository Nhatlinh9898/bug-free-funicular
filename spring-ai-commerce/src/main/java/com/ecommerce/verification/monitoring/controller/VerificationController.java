package com.ecommerce.verification.monitoring.controller;

import com.ecommerce.verification.monitoring.employee.Employee;
import com.ecommerce.verification.monitoring.employee.Department;
import com.ecommerce.verification.monitoring.integration.MonitoringVerificationIntegrationService;
import com.ecommerce.verification.monitoring.config.MonitoringVerificationProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/verification")
public class VerificationController {
    
    @Autowired
    private MonitoringVerificationIntegrationService verificationService;
    
    @Autowired
    private MonitoringVerificationProperties properties;
    
    @PostMapping("/employee")
    public ResponseEntity<Map<String, Object>> verifyEmployee(@RequestBody Employee employee) {
        boolean result = verificationService.verifyEmployee(employee);
        return ResponseEntity.ok(Map.of(
            "success", result,
            "verificationMetrics", verificationService.getVerificationMetrics(),
            "employeeId", employee.getId()
        ));
    }
    
    @PostMapping("/department")
    public ResponseEntity<Map<String, Object>> verifyDepartment(@RequestBody Department department) {
        boolean result = verificationService.verifyDepartment(department);
        return ResponseEntity.ok(Map.of(
            "success", result,
            "verificationMetrics", verificationService.getVerificationMetrics(),
            "departmentId", department.getId()
        ));
    }
    
    @GetMapping("/metrics")
    public ResponseEntity<Map<String, Object>> getMetrics() {
        return ResponseEntity.ok(verificationService.getVerificationMetrics());
    }
    
    @GetMapping("/config")
    public ResponseEntity<MonitoringVerificationProperties> getConfig() {
        return ResponseEntity.ok(properties);
    }
    
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> healthCheck() {
        return ResponseEntity.ok(Map.of(
            "status", "UP",
            "timestamp", String.valueOf(System.currentTimeMillis())
        ));
    }
}
