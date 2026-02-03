package com.ecommerce.service;

import com.ecommerce.commerce_ai.BusinessAI;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class GlobalBusinessService {
    
    @Autowired
    private BusinessAI businessAI;
    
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
    
    public Object getBusinessAnalytics(String businessId) {
        return businessAI.getBusinessAnalytics(businessId);
    }
    
    public Object optimizeTax(String businessId) {
        return businessAI.optimizeTax(businessId);
    }
    
    public Object optimizeResources(String businessId) {
        return businessAI.optimizeResources(businessId);
    }
    
    public Object analyzeRisk(String businessId) {
        return businessAI.analyzeRisk(businessId);
    }
    
    public Object analyzeMarketEntry(String businessId, String targetCountry) {
        return businessAI.analyzeMarketEntry(businessId, targetCountry);
    }
}
