package com.ecommerce.controller;

import com.ecommerce.service.TransactionVerificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/verification/transaction")
public class TransactionVerificationController {
    
    @Autowired
    private TransactionVerificationService transactionService;
    
    @PostMapping("/verify")
    public ResponseEntity<?> verifyTransaction(@RequestBody Map<String, Object> transaction) {
        return ResponseEntity.ok(transactionService.verifyTransaction(transaction));
    }
    
    @PostMapping("/fraud")
    public ResponseEntity<?> detectFraud(@RequestBody Map<String, Object> transaction) {
        return ResponseEntity.ok(transactionService.detectFraud(transaction));
    }
    
    @PostMapping("/risk")
    public ResponseEntity<?> assessRisk(@RequestBody Map<String, Object> transaction) {
        return ResponseEntity.ok(transactionService.assessRisk(transaction));
    }
    
    @GetMapping("/status/{transactionId}")
    public ResponseEntity<?> getVerificationStatus(@PathVariable String transactionId) {
        return ResponseEntity.ok(transactionService.getVerificationStatus(transactionId));
    }
    
    @GetMapping("/history/{userId}")
    public ResponseEntity<?> getVerificationHistory(@PathVariable String userId) {
        return ResponseEntity.ok(transactionService.getVerificationHistory(userId));
    }
    
    @GetMapping("/stats")
    public ResponseEntity<?> getVerificationStats() {
        return ResponseEntity.ok(transactionService.getVerificationStats());
    }
    
    @PostMapping("/batch")
    public ResponseEntity<?> verifyBatch(@RequestBody List<Map<String, Object>> transactions) {
        return ResponseEntity.ok(transactionService.verifyBatch(transactions));
    }
}
