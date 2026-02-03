package com.ecommerce.controller;

import com.ecommerce.service.CertificateVerificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/verification/certificate")
public class CertificateVerificationController {
    
    @Autowired
    private CertificateVerificationService certificateService;
    
    @PostMapping("/verify")
    public ResponseEntity<?> verifyCertificate(@RequestParam("document") MultipartFile document,
                                             @RequestParam("metadata") String metadata) {
        return ResponseEntity.ok(certificateService.verifyCertificate(document, metadata));
    }
    
    @PostMapping("/authenticity")
    public ResponseEntity<?> verifyAuthenticity(@RequestParam("document") MultipartFile document) {
        return ResponseEntity.ok(certificateService.verifyAuthenticity(document));
    }
    
    @PostMapping("/institution")
    public ResponseEntity<?> verifyInstitution(@RequestParam("document") MultipartFile document) {
        return ResponseEntity.ok(certificateService.verifyInstitution(document));
    }
    
    @GetMapping("/status/{certificateId}")
    public ResponseEntity<?> getVerificationStatus(@PathVariable String certificateId) {
        return ResponseEntity.ok(certificateService.getVerificationStatus(certificateId));
    }
    
    @GetMapping("/history/{userId}")
    public ResponseEntity<?> getVerificationHistory(@PathVariable String userId) {
        return ResponseEntity.ok(certificateService.getVerificationHistory(userId));
    }
    
    @GetMapping("/stats")
    public ResponseEntity<?> getVerificationStats() {
        return ResponseEntity.ok(certificateService.getVerificationStats());
    }
    
    @PostMapping("/batch")
    public ResponseEntity<?> verifyBatch(@RequestParam("documents") MultipartFile[] documents) {
        return ResponseEntity.ok(certificateService.verifyBatch(documents));
    }
}
