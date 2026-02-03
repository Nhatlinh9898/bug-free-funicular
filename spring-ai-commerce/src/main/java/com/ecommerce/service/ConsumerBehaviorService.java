package com.ecommerce.service;

import com.ecommerce.commerce_ai.ConsumerAI;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ConsumerBehaviorService {
    
    @Autowired
    private ConsumerAI consumerAI;
    
    public Object getConsumerProfile(String userId) {
        return consumerAI.getConsumerProfile(userId);
    }
    
    public Object predictBehavior(String userId, String context) {
        return consumerAI.predictBehavior(userId, context);
    }
    
    public Object getRecommendations(String userId, int count) {
        return consumerAI.getRecommendations(userId, count);
    }
    
    public Object getConsumerSegment(String userId) {
        return consumerAI.getConsumerSegment(userId);
    }
    
    public Object getConsumerAnalytics(String userId) {
        return consumerAI.getConsumerAnalytics(userId);
    }
    
    public Object personalizeContent(String userId, String content) {
        return consumerAI.personalizeContent(userId, content);
    }
    
    public Object predictCustomerValue(String userId) {
        return consumerAI.predictCustomerValue(userId);
    }
    
    public Object predictChurn(String userId) {
        return consumerAI.predictChurn(userId);
    }
}
