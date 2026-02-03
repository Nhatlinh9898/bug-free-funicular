package com.ecommerce.controller;

import com.ecommerce.service.InsuranceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/insurance")
public class InsuranceController {
    
    @Autowired
    private InsuranceService insuranceService;
    
    @PostMapping
    public ResponseEntity<?> createInsurance(@RequestParam String userId,
                                           @RequestParam String type,
                                           @RequestParam double coverage) {
        return ResponseEntity.ok(insuranceService.createInsurance(userId, type, coverage));
    }
    
    @GetMapping("/{insuranceId}")
    public ResponseEntity<?> getInsurance(@PathVariable String insuranceId) {
        return ResponseEntity.ok(insuranceService.getInsurance(insuranceId));
    }
    
    @PostMapping("/claim")
    public ResponseEntity<?> createClaim(@RequestParam String insuranceId,
                                       @RequestParam String description,
                                       @RequestParam double amount) {
        return ResponseEntity.ok(insuranceService.createClaim(insuranceId, description, amount));
    }
    
    @GetMapping("/claims/{userId}")
    public ResponseEntity<?> getUserClaims(@PathVariable String userId) {
        return ResponseEntity.ok(insuranceService.getUserClaims(userId));
    }
    
    @PostMapping("/predict-risk")
    public ResponseEntity<?> predictRisk(@RequestParam String userId,
                                       @RequestParam String type) {
        return ResponseEntity.ok(insuranceService.predictRisk(userId, type));
    }
    
    @GetMapping("/premium/{userId}")
    public ResponseEntity<?> calculatePremium(@PathVariable String userId) {
        return ResponseEntity.ok(insuranceService.calculatePremium(userId));
    }
    
    @PostMapping("/optimize")
    public ResponseEntity<?> optimizeCoverage(@RequestParam String userId) {
        return ResponseEntity.ok(insuranceService.optimizeCoverage(userId));
    }
    
    @GetMapping("/analytics/{userId}")
    public ResponseEntity<?> getInsuranceAnalytics(@PathVariable String userId) {
        return ResponseEntity.ok(insuranceService.getInsuranceAnalytics(userId));
    }
}
