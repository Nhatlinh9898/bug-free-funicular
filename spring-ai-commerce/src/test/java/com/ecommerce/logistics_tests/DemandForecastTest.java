package com.ecommerce.logistics_tests;

import com.ecommerce.logistics.DemandForecastAI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class DemandForecastTest {
    
    private DemandForecastAI demandForecastAI;
    
    @BeforeEach
    void setUp() {
        demandForecastAI = new DemandForecastAI();
    }
    
    @Test
    void testForecastDemand() {
        Map<String, Object> forecastRequest = new HashMap<>();
        forecastRequest.put("productId", "product-001");
        forecastRequest.put("timePeriod", "weekly");
        forecastRequest.put("region", "north");
        
        Map<String, Object> result = demandForecastAI.forecastDemand(forecastRequest);
        
        assertNotNull(result);
        assertTrue(result.containsKey("forecast"));
        assertTrue(result.containsKey("recommendations"));
        assertTrue(result.containsKey("confidenceScore"));
    }
    
    @Test
    void testGetDemandForecast() {
        Map<String, Object> forecastRequest = new HashMap<>();
        forecastRequest.put("productId", "product-001");
        forecastRequest.put("timePeriod", "weekly");
        forecastRequest.put("region", "north");
        
        demandForecastAI.forecastDemand(forecastRequest);
        
        Map<String, Object> forecast = demandForecastAI.getDemandForecast("product-001");
        
        assertNotNull(forecast);
        assertTrue(forecast.containsKey("expectedDemand"));
        assertTrue(forecast.containsKey("seasonalTrends"));
        assertTrue(forecast.containsKey("marketConditions"));
        assertTrue(forecast.containsKey("competitionImpact"));
    }
    
    @Test
    void testGenerateDemandForecast() {
        Map<String, Object> forecast = demandForecastAI.generateDemandForecast("product-001", "weekly", "north");
        
        assertNotNull(forecast);
        assertTrue(forecast.containsKey("expectedDemand"));
        assertTrue(forecast.containsKey("seasonalTrends"));
        assertTrue(forecast.containsKey("marketConditions"));
        assertTrue(forecast.containsKey("competitionImpact"));
    }
    
    @Test
    void testGenerateInventoryRecommendations() {
        Map<String, Object> forecast = new HashMap<>();
        forecast.put("expectedDemand", 1000.0);
        
        Map<String, Object> recommendations = demandForecastAI.generateInventoryRecommendations(forecast);
        
        assertNotNull(recommendations);
        assertTrue(recommendations.containsKey("orderQuantity"));
        assertTrue(recommendations.containsKey("safetyStock"));
        assertTrue(recommendations.containsKey("reorderPoint"));
    }
    
    @Test
    void testCalculateConfidenceScore() {
        Map<String, Object> forecast = new HashMap<>();
        forecast.put("expectedDemand", 1000.0);
        
        double score = demandForecastAI.calculateConfidenceScore(forecast);
        
        assertTrue(score >= 0 && score <= 1);
    }
    
    @Test
    void testAnalyzeSupplyChainImpact() {
        Map<String, Object> result = demandForecastAI.analyzeSupplyChainImpact("product-001");
        
        assertNotNull(result);
        assertTrue(result.containsKey("impact"));
        assertTrue(result.containsKey("recommendations"));
    }
    
    @Test
    void testOptimizeInventory() {
        Map<String, Object> result = demandForecastAI.optimizeInventory("product-001");
        
        assertNotNull(result);
        assertTrue(result.containsKey("currentStatus"));
        assertTrue(result.containsKey("recommendations"));
        assertTrue(result.containsKey("improvements"));
    }
    
    @Test
    void testCalculateExpectedDemand() {
        double demand = demandForecastAI.calculateExpectedDemand("product-001", "weekly", "north");
        
        assertTrue(demand >= 0);
    }
    
    @Test
    void testIdentifySeasonalTrends() {
        Map<String, Object> trends = demandForecastAI.identifySeasonalTrends("product-001", "weekly");
        
        assertNotNull(trends);
    }
    
    @Test
    void testAnalyzeMarketConditions() {
        Map<String, Object> conditions = demandForecastAI.analyzeMarketConditions("north");
        
        assertNotNull(conditions);
    }
    
    @Test
    void testAnalyzeCompetitionImpact() {
        Map<String, Object> impact = demandForecastAI.analyzeCompetitionImpact("product-001", "north");
        
        assertNotNull(impact);
    }
}
