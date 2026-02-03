package com.ecommerce.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartDTO {
    private String id;
    private String userId;
    
    // Items
    @ElementCollection
    private List<CartItemDTO> items;
    
    // Totals
    private double subtotal;
    private double tax;
    private double shipping;
    private double total;
    
    // Discounts
    private String couponCode;
    private double discount;
    
    // Status
    private boolean checkedOut;
    private Date lastUpdated;
    
    // AI Recommendations
    @ElementCollection
    private List<String> recommendedItems;
    @ElementCollection
    private Map<String, Double> compatibilityScores;
    
    // Blockchain Information
    private String blockchainId;
    private String smartContractAddress;
    
    // Checkout Information
    private String shippingAddress;
    private String billingAddress;
    private String paymentMethod;
    private String walletId;
    
    // Analytics
    private int itemCount;
    private double averageItemPrice;
    private double cartValueScore;
    
    // Delivery Options
    @ElementCollection
    private List<String> availableShippingMethods;
    @ElementCollection
    private Map<String, Double> shippingCosts;
}
