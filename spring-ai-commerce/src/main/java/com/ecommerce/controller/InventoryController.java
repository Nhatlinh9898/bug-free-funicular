package com.ecommerce.controller;

import com.ecommerce.service.InventoryService;
import com.ecommerce.model.Product;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {
    
    @Autowired
    private InventoryService inventoryService;

    @PostMapping
    public ResponseEntity<?> addStock(@RequestParam String productId,
                                   @RequestParam int quantity) {
        return ResponseEntity.ok(inventoryService.addStock(productId, quantity));
    }

    @PostMapping("/remove")
    public ResponseEntity<?> removeStock(@RequestParam String productId,
                                       @RequestParam int quantity) {
        return ResponseEntity.ok(inventoryService.removeStock(productId, quantity));
    }

    @GetMapping("/{productId}")
    public ResponseEntity<?> getStock(@PathVariable String productId) {
        return ResponseEntity.ok(inventoryService.getStock(productId));
    }

    @GetMapping
    public ResponseEntity<?> getAllStock(@RequestParam(value = "page", defaultValue = "0") int page,
                                       @RequestParam(value = "size", defaultValue = "10") int size) {
        return ResponseEntity.ok(inventoryService.getAllStock(page, size));
    }

    @PostMapping("/forecast")
    public ResponseEntity<?> forecastDemand(@RequestParam String productId,
                                          @RequestParam int days) {
        return ResponseEntity.ok(inventoryService.forecastDemand(productId, days));
    }

    @PostMapping("/optimize")
    public ResponseEntity<?> optimizeInventory() {
        return ResponseEntity.ok(inventoryService.optimizeInventory());
    }

    @GetMapping("/analytics")
    public ResponseEntity<?> getInventoryAnalytics() {
        return ResponseEntity.ok(inventoryService.getInventoryAnalytics());
    }

    @PostMapping("/alert-threshold")
    public ResponseEntity<?> setAlertThreshold(@RequestParam String productId,
                                             @RequestParam int threshold) {
        return ResponseEntity.ok(inventoryService.setAlertThreshold(productId, threshold));
    }
}
