package com.ecommerce.service;

import com.ecommerce.commerce_ai.InsuranceAI;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class InsuranceService {
    
    @Autowired
    private InsuranceAI insuranceAI;
    
    public Object createInsurance(String userId, String type, double coverage) {
        return insuranceAI.createInsurance(userId, type, coverage);
    }
    
    public Object getInsurance(String insuranceId) {
        return insuranceAI.getInsurance(insuranceId);
    }
    
    public Object createClaim(String insuranceId, String description, double amount) {
        return insuranceAI.createClaim(insuranceId, description, amount);
    }
    
    public Object getUserClaims(String userId) {
        return insuranceAI.getUserClaims(userId);
    }
    
    public Object predictRisk(String userId, String type) {
        return insuranceAI.predictRisk(userId, type);
    }
    
    public Object calculatePremium(String userId) {
        return insuranceAI.calculatePremium(userId);
    }
    
    public Object optimizeCoverage(String userId) {
        return insuranceAI.optimizeCoverage(userId);
    }
    
    public Object getInsuranceAnalytics(String userId) {
        return insuranceAI.getInsuranceAnalytics(userId);
    }
}
