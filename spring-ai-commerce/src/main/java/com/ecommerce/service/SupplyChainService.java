package com.ecommerce.service;

import com.ecommerce.commerce_ai.SupplyChainAI;
import com.ecommerce.commerce_ai.LogisticsAI;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SupplyChainService {
    
    @Autowired
    private SupplyChainAI supplyChainAI;
    
    @Autowired
    private LogisticsAI logisticsAI;
    
    public Object optimizeSupplyChain() {
        // Optimize supply chain using AI
        return supplyChainAI.optimizeSupplyChain();
    }
    
    public Object predictSupplierPerformance(Object supplierData) {
        // Predict supplier performance
        return supplyChainAI.predictSupplierPerformance(supplierData);
    }
    
    public Object calculateDeliveryScore(Object deliveryData) {
        // Calculate delivery score
        return supplyChainAI.calculateDeliveryScore(deliveryData);
    }
    
    public Object calculateQualityScore(Object qualityData) {
        // Calculate quality score
        return supplyChainAI.calculateQualityScore(qualityData);
    }
    
    public Object optimizeRoutes(Object routeData) {
        // Optimize delivery routes
        return logisticsAI.optimizeRoute(routeData);
    }
    
    public Object predictDemand(Object productData) {
        // Predict demand using logistics AI
        return logisticsAI.predictDemand(productData);
    }
    
    public Object getSupplyChainAnalytics() {
        // Get supply chain analytics
        Map<String, Object> analytics = new HashMap<>();
        analytics.put("supplierPerformance", supplyChainAI.getSupplierPerformance());
        analytics.put("deliveryMetrics", supplyChainAI.getDeliveryMetrics());
        analytics.put("qualityMetrics", supplyChainAI.getQualityMetrics());
        analytics.put("routeOptimization", logisticsAI.getRouteOptimization());
        return analytics;
    }
    
    public Object updateSupplyChainData(Object data) {
        // Update supply chain data
        supplyChainAI.updateData(data);
        return "Data updated successfully";
    }
    
    public Object getSupplyChainStatus() {
        // Get supply chain status
        return supplyChainAI.getStatus();
    }
}
