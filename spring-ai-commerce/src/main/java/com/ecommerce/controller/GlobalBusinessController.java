package com.ecommerce.controller;

import com.ecommerce.service.GlobalBusinessService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/global")
public class GlobalBusinessController {
    
    @Autowired
    private GlobalBusinessService businessService;
    
    @PostMapping
    public ResponseEntity<?> createBusiness(@RequestParam String name,
                                          @RequestParam String country,
                                          @RequestParam String industry) {
        return ResponseEntity.ok(businessService.createBusiness(name, country, industry));
    }
    
    @GetMapping("/{businessId}")
    public ResponseEntity<?> getBusiness(@PathVariable String businessId) {
        return ResponseEntity.ok(businessService.getBusiness(businessId));
    }
    
    @PostMapping("/expand")
    public ResponseEntity<?> expandBusiness(@RequestParam String businessId,
                                          @RequestParam String targetCountry) {
        return ResponseEntity.ok(businessService.expandBusiness(businessId, targetCountry));
    }
    
    @PostMapping("/optimize")
    public ResponseEntity<?> optimizeOperations(@RequestParam String businessId) {
        return ResponseEntity.ok(businessService.optimizeOperations(businessId));
    }
    
    @GetMapping("/analytics/{businessId}")
    public ResponseEntity<?> getBusinessAnalytics(@PathVariable String businessId) {
        return ResponseEntity.ok(businessService.getBusinessAnalytics(businessId));
    }
    
    @PostMapping("/tax-strategy")
    public ResponseEntity<?> optimizeTax(@RequestParam String businessId) {
        return ResponseEntity.ok(businessService.optimizeTax(businessId));
    }
    
    @PostMapping("/resource-allocation")
    public ResponseEntity<?> optimizeResources(@RequestParam String businessId) {
        return ResponseEntity.ok(businessService.optimizeResources(businessId));
    }
    
    @PostMapping("/risk-analysis")
    public ResponseEntity<?> analyzeRisk(@RequestParam String businessId) {
        return ResponseEntity.ok(businessService.analyzeRisk(businessId));
    }
    
    @PostMapping("/market-entry")
    public ResponseEntity<?> analyzeMarketEntry(@RequestParam String businessId,
                                              @RequestParam String targetCountry) {
        return ResponseEntity.ok(businessService.analyzeMarketEntry(businessId, targetCountry));
    }
}
