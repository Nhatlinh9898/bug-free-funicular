package com.ecommerce.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {
    private String id;
    private String username;
    private String email;
    private String name;
    private String role;
    private String avatar;
    private boolean enabled;
    private boolean twoFactorEnabled;
    private String blockchainId;
    private Date lastLogin;
    
    // Analytics
    private double customerLifetimeValue;
    private int averageSessionDuration;
    private int purchaseFrequency;
    private double averageOrderValue;
    
    // Preferences
    @ElementCollection
    private List<String> categories;
    @ElementCollection
    private List<String> brands;
    @ElementCollection
    private List<String> priceRanges;
    
    // AI Recommendations
    @ElementCollection
    private List<String> recommendedProducts;
    @ElementCollection
    private Map<String, Double> productScores;
    
    // Wallet Information
    private String walletId;
    private double balance;
    private String currency;
    
    // Cart Information
    private String cartId;
    private double cartTotal;
    private int cartItemCount;
    
    // Learning Information
    @ElementCollection
    private List<String> enrolledCourses;
    @ElementCollection
    private Map<String, Integer> courseProgress;
    
    // Business Information
    private String businessId;
    private String businessRole;
    
    // Security Information
    private String token;
    private Date tokenExpiration;
}
