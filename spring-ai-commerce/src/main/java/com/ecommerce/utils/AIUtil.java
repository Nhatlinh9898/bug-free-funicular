package com.ecommerce.utils;

import com.ecommerce.commerce_ai.RecommendationAI;
import com.ecommerce.commerce_ai.FraudDetectionAI;
import com.ecommerce.commerce_ai.LogisticsAI;
import com.ecommerce.commerce_ai.ChatbotAI;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class AIUtil {
    
    @Autowired
    private RecommendationAI recommendationAI;
    
    @Autowired
    private FraudDetectionAI fraudDetectionAI;
    
    @Autowired
    private LogisticsAI logisticsAI;
    
    @Autowired
    private ChatbotAI chatbotAI;
    
    public Object getRecommendations(String userId) {
        return recommendationAI.getRecommendations(userId);
    }
    
    public boolean isFraudulentTransaction(Object transaction) {
        return fraudDetectionAI.isFraudulent(transaction);
    }
    
    public Object optimizeLogistics(Object order) {
        return logisticsAI.optimizeRoute(order);
    }
    
    public Object getChatbotResponse(String message) {
        return chatbotAI.getResponse(message);
    }
    
    public Object analyzeCustomerBehavior(String userId) {
        return recommendationAI.analyzeBehavior(userId);
    }
    
    public Object predictInventory(Object product) {
        return logisticsAI.predictDemand(product);
    }
    
    public Object detectAnomalies(Object data) {
        return fraudDetectionAI.detectAnomalies(data);
    }
    
    public Object generateContent(String prompt) {
        return chatbotAI.generateContent(prompt);
    }
}
