package com.ecommerce.controller;

import com.ecommerce.service.AIService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
public class AIController {
    
    @Autowired
    private AIService aiService;
    
    // Get product recommendations
    @GetMapping("/recommendations/{userId}")
    public ResponseEntity<?> getProductRecommendations(@PathVariable String userId) {
        return ResponseEntity.ok(aiService.getProductRecommendations(userId));
    }
    
    // Get fraud detection analysis
    @PostMapping("/fraud-detection")
    public ResponseEntity<?> detectFraud(@RequestBody Object transaction) {
        return ResponseEntity.ok(aiService.detectFraud(transaction));
    }
    
    // Get logistics optimization
    @PostMapping("/logistics")
    public ResponseEntity<?> optimizeLogistics(@RequestBody Object order) {
        return ResponseEntity.ok(aiService.optimizeLogistics(order));
    }
    
    // Get chatbot response
    @PostMapping("/chat")
    public ResponseEntity<?> getChatResponse(@RequestBody String message) {
        return ResponseEntity.ok(aiService.getChatResponse(message));
    }
    
    // Get customer behavior analysis
    @GetMapping("/behavior/{userId}")
    public ResponseEntity<?> analyzeCustomerBehavior(@PathVariable String userId) {
        return ResponseEntity.ok(aiService.analyzeCustomerBehavior(userId));
    }
    
    // Get inventory prediction
    @PostMapping("/inventory")
    public ResponseEntity<?> predictInventory(@RequestBody Object product) {
        return ResponseEntity.ok(aiService.predictInventory(product));
    }
    
    // Get anomaly detection
    @PostMapping("/anomaly")
    public ResponseEntity<?> detectAnomalies(@RequestBody Object data) {
        return ResponseEntity.ok(aiService.detectAnomalies(data));
    }
    
    // Get AI insights
    @GetMapping("/insights")
    public ResponseEntity<?> getAIInsights() {
        return ResponseEntity.ok(aiService.getAIInsights());
    }
    
    // Get AI statistics
    @GetMapping("/stats")
    public ResponseEntity<?> getAISTatistics() {
        return ResponseEntity.ok(aiService.getAISTatistics());
    }
}
