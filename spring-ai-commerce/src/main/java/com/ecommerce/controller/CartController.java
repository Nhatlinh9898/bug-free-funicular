package com.ecommerce.controller;

import com.ecommerce.service.CartService;
import com.ecommerce.model.Cart;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
public class CartController {
    
    @Autowired
    private CartService cartService;

    @PostMapping
    public ResponseEntity<?> addToCart(@RequestParam String productId,
                                     @RequestParam String userId,
                                     @RequestParam int quantity) {
        return ResponseEntity.ok(cartService.addToCart(productId, userId, quantity));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<?> getCart(@PathVariable String userId) {
        return ResponseEntity.ok(cartService.getCart(userId));
    }

    @PutMapping("/{userId}")
    public ResponseEntity<?> updateCart(@PathVariable String userId,
                                      @RequestParam String productId,
                                      @RequestParam int quantity) {
        return ResponseEntity.ok(cartService.updateCart(userId, productId, quantity));
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<?> removeFromCart(@PathVariable String userId,
                                          @RequestParam String productId) {
        cartService.removeFromCart(userId, productId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/checkout")
    public ResponseEntity<?> checkout(@RequestParam String userId,
                                   @RequestParam String paymentMethod) {
        return ResponseEntity.ok(cartService.checkout(userId, paymentMethod));
    }

    @PostMapping("/recommendations/{userId}")
    public ResponseEntity<?> getCartRecommendations(@PathVariable String userId) {
        return ResponseEntity.ok(cartService.getCartRecommendations(userId));
    }

    @GetMapping("/analytics/{userId}")
    public ResponseEntity<?> getCartAnalytics(@PathVariable String userId) {
        return ResponseEntity.ok(cartService.getCartAnalytics(userId));
    }
}
