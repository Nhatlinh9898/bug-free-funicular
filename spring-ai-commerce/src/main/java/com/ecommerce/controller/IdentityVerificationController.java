package com.ecommerce.controller;

import com.ecommerce.service.IdentityVerificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/verification/identity")
public class IdentityVerificationController {
    
    @Autowired
    private IdentityVerificationService identityService;
    
    @PostMapping("/verify")
    public ResponseEntity<?> verifyIdentity(@RequestParam("document") MultipartFile document,
                                          @RequestParam("face") MultipartFile faceImage,
                                          @RequestParam("metadata") String metadata) {
        return ResponseEntity.ok(identityService.verifyIdentity(document, faceImage, metadata));
    }
    
    @PostMapping("/liveness")
    public ResponseEntity<?> verifyLiveness(@RequestParam("video") MultipartFile video) {
        return ResponseEntity.ok(identityService.verifyLiveness(video));
    }
    
    @PostMapping("/document")
    public ResponseEntity<?> verifyDocument(@RequestParam("document") MultipartFile document) {
        return ResponseEntity.ok(identityService.verifyDocument(document));
    }
    
    @PostMapping("/face")
    public ResponseEntity<?> verifyFace(@RequestParam("image") MultipartFile image) {
        return ResponseEntity.ok(identityService.verifyFace(image));
    }
    
    @GetMapping("/status/{userId}")
    public ResponseEntity<?> getVerificationStatus(@PathVariable String userId) {
        return ResponseEntity.ok(identityService.getVerificationStatus(userId));
    }
    
    @GetMapping("/history/{userId}")
    public ResponseEntity<?> getVerificationHistory(@PathVariable String userId) {
        return ResponseEntity.ok(identityService.getVerificationHistory(userId));
    }
    
    @GetMapping("/stats")
    public ResponseEntity<?> getVerificationStats() {
        return ResponseEntity.ok(identityService.getVerificationStats());
    }
}
