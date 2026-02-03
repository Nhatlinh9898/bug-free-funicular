package com.ecommerce.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import javax.persistence.*;
import java.util.*;

@Data
@Entity
@Table(name = "wallets")
@NoArgsConstructor
@AllArgsConstructor
public class Wallet {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private String id;
    
    private String userId;
    
    private double balance;
    private String currency;
    
    @ElementCollection
    private List<Transaction> transactions = new ArrayList<>();
    
    @ElementCollection
    private Map<String, Double> spendingCategories = new HashMap<>();
    
    @ElementCollection
    private Map<String, Double> incomeCategories = new HashMap<>();
    
    private boolean enabled;
    private boolean frozen;
    
    private String blockchainAddress;
    private String blockchainNetwork;
    
    private Date createdAt;
    private Date updatedAt;
    
    // AI-powered analytics
    private double monthlySpending;
    private double monthlyIncome;
    private double savingsRate;
    private double spendingPattern;
    
    public void deposit(double amount) {
        balance += amount;
        transactions.add(new Transaction("deposit", amount, ""));
        updateAnalytics();
    }
    
    public void withdraw(double amount) {
        if (balance >= amount) {
            balance -= amount;
            transactions.add(new Transaction("withdraw", -amount, ""));
            updateAnalytics();
        }
    }
    
    public void transfer(Wallet toWallet, double amount) {
        if (balance >= amount) {
            withdraw(amount);
            toWallet.deposit(amount);
            transactions.add(new Transaction("transfer", -amount, toWallet.getUserId()));
            toWallet.getTransactions().add(new Transaction("transfer", amount, userId));
        }
    }
    
    public void pay(double amount, String orderId) {
        if (balance >= amount) {
            withdraw(amount);
            transactions.add(new Transaction("payment", -amount, orderId));
        }
    }
    
    public List<Transaction> getTransactions(int page, int size) {
        int fromIndex = page * size;
        int toIndex = Math.min(fromIndex + size, transactions.size());
        return transactions.subList(fromIndex, toIndex);
    }
    
    private void updateAnalytics() {
        updateSpendingCategories();
        updateIncomeCategories();
        updateMonthlyMetrics();
    }
    
    private void updateSpendingCategories() {
        // Update spending categories based on recent transactions
    }
    
    private void updateIncomeCategories() {
        // Update income categories based on recent transactions
    }
    
    private void updateMonthlyMetrics() {
        // Update monthly spending and income metrics
    }
}

@Data
@NoArgsConstructor
@AllArgsConstructor
class Transaction {
    private String type;
    private double amount;
    private String reference;
    private Date timestamp;
    
    public Transaction(String type, double amount, String reference) {
        this.type = type;
        this.amount = amount;
        this.reference = reference;
        this.timestamp = new Date();
    }
}
