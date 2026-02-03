package com.ecommerce.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import javax.persistence.*;
import java.util.*;

@Data
@Entity
@Table(name = "products")
@NoArgsConstructor
@AllArgsConstructor
public class Product {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private String id;
    
    private String name;
    private String description;
    private double price;
    private int stock;
    private String category;
    private String brand;
    private String sku;
    
    @ElementCollection
    private List<String> images = new ArrayList<>();
    
    @ElementCollection
    private Map<String, String> specifications = new HashMap<>();
    
    @ElementCollection
    private List<String> tags = new ArrayList<>();
    
    @ElementCollection
    private Map<String, Double> ratings = new HashMap<>();
    
    @ElementCollection
    private Map<String, Integer> reviews = new HashMap<>();
    
    @ElementCollection
    private List<String> relatedProducts = new ArrayList<>();
    
    private int views;
    private int sales;
    private double averageRating;
    private int ratingCount;
    
    private boolean featured;
    private boolean available;
    private boolean discontinued;
    
    @ElementCollection
    private Map<String, Integer> stockHistory = new HashMap<>();
    
    @ElementCollection
    private Map<String, Integer> salesHistory = new HashMap<>();
    
    private Date createdAt;
    private Date updatedAt;
    
    // AI-powered analytics
    private double demandScore;
    private double popularityScore;
    private double conversionRate;
    private double churnRate;
    private String sentimentScore;
    
    // Blockchain integration
    private String blockchainId;
    private String smartContractAddress;
    
    public void addImage(String imageUrl) {
        images.add(imageUrl);
    }
    
    public void addSpecification(String key, String value) {
        specifications.put(key, value);
    }
    
    public void addTag(String tag) {
        tags.add(tag);
    }
    
    public void addRating(String userId, double rating) {
        ratings.put(userId, rating);
        updateAverageRating();
    }
    
    public void addReview(String userId, int review) {
        reviews.put(userId, review);
    }
    
    public void addRelatedProduct(String productId) {
        relatedProducts.add(productId);
    }
    
    public void updateStock(int quantity) {
        stock += quantity;
        stockHistory.put(new Date().toString(), stock);
    }
    
    public void updateSales(int quantity) {
        sales += quantity;
        salesHistory.put(new Date().toString(), sales);
    }
    
    private void updateAverageRating() {
        double total = ratings.values().stream().mapToDouble(Double::doubleValue).sum();
        averageRating = total / ratings.size();
    }
}
