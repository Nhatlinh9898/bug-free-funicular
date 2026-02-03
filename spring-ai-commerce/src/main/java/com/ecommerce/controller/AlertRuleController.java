package com.ecommerce.controller;

import com.ecommerce.model.AlertRule;
import com.ecommerce.service.AlertRuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/alert-rules")
public class AlertRuleController {
    
    @Autowired
    private AlertRuleService alertRuleService;
    
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AlertRule> createAlertRule(@RequestBody AlertRule rule) {
        return ResponseEntity.ok(alertRuleService.createAlertRule(rule));
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AlertRule> updateAlertRule(@PathVariable Long id, @RequestBody AlertRule rule) {
        rule.setId(id);
        return ResponseEntity.ok(alertRuleService.updateAlertRule(rule));
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteAlertRule(@PathVariable Long id) {
        alertRuleService.deleteAlertRule(id);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MONITOR')")
    public ResponseEntity<AlertRule> getAlertRule(@PathVariable Long id) {
        return ResponseEntity.ok(alertRuleService.getAlertRuleById(id));
    }
    
    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('MONITOR')")
    public ResponseEntity<List<AlertRule>> getAllAlertRules() {
        return ResponseEntity.ok(alertRuleService.getAllAlertRules());
    }
    
    @GetMapping("/enabled")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MONITOR')")
    public ResponseEntity<List<AlertRule>> getEnabledAlertRules() {
        return ResponseEntity.ok(alertRuleService.getEnabledAlertRules());
    }
    
    @GetMapping("/type/{type}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MONITOR')")
    public ResponseEntity<List<AlertRule>> getAlertRulesByType(@PathVariable String type) {
        return ResponseEntity.ok(alertRuleService.getAlertRulesByType(type));
    }
    
    @GetMapping("/severity/{severity}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MONITOR')")
    public ResponseEntity<List<AlertRule>> getAlertRulesBySeverity(@PathVariable String severity) {
        return ResponseEntity.ok(alertRuleService.getAlertRulesBySeverity(severity));
    }
    
    @GetMapping("/notification/{type}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MONITOR')")
    public ResponseEntity<List<AlertRule>> getAlertRulesByNotificationType(@PathVariable String type) {
        return ResponseEntity.ok(alertRuleService.getAlertRulesByNotificationType(type));
    }
    
    @PostMapping("/test")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Boolean> testAlertRule(@RequestBody AlertRule rule) {
        // Test the rule's condition without saving it
        return ResponseEntity.ok(false); // Placeholder implementation
    }
    
    @PostMapping("/enable/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> enableAlertRule(@PathVariable Long id) {
        AlertRule rule = alertRuleService.getAlertRuleById(id);
        rule.setEnabled(true);
        alertRuleService.updateAlertRule(rule);
        return ResponseEntity.noContent().build();
    }
    
    @PostMapping("/disable/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> disableAlertRule(@PathVariable Long id) {
        AlertRule rule = alertRuleService.getAlertRuleById(id);
        rule.setEnabled(false);
        alertRuleService.updateAlertRule(rule);
        return ResponseEntity.noContent().build();
    }
}
