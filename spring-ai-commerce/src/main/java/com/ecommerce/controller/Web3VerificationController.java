package com.ecommerce.controller;

import com.ecommerce.service.Web3VerificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/verification/web3")
public class Web3VerificationController {
    
    @Autowired
    private Web3VerificationService web3Service;
    
    @PostMapping("/verify")
    public ResponseEntity<?> verifyWeb3(@RequestBody Map<String, Object> data) {
        return ResponseEntity.ok(web3Service.verifyWeb3(data));
    }
    
    @PostMapping("/transaction")
    public ResponseEntity<?> verifyTransaction(@RequestParam String txHash) {
        return ResponseEntity.ok(web3Service.verifyTransaction(txHash));
    }
    
    @PostMapping("/smart-contract")
    public ResponseEntity<?> verifySmartContract(@RequestParam String contractAddress) {
        return ResponseEntity.ok(web3Service.verifySmartContract(contractAddress));
    }
    
    @PostMapping("/token")
    public ResponseEntity<?> verifyToken(@RequestParam String tokenAddress) {
        return ResponseEntity.ok(web3Service.verifyToken(tokenAddress));
    }
    
    @GetMapping("/status/{address}")
    public ResponseEntity<?> getVerificationStatus(@PathVariable String address) {
        return ResponseEntity.ok(web3Service.getVerificationStatus(address));
    }
    
    @GetMapping("/history/{address}")
    public ResponseEntity<?> getVerificationHistory(@PathVariable String address) {
        return ResponseEntity.ok(web3Service.getVerificationHistory(address));
    }
    
    @GetMapping("/stats")
    public ResponseEntity<?> getVerificationStats() {
        return ResponseEntity.ok(web3Service.getVerificationStats());
    }
    
    @PostMapping("/batch")
    public ResponseEntity<?> verifyBatch(@RequestBody List<Map<String, Object>> addresses) {
        return ResponseEntity.ok(web3Service.verifyBatch(addresses));
    }
}
