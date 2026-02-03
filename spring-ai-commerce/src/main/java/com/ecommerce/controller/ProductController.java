package com.ecommerce.controller;

import com.ecommerce.service.ProductService;
import com.ecommerce.model.Product;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    
    @Autowired
    private ProductService productService;

    @PostMapping
    public ResponseEntity<?> createProduct(@RequestBody Product product) {
        return ResponseEntity.ok(productService.createProduct(product));
    }

    @GetMapping("/{productId}")
    public ResponseEntity<?> getProduct(@PathVariable String productId) {
        return ResponseEntity.ok(productService.getProduct(productId));
    }

    @GetMapping
    public ResponseEntity<?> getAllProducts(@RequestParam(value = "page", defaultValue = "0") int page,
                                          @RequestParam(value = "size", defaultValue = "10") int size) {
        return ResponseEntity.ok(productService.getAllProducts(page, size));
    }

    @PutMapping("/{productId}")
    public ResponseEntity<?> updateProduct(@PathVariable String productId, @RequestBody Product product) {
        return ResponseEntity.ok(productService.updateProduct(productId, product));
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<?> deleteProduct(@PathVariable String productId) {
        productService.deleteProduct(productId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/upload-image/{productId}")
    public ResponseEntity<?> uploadProductImage(@PathVariable String productId,
                                              @RequestParam("image") MultipartFile image) {
        return ResponseEntity.ok(productService.uploadProductImage(productId, image));
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchProducts(@RequestParam String query,
                                          @RequestParam(value = "page", defaultValue = "0") int page,
                                          @RequestParam(value = "size", defaultValue = "10") int size) {
        return ResponseEntity.ok(productService.searchProducts(query, page, size));
    }

    @PostMapping("/recommendations")
    public ResponseEntity<?> getRecommendations(@RequestParam String userId,
                                              @RequestParam(value = "count", defaultValue = "5") int count) {
        return ResponseEntity.ok(productService.getRecommendations(userId, count));
    }

    @PostMapping("/analytics")
    public ResponseEntity<?> getProductAnalytics(@RequestParam String productId) {
        return ResponseEntity.ok(productService.getProductAnalytics(productId));
    }
}
