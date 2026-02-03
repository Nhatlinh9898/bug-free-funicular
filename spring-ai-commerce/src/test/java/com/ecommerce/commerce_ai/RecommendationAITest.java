package com.ecommerce.commerce_ai;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RecommendationAITest {
    
    @InjectMocks
    private RecommendationAI recommendationAI;
    
    private List<String> testProducts;
    
    @BeforeEach
    public void setUp() {
        testProducts = new ArrayList<>();
        testProducts.add("product1");
        testProducts.add("product2");
        testProducts.add("product3");
    }
    
    @Test
    public void testGetRecommendations() {
        List<String> recommendations = recommendationAI.getRecommendations("user123");
        
        assertNotNull(recommendations);
        assertFalse(recommendations.isEmpty());
    }
    
    @Test
    public void testUpdatePreferences() {
        recommendationAI.updatePreferences("user123", "product123", 0.8);
        
        verify(recommendationAI, times(1)).updateProductScores("product123", 0.8);
    }
    
    @Test
    public void testAnalyzeBehavior() {
        Map<String, Double> behavior = recommendationAI.analyzeBehavior("user123");
        
        assertNotNull(behavior);
        assertTrue(behavior.containsKey("purchaseFrequency"));
        assertTrue(behavior.containsKey("averageSpend"));
        assertTrue(behavior.containsKey("categoryPreference"));
    }
    
    @Test
    public void testCalculateSimilarityScores() {
        double[] userVector = {1.0, 0.8, 0.6, 0.4, 0.2};
        Map<String, Double> scores = recommendationAI.calculateSimilarityScores(userVector);
        
        assertNotNull(scores);
    }
    
    @Test
    public void testUpdateProductScores() {
        recommendationAI.updateProductScores("product123", 0.8);
        
        verify(recommendationAI, times(1)).updateRelatedProducts("product123");
    }
    
    @Test
    public void testUpdateRelatedProducts() {
        recommendationAI.updateRelatedProducts("product123");
        
        verify(recommendationAI, times(1)).updateRelatedProducts("product123");
    }
    
    @Test
    public void testCalculateMetrics() {
        double frequency = recommendationAI.calculatePurchaseFrequency("user123");
        double spend = recommendationAI.calculateAverageSpend("user123");
        double preference = recommendationAI.calculateCategoryPreference("user123");
        
        assertTrue(frequency >= 0);
        assertTrue(spend >= 0);
        assertTrue(preference >= 0);
    }
}
