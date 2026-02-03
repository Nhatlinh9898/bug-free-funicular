package com.ecommerce.controller;

import com.ecommerce.service.ContractAutomationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/contract")
public class ContractAutomationController {
    
    @Autowired
    private ContractAutomationService contractService;
    
    @PostMapping
    public ResponseEntity<?> createContract(@RequestParam String type,
                                          @RequestParam String terms) {
        return ResponseEntity.ok(contractService.createContract(type, terms));
    }
    
    @GetMapping("/{contractId}")
    public ResponseEntity<?> getContract(@PathVariable String contractId) {
        return ResponseEntity.ok(contractService.getContract(contractId));
    }
    
    @PostMapping("/execute")
    public ResponseEntity<?> executeContract(@RequestParam String contractId) {
        return ResponseEntity.ok(contractService.executeContract(contractId));
    }
    
    @PostMapping("/validate")
    public ResponseEntity<?> validateContract(@RequestParam String terms) {
        return ResponseEntity.ok(contractService.validateContract(terms));
    }
    
    @PostMapping("/optimize")
    public ResponseEntity<?> optimizeContract(@RequestParam String terms) {
        return ResponseEntity.ok(contractService.optimizeContract(terms));
    }
    
    @GetMapping("/analytics/{contractId}")
    public ResponseEntity<?> getContractAnalytics(@PathVariable String contractId) {
        return ResponseEntity.ok(contractService.getContractAnalytics(contractId));
    }
    
    @PostMapping("/generate")
    public ResponseEntity<?> generateContract(@RequestParam String type,
                                            @RequestParam String terms) {
        return ResponseEntity.ok(contractService.generateContract(type, terms));
    }
    
    @PostMapping("/audit")
    public ResponseEntity<?> auditContract(@RequestParam String contractId) {
        return ResponseEntity.ok(contractService.auditContract(contractId));
    }
    
    @PostMapping("/monitor")
    public ResponseEntity<?> monitorContract(@RequestParam String contractId) {
        return ResponseEntity.ok(contractService.monitorContract(contractId));
    }
}
