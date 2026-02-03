package com.ecommerce.business_management;

import com.ecommerce.verification.monitoring.analytics.AnalyticsLog;
import lombok.Data;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class FinancialTrackingAI {
    
    private final Map<String, FinancialMetrics> metricsCache = new ConcurrentHashMap<>();
    private final Map<String, FinancialTrend> trendCache = new ConcurrentHashMap<>();
    
    public Map<String, Object> trackFinancialPerformance(Business business) {
        FinancialMetrics metrics = getFinancialMetrics(business);
        
        return Map.of(
            "revenue", metrics.getRevenue(),
            "expenses", metrics.getExpenses(),
            "profit", metrics.getProfit(),
            "cashFlow", metrics.getCashFlow(),
            "financialHealth", metrics.getFinancialHealth(),
            "trends", getFinancialTrends(business)
        );
    }
    
    public Map<String, Object> getFinancialTrends(Business business) {
        FinancialTrend trend = getFinancialTrend(business);
        
        return Map.of(
            "revenueTrend", trend.getRevenueTrend(),
            "expenseTrend", trend.getExpenseTrend(),
            "profitTrend", trend.getProfitTrend(),
            "cashFlowTrend", trend.getCashFlowTrend(),
            "healthTrend", trend.getHealthTrend()
        );
    }
    
    private FinancialMetrics getFinancialMetrics(Business business) {
        return metricsCache.computeIfAbsent(business.getId(), id -> {
            FinancialMetrics metrics = new FinancialMetrics();
            metrics.setBusinessId(business.getId());
            metrics.setRevenue(business.getCurrentRevenue());
            metrics.setExpenses(business.getOperatingCosts());
            metrics.setProfit(calculateProfit(business));
            metrics.setCashFlow(calculateCashFlow(business));
            metrics.setFinancialHealth(calculateFinancialHealth(business));
            return metrics;
        });
    }
    
    private FinancialTrend getFinancialTrend(Business business) {
        return trendCache.computeIfAbsent(business.getId(), id -> {
            FinancialTrend trend = new FinancialTrend();
            trend.setBusinessId(business.getId());
            trend.setRevenueTrend(calculateRevenueTrend(business));
            trend.setExpenseTrend(calculateExpenseTrend(business));
            trend.setProfitTrend(calculateProfitTrend(business));
            trend.setCashFlowTrend(calculateCashFlowTrend(business));
            trend.setHealthTrend(calculateHealthTrend(business));
            return trend;
        });
    }
    
    private double calculateProfit(Business business) {
        return business.getCurrentRevenue() - business.getOperatingCosts();
    }
    
    private double calculateCashFlow(Business business) {
        return business.getCurrentRevenue() - business.getOperatingCosts() - business.getCapitalExpenditures();
    }
    
    private double calculateFinancialHealth(Business business) {
        return (business.getProfit() * 0.4 +
                business.getCashFlow() * 0.3 +
                business.getRevenue() * 0.3);
    }
    
    private double calculateRevenueTrend(Business business) {
        return (business.getCurrentRevenue() - business.getPreviousRevenue()) / business.getPreviousRevenue() * 100;
    }
    
    private double calculateExpenseTrend(Business business) {
        return (business.getOperatingCosts() - business.getPreviousCosts()) / business.getPreviousCosts() * 100;
    }
    
    private double calculateProfitTrend(Business business) {
        return (business.getProfit() - business.getPreviousProfit()) / business.getPreviousProfit() * 100;
    }
    
    private double calculateCashFlowTrend(Business business) {
        return (business.getCashFlow() - business.getPreviousCashFlow()) / business.getPreviousCashFlow() * 100;
    }
    
    private double calculateHealthTrend(Business business) {
        return (business.getFinancialHealth() - business.getPreviousHealth()) / business.getPreviousHealth() * 100;
    }
    
    @Data
    public static class FinancialMetrics {
        private String businessId;
        private double revenue;
        private double expenses;
        private double profit;
        private double cashFlow;
        private double financialHealth;
        private Instant lastUpdated;
    }
    
    @Data
    public static class FinancialTrend {
        private String businessId;
        private double revenueTrend;
        private double expenseTrend;
        private double profitTrend;
        private double cashFlowTrend;
        private double healthTrend;
        private Instant lastUpdated;
    }
}
