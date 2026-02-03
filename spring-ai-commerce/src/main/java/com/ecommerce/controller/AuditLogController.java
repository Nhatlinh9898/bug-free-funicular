package com.ecommerce.controller;

import com.ecommerce.service.AuditLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/audit")
public class AuditLogController {
    
    @Autowired
    private AuditLogService auditLogService;
    
    @GetMapping("/entity/{entityName}/{entityId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('ANALYST')")
    public ResponseEntity<?> getEntityHistory(@PathVariable String entityName, 
                                            @PathVariable String entityId) {
        List<AuditLog> logs = auditLogService.getEntityHistory(entityName, entityId);
        return ResponseEntity.ok(logs);
    }
    
    @GetMapping("/user/{username}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('ANALYST')")
    public ResponseEntity<?> getUserActivity(@PathVariable String username, 
                                           @RequestParam(defaultValue = "7") int days) {
        List<AuditLog> logs = auditLogService.getUserActivity(username, days);
        return ResponseEntity.ok(logs);
    }
    
    @GetMapping("/recent")
    @PreAuthorize("hasRole('ADMIN') or hasRole('ANALYST')")
    public ResponseEntity<?> getRecentLogs(@RequestParam(defaultValue = "24") int hours) {
        List<AuditLog> logs = auditLogService.getRecentLogs(hours);
        return ResponseEntity.ok(logs);
    }
    
    @GetMapping("/action/{action}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('ANALYST')")
    public ResponseEntity<?> getLogsByAction(@PathVariable String action, 
                                            @RequestParam(defaultValue = "24") int hours) {
        List<AuditLog> logs = auditLogService.getLogsByAction(action, hours);
        return ResponseEntity.ok(logs);
    }
    
    @GetMapping("/search")
    @PreAuthorize("hasRole('ADMIN') or hasRole('ANALYST')")
    public ResponseEntity<?> searchLogs(@RequestParam String searchTerm, 
                                      @RequestParam(defaultValue = "24") int hours) {
        List<AuditLog> logs = auditLogService.searchLogs(searchTerm, hours);
        return ResponseEntity.ok(logs);
    }
    
    @GetMapping("/stats/actions")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getActionCounts(@RequestParam(defaultValue = "24") int hours) {
        Map<String, Long> counts = auditLogService.getActionCounts(hours);
        return ResponseEntity.ok(counts);
    }
    
    @GetMapping("/stats/users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getUserActivityCounts(@RequestParam(defaultValue = "24") int hours) {
        Map<String, Long> counts = auditLogService.getUserActivityCounts(hours);
        return ResponseEntity.ok(counts);
    }
    
    @GetMapping("/cleanup")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> cleanupLogs() {
        auditLogService.cleanupOldLogs();
        return ResponseEntity.ok("Old logs cleaned up successfully");
    }
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleAuditException(Exception ex) {
        return ResponseEntity.badRequest().body(ex.getMessage());
    }
}
