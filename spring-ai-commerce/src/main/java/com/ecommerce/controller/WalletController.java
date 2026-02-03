package com.ecommerce.controller;

import com.ecommerce.service.WalletService;
import com.ecommerce.model.Wallet;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/wallet")
public class WalletController {
    
    @Autowired
    private WalletService walletService;

    @PostMapping
    public ResponseEntity<?> createWallet(@RequestParam String userId) {
        return ResponseEntity.ok(walletService.createWallet(userId));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<?> getWallet(@PathVariable String userId) {
        return ResponseEntity.ok(walletService.getWallet(userId));
    }

    @PostMapping("/deposit")
    public ResponseEntity<?> deposit(@RequestParam String userId,
                                  @RequestParam double amount) {
        return ResponseEntity.ok(walletService.deposit(userId, amount));
    }

    @PostMapping("/withdraw")
    public ResponseEntity<?> withdraw(@RequestParam String userId,
                                   @RequestParam double amount) {
        return ResponseEntity.ok(walletService.withdraw(userId, amount));
    }

    @PostMapping("/transfer")
    public ResponseEntity<?> transfer(@RequestParam String fromUserId,
                                   @RequestParam String toUserId,
                                   @RequestParam double amount) {
        return ResponseEntity.ok(walletService.transfer(fromUserId, toUserId, amount));
    }

    @PostMapping("/pay")
    public ResponseEntity<?> pay(@RequestParam String userId,
                              @RequestParam double amount,
                              @RequestParam String orderId) {
        return ResponseEntity.ok(walletService.pay(userId, amount, orderId));
    }

    @GetMapping("/transactions/{userId}")
    public ResponseEntity<?> getTransactions(@PathVariable String userId,
                                           @RequestParam(value = "page", defaultValue = "0") int page,
                                           @RequestParam(value = "size", defaultValue = "10") int size) {
        return ResponseEntity.ok(walletService.getTransactions(userId, page, size));
    }

    @GetMapping("/analytics/{userId}")
    public ResponseEntity<?> getWalletAnalytics(@PathVariable String userId) {
        return ResponseEntity.ok(walletService.getWalletAnalytics(userId));
    }
}
