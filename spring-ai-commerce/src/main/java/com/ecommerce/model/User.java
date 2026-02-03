package com.ecommerce.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import javax.persistence.*;
import java.util.*;

@Data
@Entity
@Table(name = "users")
@NoArgsConstructor
@AllArgsConstructor
public class User {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private String id;
    
    private String username;
    private String password;
    private String email;
    private String name;
    private String phone;
    private String address;
    
    @ElementCollection
    private Set<String> roles = new HashSet<>();
    
    @ElementCollection
    private Map<String, Integer> preferences = new HashMap<>();
    
    @ElementCollection
    private Map<String, Integer> purchaseHistory = new HashMap<>();
    
    @ElementCollection
    private Map<String, Double> spendingPatterns = new HashMap<>();
    
    @ElementCollection
    private Map<String, Double> engagementMetrics = new HashMap<>();
    
    private boolean enabled = true;
    private boolean twoFactorEnabled = false;
    private String twoFactorSecret;
    
    @ElementCollection
    private List<String> resetTokens = new ArrayList<>();
    
    @ElementCollection
    private List<String> notificationPreferences = new ArrayList<>();
    
    private Date lastLogin;
    private Date createdAt;
    private Date updatedAt;
    
    // AI-powered analytics
    private double purchaseFrequency;
    private double averageOrderValue;
    private double customerLifetimeValue;
    private String preferredCategory;
    private int averageSessionDuration;
    
    // Social media integration
    private String facebookId;
    private String googleId;
    private String appleId;
    
    // Blockchain integration
    private String walletAddress;
    private String blockchainId;
    
    public void addRole(String role) {
        roles.add(role);
    }
    
    public void removeRole(String role) {
        roles.remove(role);
    }
    
    public void addPreference(String category, int score) {
        preferences.put(category, score);
    }
    
    public void addPurchase(String productId, int quantity) {
        purchaseHistory.put(productId, quantity);
    }
    
    public void addSpendingPattern(String category, double amount) {
        spendingPatterns.put(category, amount);
    }
    
    public void addEngagementMetric(String metric, double value) {
        engagementMetrics.put(metric, value);
    }
}
