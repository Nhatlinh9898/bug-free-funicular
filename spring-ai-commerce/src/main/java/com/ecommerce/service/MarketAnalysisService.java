package com.ecommerce.service;

import com.ecommerce.commerce_ai.MarketAI;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class MarketAnalysisService {
    
    @Autowired
    private MarketAI marketAI;
    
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
    
    public Object getMarketAnalytics() {
        return marketAI.getMarketAnalytics();
    }
    
    public Object setMarketAlert(String metric, double threshold) {
        return marketAI.setMarketAlert(metric, threshold);
    }
}
