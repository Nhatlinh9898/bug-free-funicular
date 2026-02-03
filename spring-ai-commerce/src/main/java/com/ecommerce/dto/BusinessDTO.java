package com.ecommerce.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BusinessDTO {
    private String id;
    private String name;
    private String description;
    private String category;
    private String industry;
    
    // Financial Metrics
    private double revenue;
    private double expenses;
    private double profit;
    
    // Analytics
    @ElementCollection
    private Map<String, Double> revenueHistory;
    @ElementCollection
    private Map<String, Double> expenseHistory;
    @ElementCollection
    private Map<String, Integer> customerMetrics;
    @ElementCollection
    private Map<String, Double> marketShare;
    
    // AI Analytics
    private double growthRate;
    private double marketGrowthRate;
    private double customerAcquisitionCost;
    private double customerLifetimeValue;
    
    // Relationships
    @ElementCollection
    private List<String> competitors;
    @ElementCollection
    private List<String> targetMarkets;
    
    // Blockchain Information
    private String blockchainId;
    private String smartContractAddress;
    
    // AI Predictions
    private double forecastedRevenue;
    private double forecastedProfit;
    private double riskScore;
    private double opportunityScore;
    
    // Marketing Metrics
    private int websiteVisits;
    private int socialMediaFollowers;
    private double conversionRate;
    
    // Customer Analytics
    @ElementCollection
    private Map<String, Integer> customerDemographics;
    @ElementCollection
    private Map<String, Double> customerSatisfaction;
    
    // Operational Metrics
    private int employees;
    private double employeeSatisfaction;
    private double operationalEfficiency;
    
    // Legal Information
    private String registrationNumber;
    private Date registrationDate;
    private String legalStatus;
}
