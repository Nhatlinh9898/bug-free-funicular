package com.ecommerce.controller;

import com.ecommerce.service.ContractVerificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/verification/contract")
public class ContractVerificationController {
    
    @Autowired
    private ContractVerificationService contractService;
    
    @PostMapping("/verify")
    public ResponseEntity<?> verifyContract(@RequestParam("document") MultipartFile document,
                                          @RequestParam("metadata") String metadata) {
        return ResponseEntity.ok(contractService.verifyContract(document, metadata));
    }
    
    @PostMapping("/authenticity")
    public ResponseEntity<?> verifyAuthenticity(@RequestParam("document") MultipartFile document) {
        return ResponseEntity.ok(contractService.verifyAuthenticity(document));
    }
    
    @PostMapping("/terms")
    public ResponseEntity<?> verifyTerms(@RequestParam("document") MultipartFile document) {
        return ResponseEntity.ok(contractService.verifyTerms(document));
    }
    
    @PostMapping("/compliance")
    public ResponseEntity<?> verifyCompliance(@RequestParam("document") MultipartFile document) {
        return ResponseEntity.ok(contractService.verifyCompliance(document));
    }
    
    @GetMapping("/status/{contractId}")
    public ResponseEntity<?> getVerificationStatus(@PathVariable String contractId) {
        return ResponseEntity.ok(contractService.getVerificationStatus(contractId));
    }
    
    @GetMapping("/history/{contractId}")
    public ResponseEntity<?> getVerificationHistory(@PathVariable String contractId) {
        return ResponseEntity.ok(contractService.getVerificationHistory(contractId));
    }
    
    @GetMapping("/stats")
    public ResponseEntity<?> getVerificationStats() {
        return ResponseEntity.ok(contractService.getVerificationStats());
    }
    
    @PostMapping("/batch")
    public ResponseEntity<?> verifyBatch(@RequestParam("documents") MultipartFile[] documents) {
        return ResponseEntity.ok(contractService.verifyBatch(documents));
    }
}
