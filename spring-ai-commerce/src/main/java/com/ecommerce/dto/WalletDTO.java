package com.ecommerce.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WalletDTO {
    private String id;
    private String userId;
    private double balance;
    private String currency;
    
    // Transactions
    @ElementCollection
    private List<TransactionDTO> transactions;
    
    // Analytics
    private double monthlySpending;
    private double monthlyIncome;
    private double savingsRate;
    private double spendingPattern;
    
    // Categories
    @ElementCollection
    private Map<String, Double> spendingCategories;
    @ElementCollection
    private Map<String, Double> incomeCategories;
    
    // Status
    private boolean enabled;
    private boolean frozen;
    
    // Blockchain Information
    private String blockchainAddress;
    private String blockchainNetwork;
    
    // AI Analytics
    private double spendingTrend;
    private double incomeTrend;
    private double riskScore;
    private double opportunityScore;
    
    // Transaction Statistics
    private int transactionCount;
    private double averageTransaction;
    private double largestTransaction;
    
    // Payment Methods
    @ElementCollection
    private List<String> paymentMethods;
    @ElementCollection
    private Map<String, Double> paymentMethodUsage;
    
    // Security
    private boolean twoFactorEnabled;
    private Date lastLogin;
    
    // Account Information
    private Date createdAt;
    private Date updatedAt;
}
