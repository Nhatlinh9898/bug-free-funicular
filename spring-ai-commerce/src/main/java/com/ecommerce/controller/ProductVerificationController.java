package com.ecommerce.controller;

import com.ecommerce.service.ProductVerificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/verification/product")
public class ProductVerificationController {
    
    @Autowired
    private ProductVerificationService productService;
    
    @PostMapping("/verify")
    public ResponseEntity<?> verifyProduct(@RequestParam("image") MultipartFile image,
                                         @RequestParam("metadata") String metadata) {
        return ResponseEntity.ok(productService.verifyProduct(image, metadata));
    }
    
    @PostMapping("/authenticity")
    public ResponseEntity<?> verifyAuthenticity(@RequestParam("image") MultipartFile image) {
        return ResponseEntity.ok(productService.verifyAuthenticity(image));
    }
    
    @PostMapping("/origin")
    public ResponseEntity<?> verifyOrigin(@RequestParam("image") MultipartFile image) {
        return ResponseEntity.ok(productService.verifyOrigin(image));
    }
    
    @PostMapping("/quality")
    public ResponseEntity<?> verifyQuality(@RequestParam("image") MultipartFile image) {
        return ResponseEntity.ok(productService.verifyQuality(image));
    }
    
    @GetMapping("/status/{productId}")
    public ResponseEntity<?> getVerificationStatus(@PathVariable String productId) {
        return ResponseEntity.ok(productService.getVerificationStatus(productId));
    }
    
    @GetMapping("/history/{productId}")
    public ResponseEntity<?> getVerificationHistory(@PathVariable String productId) {
        return ResponseEntity.ok(productService.getVerificationHistory(productId));
    }
    
    @GetMapping("/stats")
    public ResponseEntity<?> getVerificationStats() {
        return ResponseEntity.ok(productService.getVerificationStats());
    }
    
    @PostMapping("/batch")
    public ResponseEntity<?> verifyBatch(@RequestParam("images") MultipartFile[] images) {
        return ResponseEntity.ok(productService.verifyBatch(images));
    }
}
