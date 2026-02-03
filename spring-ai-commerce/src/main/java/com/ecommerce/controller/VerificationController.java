package com.ecommerce.controller;

import com.ecommerce.service.IdentityVerificationService;
import com.ecommerce.service.CertificateVerificationService;
import com.ecommerce.service.ProductVerificationService;
import com.ecommerce.service.TransactionVerificationService;
import com.ecommerce.service.ContractVerificationService;
import com.ecommerce.service.Web3VerificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/verification")
public class VerificationController {
    
    @Autowired
    private IdentityVerificationService identityService;
    
    @Autowired
    private CertificateVerificationService certificateService;
    
    @Autowired
    private ProductVerificationService productService;
    
    @Autowired
    private TransactionVerificationService transactionService;
    
    @Autowired
    private ContractVerificationService contractService;
    
    @Autowired
    private Web3VerificationService web3Service;
    
    @PostMapping("/verify-all")
    public ResponseEntity<?> verifyAll(@RequestBody Map<String, Object> data) {
        Map<String, Object> results = new HashMap<>();
        
        // Identity verification
        results.put("identity", identityService.verifyIdentity(data));
        
        // Certificate verification
        results.put("certificate", certificateService.verifyCertificate(data));
        
        // Product verification
        results.put("product", productService.verifyProduct(data));
        
        // Transaction verification
        results.put("transaction", transactionService.verifyTransaction(data));
        
        // Contract verification
        results.put("contract", contractService.verifyContract(data));
        
        // Web3 verification
        results.put("web3", web3Service.verifyWeb3(data));
        
        return ResponseEntity.ok(results);
    }
    
    @GetMapping("/status")
    public ResponseEntity<?> getVerificationStatus() {
        Map<String, Object> status = new HashMap<>();
        
        status.put("identity", identityService.getStatus());
        status.put("certificate", certificateService.getStatus());
        status.put("product", productService.getStatus());
        status.put("transaction", transactionService.getStatus());
        status.put("contract", contractService.getStatus());
        status.put("web3", web3Service.getStatus());
        
        return ResponseEntity.ok(status);
    }
    
    @GetMapping("/stats")
    public ResponseEntity<?> getVerificationStats() {
        Map<String, Object> stats = new HashMap<>();
        
        stats.put("identity", identityService.getStats());
        stats.put("certificate", certificateService.getStats());
        stats.put("product", productService.getStats());
        stats.put("transaction", transactionService.getStats());
        stats.put("contract", contractService.getStats());
        stats.put("web3", web3Service.getStats());
        
        return ResponseEntity.ok(stats);
    }
}
