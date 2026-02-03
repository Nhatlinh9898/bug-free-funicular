package com.ecommerce.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import javax.persistence.*;
import java.util.*;

@Data
@Entity
@Table(name = "businesses")
@NoArgsConstructor
@AllArgsConstructor
public class Business {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private String id;
    
    private String name;
    private String description;
    private String category;
    private String industry;
    
    private double revenue;
    private double expenses;
    private double profit;
    
    @ElementCollection
    private Map<String, Double> revenueHistory = new HashMap<>();
    
    @ElementCollection
    private Map<String, Double> expenseHistory = new HashMap<>();
    
    @ElementCollection
    private Map<String, Integer> customerMetrics = new HashMap<>();
    
    @ElementCollection
    private Map<String, Double> marketShare = new HashMap<>();
    
    @ElementCollection
    private List<String> competitors = new ArrayList<>();
    
    @ElementCollection
    private List<String> targetMarkets = new ArrayList<>();
    
    private double growthRate;
    private double marketGrowthRate;
    private double customerAcquisitionCost;
    private double customerLifetimeValue;
    
    private Date createdAt;
    private Date updatedAt;
    
    // AI-powered analytics
    private double forecastedRevenue;
    private double forecastedProfit;
    private double riskScore;
    private double opportunityScore;
    
    // Blockchain integration
    private String blockchainId;
    private String smartContractAddress;
    
    public void updateRevenue(double amount) {
        revenue += amount;
        revenueHistory.put(new Date().toString(), revenue);
        updateMetrics();
    }
    
    public void updateExpenses(double amount) {
        expenses += amount;
        expenseHistory.put(new Date().toString(), expenses);
        updateMetrics();
    }
    
    public void updateCustomerMetric(String metric, int value) {
        customerMetrics.put(metric, value);
        updateMetrics();
    }
    
    public void updateMarketShare(String market, double share) {
        marketShare.put(market, share);
        updateMetrics();
    }
    
    public void addCompetitor(String competitorId) {
        competitors.add(competitorId);
    }
    
    public void addTargetMarket(String marketId) {
        targetMarkets.add(marketId);
    }
    
    private void updateMetrics() {
        updateGrowthRate();
        updateProfit();
        updateRiskScore();
        updateOpportunityScore();
    }
    
    private void updateGrowthRate() {
        // Calculate growth rate based on historical data
    }
    
    private void updateProfit() {
        profit = revenue - expenses;
    }
    
    private void updateRiskScore() {
        // Calculate risk score based on various factors
    }
    
    private void updateOpportunityScore() {
        // Calculate opportunity score based on market analysis
    }
}
