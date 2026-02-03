package com.ecommerce.controller;

import com.ecommerce.model.Alert;
import com.ecommerce.service.AlertService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/alerts")
public class AlertController {
    @Autowired
    private AlertService alertService;

    @GetMapping
    public ResponseEntity<List<Alert>> getAllAlerts() {
        return ResponseEntity.ok(alertService.getAllAlerts());
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Alert>> getAlertsByStatus(@PathVariable String status) {
        Alert.AlertStatus alertStatus = Alert.AlertStatus.valueOf(status.toUpperCase());
        return ResponseEntity.ok(alertService.getAlertsByStatus(alertStatus));
    }

    @GetMapping("/severity/{severity}")
    public ResponseEntity<List<Alert>> getAlertsBySeverity(@PathVariable String severity) {
        Alert.AlertSeverity alertSeverity = Alert.AlertSeverity.valueOf(severity.toUpperCase());
        return ResponseEntity.ok(alertService.getAlertsBySeverity(alertSeverity));
    }

    @GetMapping("/type/{type}")
    public ResponseEntity<List<Alert>> getAlertsByType(@PathVariable String type) {
        Alert.AlertType alertType = Alert.AlertType.valueOf(type.toUpperCase());
        return ResponseEntity.ok(alertService.getAlertsByType(alertType));
    }

    @GetMapping("/node/{node}")
    public ResponseEntity<List<Alert>> getAlertsByNode(@PathVariable String node) {
        return ResponseEntity.ok(alertService.getAlertsByNode(node));
    }

    @GetMapping("/recent")
    public ResponseEntity<List<Alert>> getRecentAlerts() {
        return ResponseEntity.ok(alertService.getRecentAlerts());
    }

    @GetMapping("/unresolved")
    public ResponseEntity<List<Alert>> getUnresolvedAlerts() {
        return ResponseEntity.ok(alertService.getUnresolvedAlerts());
    }

    @GetMapping("/latest")
    public ResponseEntity<List<Alert>> getLatestAlerts() {
        return ResponseEntity.ok(alertService.getLatestAlerts());
    }

    @PostMapping
    public ResponseEntity<Alert> createAlert(@RequestBody Alert alert) {
        return new ResponseEntity<>(alertService.createAlert(alert), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Alert> updateAlert(@PathVariable Long id, @RequestBody Alert alert) {
        Alert existingAlert = alertService.getAllAlerts().stream()
                .filter(a -> a.getId().equals(id))
                .findFirst()
                .orElse(null);
        
        if (existingAlert != null) {
            return new ResponseEntity<>(alertService.updateAlert(alert), HttpStatus.OK);
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAlert(@PathVariable Long id) {
        alertService.deleteAlert(id);
        return ResponseEntity.noContent().build();
    }
}
