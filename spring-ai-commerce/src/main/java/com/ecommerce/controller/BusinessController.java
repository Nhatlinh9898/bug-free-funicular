package com.ecommerce.controller;

import com.ecommerce.service.BusinessService;
import com.ecommerce.model.Business;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/business")
public class BusinessController {
    
    @Autowired
    private BusinessService businessService;

    @PostMapping
    public ResponseEntity<?> createBusiness(@RequestBody Business business) {
        return ResponseEntity.ok(businessService.createBusiness(business));
    }

    @GetMapping("/{businessId}")
    public ResponseEntity<?> getBusiness(@PathVariable String businessId) {
        return ResponseEntity.ok(businessService.getBusiness(businessId));
    }

    @PutMapping("/{businessId}")
    public ResponseEntity<?> updateBusiness(@PathVariable String businessId,
                                         @RequestBody Business business) {
        return ResponseEntity.ok(businessService.updateBusiness(businessId, business));
    }

    @PostMapping("/forecast")
    public ResponseEntity<?> forecastRevenue(@RequestParam String businessId,
                                           @RequestParam int days) {
        return ResponseEntity.ok(businessService.forecastRevenue(businessId, days));
    }

    @PostMapping("/optimize")
    public ResponseEntity<?> optimizeBusiness() {
        return ResponseEntity.ok(businessService.optimizeBusiness());
    }

    @GetMapping("/analytics/{businessId}")
    public ResponseEntity<?> getBusinessAnalytics(@PathVariable String businessId) {
        return ResponseEntity.ok(businessService.getBusinessAnalytics(businessId));
    }

    @PostMapping("/recommendations")
    public ResponseEntity<?> getBusinessRecommendations(@RequestParam String businessId,
                                                     @RequestParam(value = "count", defaultValue = "5") int count) {
        return ResponseEntity.ok(businessService.getBusinessRecommendations(businessId, count));
    }

    @PostMapping("/report")
    public ResponseEntity<?> generateBusinessReport(@RequestParam String businessId,
                                                 @RequestParam String type) {
        return ResponseEntity.ok(businessService.generateBusinessReport(businessId, type));
    }
}
