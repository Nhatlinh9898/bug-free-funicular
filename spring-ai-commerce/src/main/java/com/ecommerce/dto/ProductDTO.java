package com.ecommerce.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductDTO {
    private String id;
    private String name;
    private String description;
    private String category;
    private String brand;
    private double price;
    private int stock;
    private String imageUrl;
    private String blockchainId;
    
    // Analytics
    private double averageRating;
    private int ratingCount;
    private double conversionRate;
    private double demandScore;
    
    // Inventory
    private int alertThreshold;
    private int reorderQuantity;
    private String supplierId;
    private Date lastUpdated;
    
    // AI Recommendations
    @ElementCollection
    private List<String> relatedProducts;
    @ElementCollection
    private Map<String, Double> compatibilityScores;
    
    // Attributes
    @ElementCollection
    private Map<String, String> attributes;
    
    // Reviews
    @ElementCollection
    private List<String> reviewIds;
    
    // Sales History
    @ElementCollection
    private Map<String, Integer> salesHistory;
    
    // Inventory Forecast
    private int forecastedDemand;
    private int forecastedStock;
    private Date forecastDate;
    
    // Blockchain Information
    private String smartContractAddress;
    private String transactionHash;
    private Date lastBlockchainUpdate;
}
