package com.embc.blockchain.api;

import com.embc.blockchain.core.Transaction;
import com.embc.blockchain.core.Blockchain;
import com.embc.blockchain.monitoring.MonitoringService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transaction")
@RequiredArgsConstructor
public class TransactionController {
    
    private final Blockchain blockchain;
    private final MonitoringService monitoringService;

    @GetMapping
    public ResponseEntity<List<Transaction>> getAllTransactions() {
        List<Transaction> transactions = blockchain.getAllTransactions();
        monitoringService.recordTransactionCount(transactions.size());
        return ResponseEntity.ok(transactions);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Transaction> getTransaction(@PathVariable String id) {
        Transaction transaction = blockchain.getTransaction(id);
        if (transaction == null) {
            return ResponseEntity.notFound().build();
        }
        monitoringService.recordTransactionTime(System.currentTimeMillis());
        return ResponseEntity.ok(transaction);
    }

    @PostMapping
    public ResponseEntity<Transaction> addTransaction(@RequestBody Transaction transaction) {
        blockchain.addTransaction(transaction);
        monitoringService.recordTransactionTime(System.currentTimeMillis());
        return ResponseEntity.ok(transaction);
    }

    @GetMapping("/pending")
    public ResponseEntity<List<Transaction>> getPendingTransactions() {
        List<Transaction> pending = blockchain.getPendingTransactions();
        monitoringService.recordTransactionCount(pending.size());
        return ResponseEntity.ok(pending);
    }

    @GetMapping("/validate/{id}")
    public ResponseEntity<Boolean> validateTransaction(@PathVariable String id) {
        Transaction transaction = blockchain.getTransaction(id);
        if (transaction == null) {
            return ResponseEntity.notFound().build();
        }
        boolean isValid = blockchain.validateTransaction(transaction);
        monitoringService.recordTransactionValidationTime(System.currentTimeMillis());
        return ResponseEntity.ok(isValid);
    }
}
