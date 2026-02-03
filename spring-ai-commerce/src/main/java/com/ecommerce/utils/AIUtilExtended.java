package com.ecommerce.utils;

import com.ecommerce.commerce_ai.MarketAI;
import com.ecommerce.commerce_ai.InsuranceAI;
import com.ecommerce.commerce_ai.ContractAI;
import com.ecommerce.commerce_ai.ConsumerAI;
import com.ecommerce.commerce_ai.BusinessAI;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class AIUtilExtended {
    
    @Autowired
    private MarketAI marketAI;
    
    @Autowired
    private InsuranceAI insuranceAI;
    
    @Autowired
    private ContractAI contractAI;
    
    @Autowired
    private ConsumerAI consumerAI;
    
    @Autowired
    private BusinessAI businessAI;
    
    public Object getMarketTrends() {
        return marketAI.getMarketTrends();
    }
    
    public Object getMarketSentiment() {
        return marketAI.getMarketSentiment();
    }
    
    public Object predictMarket(String productId, int days) {
        return marketAI.predictMarket(productId, days);
    }
    
    public Object getCompetitorAnalysis() {
        return marketAI.getCompetitorAnalysis();
    }
    
    public Object getCustomerSegments() {
        return marketAI.getCustomerSegments();
    }
    
    public Object getMarketRecommendations(String productId, int count) {
        return marketAI.getMarketRecommendations(productId, count);
    }
    
    public Object createInsurance(String userId, String type, double coverage) {
        return insuranceAI.createInsurance(userId, type, coverage);
    }
    
    public Object getInsurance(String insuranceId) {
        return insuranceAI.getInsurance(insuranceId);
    }
    
    public Object createClaim(String insuranceId, String description, double amount) {
        return insuranceAI.createClaim(insuranceId, description, amount);
    }
    
    public Object predictRisk(String userId, String type) {
        return insuranceAI.predictRisk(userId, type);
    }
    
    public Object createContract(String type, String terms) {
        return contractAI.createContract(type, terms);
    }
    
    public Object getContract(String contractId) {
        return contractAI.getContract(contractId);
    }
    
    public Object validateContract(String terms) {
        return contractAI.validateContract(terms);
    }
    
    public Object optimizeContract(String terms) {
        return contractAI.optimizeContract(terms);
    }
    
    public Object getConsumerProfile(String userId) {
        return consumerAI.getConsumerProfile(userId);
    }
    
    public Object predictBehavior(String userId, String context) {
        return consumerAI.predictBehavior(userId, context);
    }
    
    public Object getRecommendations(String userId, int count) {
        return consumerAI.getRecommendations(userId, count);
    }
    
    public Object createBusiness(String name, String country, String industry) {
        return businessAI.createBusiness(name, country, industry);
    }
    
    public Object getBusiness(String businessId) {
        return businessAI.getBusiness(businessId);
    }
    
    public Object expandBusiness(String businessId, String targetCountry) {
        return businessAI.expandBusiness(businessId, targetCountry);
    }
    
    public Object optimizeOperations(String businessId) {
        return businessAI.optimizeOperations(businessId);
    }
    
    public Object analyzeRisk(String businessId) {
        return businessAI.analyzeRisk(businessId);
    }
}
