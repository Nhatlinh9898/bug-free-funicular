package com.ecommerce.business_management;

import com.ecommerce.verification.monitoring.service.MonitoringVerificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/business")
public class BusinessController {
    
    @Autowired
    private MonitoringVerificationService verificationService;
    
    @Autowired
    private OperationsAI operationsAI;
    
    @Autowired
    private FinancialOptimizationAI financialAI;
    
    @PostMapping
    public ResponseEntity<Map<String, Object>> createBusiness(@RequestBody Business business) {
        // Verify business data
        boolean isValid = verificationService.verifyBusinessData(business);
        if (!isValid) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Business verification failed",
                "details", verificationService.getVerificationMetrics()
            ));
        }
        
        // Process business creation
        Business createdBusiness = operationsAI.processBusinessCreation(business);
        
        // Perform analytics
        Map<String, Object> analytics = operationsAI.analyzeBusinessPerformance(createdBusiness);
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "business", createdBusiness,
            "analytics", analytics,
            "verificationMetrics", verificationService.getVerificationMetrics()
        ));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getBusiness(@PathVariable String id) {
        Business business = verificationService.getBusinessFromCache(id);
        if (business == null) {
            return ResponseEntity.notFound().build();
        }
        
        Map<String, Object> analytics = operationsAI.analyzeBusinessPerformance(business);
        
        return ResponseEntity.ok(Map.of(
            "business", business,
            "analytics", analytics,
            "verificationMetrics", verificationService.getVerificationMetrics()
        ));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateBusiness(@PathVariable String id, @RequestBody Business business) {
        business.setId(id);
        boolean isValid = verificationService.verifyBusinessData(business);
        if (!isValid) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Business verification failed",
                "details", verificationService.getVerificationMetrics()
            ));
        }
        
        Business updatedBusiness = operationsAI.processBusinessUpdate(business);
        
        Map<String, Object> analytics = operationsAI.analyzeBusinessPerformance(updatedBusiness);
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "business", updatedBusiness,
            "analytics", analytics,
            "verificationMetrics", verificationService.getVerificationMetrics()
        ));
    }
    
    @GetMapping("/analytics")
    public ResponseEntity<Map<String, Object>> getBusinessAnalytics() {
        return ResponseEntity.ok(operationsAI.getOverallBusinessAnalytics());
    }
    
    @GetMapping("/financial/{id}")
    public ResponseEntity<Map<String, Object>> getFinancialAnalysis(@PathVariable String id) {
        Business business = verificationService.getBusinessFromCache(id);
        if (business == null) {
            return ResponseEntity.notFound().build();
        }
        
        return ResponseEntity.ok(financialAI.analyzeFinancialPerformance(business));
    }
    
    @PostMapping("/forecast")
    public ResponseEntity<Map<String, Object>> getRevenueForecast(@RequestBody RevenueForecastRequest request) {
        return ResponseEntity.ok(financialAI.generateRevenueForecast(request));
    }
    
    @GetMapping("/optimization")
    public ResponseEntity<Map<String, Object>> getOptimizationRecommendations() {
        return ResponseEntity.ok(operationsAI.generateOptimizationRecommendations());
    }
}
