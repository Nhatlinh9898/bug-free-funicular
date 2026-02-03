package com.ecommerce.service;

import com.ecommerce.commerce_ai.FinanceAI;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class FinanceService {
    
    @Autowired
    private FinanceAI financeAI;
    
    public Object predictInvestmentPerformance(Object investmentData) {
        // Predict investment performance
        return financeAI.predictInvestmentPerformance(investmentData);
    }
    
    public Object optimizePortfolio(Object portfolioData) {
        // Optimize portfolio
        return financeAI.optimizePortfolio(portfolioData);
    }
    
    public Object predictMarketTrends(Object marketData) {
        // Predict market trends
        return financeAI.predictMarketTrends(marketData);
    }
    
    public Object calculateRiskScore(Object riskData) {
        // Calculate risk score
        return financeAI.calculateRiskScore(riskData);
    }
    
    public Object calculatePerformanceScore(Object performanceData) {
        // Calculate performance score
        return financeAI.calculatePerformanceScore(performanceData);
    }
    
    public Object getFinanceAnalytics() {
        // Get finance analytics
        Map<String, Object> analytics = new HashMap<>();
        analytics.put("investmentMetrics", financeAI.getInvestmentMetrics());
        analytics.put("riskMetrics", financeAI.getRiskMetrics());
        analytics.put("performanceMetrics", financeAI.getPerformanceMetrics());
        analytics.put("marketTrends", financeAI.getMarketTrends());
        return analytics;
    }
    
    public Object updateFinanceData(Object data) {
        // Update finance data
        financeAI.updateData(data);
        return "Data updated successfully";
    }
    
    public Object getFinanceStatus() {
        // Get finance status
        return financeAI.getStatus();
    }
}
