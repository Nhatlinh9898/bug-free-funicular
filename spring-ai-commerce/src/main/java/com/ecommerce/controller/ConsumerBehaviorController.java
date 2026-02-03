package com.ecommerce.controller;

import com.ecommerce.service.ConsumerBehaviorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/consumer")
public class ConsumerBehaviorController {
    
    @Autowired
    private ConsumerBehaviorService behaviorService;
    
    @GetMapping("/profile/{userId}")
    public ResponseEntity<?> getConsumerProfile(@PathVariable String userId) {
        return ResponseEntity.ok(behaviorService.getConsumerProfile(userId));
    }
    
    @PostMapping("/predict")
    public ResponseEntity<?> predictBehavior(@RequestParam String userId,
                                           @RequestParam String context) {
        return ResponseEntity.ok(behaviorService.predictBehavior(userId, context));
    }
    
    @PostMapping("/recommend")
    public ResponseEntity<?> getRecommendations(@RequestParam String userId,
                                               @RequestParam(value = "count", defaultValue = "5") int count) {
        return ResponseEntity.ok(behaviorService.getRecommendations(userId, count));
    }
    
    @PostMapping("/segment")
    public ResponseEntity<?> getConsumerSegment(@RequestParam String userId) {
        return ResponseEntity.ok(behaviorService.getConsumerSegment(userId));
    }
    
    @GetMapping("/analytics/{userId}")
    public ResponseEntity<?> getConsumerAnalytics(@PathVariable String userId) {
        return ResponseEntity.ok(behaviorService.getConsumerAnalytics(userId));
    }
    
    @PostMapping("/personalize")
    public ResponseEntity<?> personalizeContent(@RequestParam String userId,
                                              @RequestParam String content) {
        return ResponseEntity.ok(behaviorService.personalizeContent(userId, content));
    }
    
    @PostMapping("/predict-value")
    public ResponseEntity<?> predictCustomerValue(@RequestParam String userId) {
        return ResponseEntity.ok(behaviorService.predictCustomerValue(userId));
    }
    
    @PostMapping("/predict-churn")
    public ResponseEntity<?> predictChurn(@RequestParam String userId) {
        return ResponseEntity.ok(behaviorService.predictChurn(userId));
    }
}
