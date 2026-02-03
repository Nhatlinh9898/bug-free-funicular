package com.ecommerce.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import javax.persistence.*;
import java.util.*;

@Data
@Entity
@Table(name = "carts")
@NoArgsConstructor
@AllArgsConstructor
public class Cart {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private String id;
    
    private String userId;
    
    @ElementCollection
    private Map<String, Integer> items = new HashMap<>();
    
    @ElementCollection
    private Map<String, Double> prices = new HashMap<>();
    
    @ElementCollection
    private Map<String, Integer> quantities = new HashMap<>();
    
    private double subtotal;
    private double tax;
    private double shipping;
    private double total;
    
    private String couponCode;
    private double discount;
    
    private boolean checkedOut;
    private Date lastUpdated;
    
    // AI-powered recommendations
    @ElementCollection
    private List<String> recommendedItems = new ArrayList<>();
    
    @ElementCollection
    private Map<String, Double> compatibilityScores = new HashMap<>();
    
    // Blockchain integration
    private String blockchainId;
    private String smartContractAddress;
    
    public void addItem(String productId, int quantity) {
        items.put(productId, quantity);
        updateTotals();
    }
    
    public void updateItem(String productId, int quantity) {
        items.put(productId, quantity);
        updateTotals();
    }
    
    public void removeItem(String productId) {
        items.remove(productId);
        updateTotals();
    }
    
    public void updateTotals() {
        subtotal = calculateSubtotal();
        tax = calculateTax();
        shipping = calculateShipping();
        total = subtotal + tax + shipping - discount;
    }
    
    private double calculateSubtotal() {
        return items.entrySet().stream()
                .mapToDouble(entry -> prices.getOrDefault(entry.getKey(), 0.0) * entry.getValue())
                .sum();
    }
    
    private double calculateTax() {
        return subtotal * 0.1; // 10% tax rate
    }
    
    private double calculateShipping() {
        return subtotal > 100 ? 0 : 10; // Free shipping for orders over $100
    }
    
    public void addRecommendedItem(String productId, double score) {
        recommendedItems.add(productId);
        compatibilityScores.put(productId, score);
    }
    
    public void applyCoupon(String code, double discount) {
        couponCode = code;
        this.discount = discount;
        updateTotals();
    }
    
    public void checkout() {
        checkedOut = true;
        lastUpdated = new Date();
    }
}
