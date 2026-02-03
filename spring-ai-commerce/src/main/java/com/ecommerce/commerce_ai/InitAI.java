package com.ecommerce.commerce_ai;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class InitAI implements CommandLineRunner {
    
    @Autowired
    private AIUtil aiUtil;
    
    @Override
    public void run(String... args) throws Exception {
        // Initialize market analysis models
        initMarketModels();
        
        // Initialize insurance models
        initInsuranceModels();
        
        // Initialize contract models
        initContractModels();
        
        // Initialize consumer behavior models
        initConsumerModels();
        
        // Initialize business analysis models
        initBusinessModels();
    }
    
    private void initMarketModels() {
        // Initialize market trend analysis model
        Map<String, Object> params = new HashMap<>();
        params.put("type", "trend_analysis");
        aiUtil.processMarketAnalysis("trends", params);
        
        // Initialize sentiment analysis model
        params.put("type", "sentiment_analysis");
        aiUtil.processMarketAnalysis("sentiment", params);
        
        // Initialize prediction model
        params.put("productId", "123");
        params.put("days", 7);
        aiUtil.processMarketAnalysis("prediction", params);
    }
    
    private void initInsuranceModels() {
        // Initialize risk assessment model
        Map<String, Object> params = new HashMap<>();
        params.put("type", "risk_assessment");
        aiUtil.processInsuranceAnalysis("risk", params);
        
        // Initialize premium calculation model
        params.put("userId", "user123");
        aiUtil.processInsuranceAnalysis("premium", params);
        
        // Initialize coverage optimization model
        aiUtil.processInsuranceAnalysis("optimize", params);
    }
    
    private void initContractModels() {
        // Initialize contract validation model
        Map<String, Object> params = new HashMap<>();
        params.put("type", "contract_validation");
        aiUtil.processContractAnalysis("validate", params);
        
        // Initialize contract optimization model
        aiUtil.processContractAnalysis("optimize", params);
    }
    
    private void initConsumerModels() {
        // Initialize behavior prediction model
        Map<String, Object> params = new HashMap<>();
        params.put("userId", "user123");
        params.put("context", "shopping");
        aiUtil.processConsumerAnalysis("behavior", params);
        
        // Initialize recommendation model
        params.put("count", 5);
        aiUtil.processConsumerAnalysis("recommend", params);
    }
    
    private void initBusinessModels() {
        // Initialize market entry analysis model
        Map<String, Object> params = new HashMap<>();
        params.put("businessId", "business123");
        params.put("targetCountry", "US");
        aiUtil.processBusinessAnalysis("market", params);
        
        // Initialize risk analysis model
        aiUtil.processBusinessAnalysis("risk", params);
    }
}
