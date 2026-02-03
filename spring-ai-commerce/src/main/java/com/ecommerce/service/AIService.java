package com.ecommerce.service;

import com.ecommerce.commerce_ai.*;
import com.ecommerce.utils.AIUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AIService {
    
    @Autowired
    private RecommendationAI recommendationAI;
    
    @Autowired
    private FraudDetectionAI fraudDetectionAI;
    
    @Autowired
    private LogisticsAI logisticsAI;
    
    @Autowired
    private ChatbotAI chatbotAI;
    
    @Autowired
    private AIUtil aiUtil;
    
    // Product recommendations
    public Object getProductRecommendations(String userId) {
        return aiUtil.getRecommendations(userId);
    }
    
    // Fraud detection
    public Object detectFraud(Object transaction) {
        return aiUtil.isFraudulentTransaction(transaction);
    }
    
    // Logistics optimization
    public Object optimizeLogistics(Object order) {
        return aiUtil.optimizeLogistics(order);
    }
    
    // Chatbot response
    public Object getChatResponse(String message) {
        return aiUtil.getChatbotResponse(message);
    }
    
    // Customer behavior analysis
    public Object analyzeCustomerBehavior(String userId) {
        return aiUtil.analyzeCustomerBehavior(userId);
    }
    
    // Inventory prediction
    public Object predictInventory(Object product) {
        return aiUtil.predictInventory(product);
    }
    
    // Anomaly detection
    public Object detectAnomalies(Object data) {
        return aiUtil.detectAnomalies(data);
    }
    
    // Get AI insights
    public Map<String, Object> getAIInsights() {
        Map<String, Object> insights = new HashMap<>();
        
        // Recommendation insights
        insights.put("recommendation_accuracy", recommendationAI.getAccuracy());
        insights.put("recommendation_count", recommendationAI.getRecommendationCount());
        
        // Fraud detection insights
        insights.put("fraud_detection_rate", fraudDetectionAI.getDetectionRate());
        insights.put("false_positive_rate", fraudDetectionAI.getFalsePositiveRate());
        
        // Logistics insights
        insights.put("route_optimization_rate", logisticsAI.getOptimizationRate());
        insights.put("delivery_prediction_accuracy", logisticsAI.getPredictionAccuracy());
        
        // Chatbot insights
        insights.put("response_time", chatbotAI.getResponseTime());
        insights.put("user_satisfaction", chatbotAI.getUserSatisfaction());
        
        return insights;
    }
    
    // Get AI statistics
    public Map<String, Object> getAISTatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        // Recommendation statistics
        stats.put("total_recommendations", recommendationAI.getTotalRecommendations());
        stats.put("accepted_recommendations", recommendationAI.getAcceptedRecommendations());
        
        // Fraud detection statistics
        stats.put("total_transactions", fraudDetectionAI.getTotalTransactions());
        stats.put("detected_frauds", fraudDetectionAI.getDetectedFrauds());
        
        // Logistics statistics
        stats.put("total_routes", logisticsAI.getTotalRoutes());
        stats.put("optimized_routes", logisticsAI.getOptimizedRoutes());
        
        // Chatbot statistics
        stats.put("total_conversations", chatbotAI.getTotalConversations());
        stats.put("resolved_issues", chatbotAI.getResolvedIssues());
        
        return stats;
    }
    
    // Train AI models
    public void trainModels() {
        recommendationAI.trainModel();
        fraudDetectionAI.trainModel();
        logisticsAI.trainModel();
        chatbotAI.trainModel();
    }
    
    // Update AI models
    public void updateModels() {
        recommendationAI.updateModel();
        fraudDetectionAI.updateModel();
        logisticsAI.updateModel();
        chatbotAI.updateModel();
    }
    
    // Get AI model status
    public Map<String, String> getModelStatus() {
        Map<String, String> status = new HashMap<>();
        status.put("recommendation_status", recommendationAI.getStatus());
        status.put("fraud_detection_status", fraudDetectionAI.getStatus());
        status.put("logistics_status", logisticsAI.getStatus());
        status.put("chatbot_status", chatbotAI.getStatus());
        return status;
    }
    
    // Get AI model metrics
    public Map<String, Map<String, Double>> getModelMetrics() {
        Map<String, Map<String, Double>> metrics = new HashMap<>();
        
        Map<String, Double> recMetrics = new HashMap<>();
        recMetrics.put("accuracy", recommendationAI.getAccuracy());
        recMetrics.put("precision", recommendationAI.getPrecision());
        recMetrics.put("recall", recommendationAI.getRecall());
        metrics.put("recommendation", recMetrics);
        
        Map<String, Double> fraudMetrics = new HashMap<>();
        fraudMetrics.put("detection_rate", fraudDetectionAI.getDetectionRate());
        fraudMetrics.put("false_positive_rate", fraudDetectionAI.getFalsePositiveRate());
        metrics.put("fraud_detection", fraudMetrics);
        
        Map<String, Double> logisticsMetrics = new HashMap<>();
        logisticsMetrics.put("optimization_rate", logisticsAI.getOptimizationRate());
        logisticsMetrics.put("prediction_accuracy", logisticsAI.getPredictionAccuracy());
        metrics.put("logistics", logisticsMetrics);
        
        Map<String, Double> chatbotMetrics = new HashMap<>();
        chatbotMetrics.put("response_time", chatbotAI.getResponseTime());
        chatbotMetrics.put("satisfaction", chatbotAI.getUserSatisfaction());
        metrics.put("chatbot", chatbotMetrics);
        
        return metrics;
    }
}
