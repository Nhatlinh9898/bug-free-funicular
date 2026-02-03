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
public class ChatbotAITest {
    
    @InjectMocks
    private ChatbotAI chatbotAI;
    
    private String testMessage;
    private List<String> testResponses;
    
    @BeforeEach
    public void setUp() {
        testMessage = "Hello";
        testResponses = new ArrayList<>();
        testResponses.add("Hi there!");
        testResponses.add("How can I help you today?");
    }
    
    @Test
    public void testProcessMessage() {
        String response = chatbotAI.processMessage(testMessage);
        
        assertNotNull(response);
        assertFalse(response.isEmpty());
    }
    
    @Test
    public void testGenerateResponse() {
        String response = chatbotAI.generateResponse(testMessage);
        
        assertNotNull(response);
        assertFalse(response.isEmpty());
    }
    
    @Test
    public void testGetIntent() {
        String intent = chatbotAI.getIntent(testMessage);
        
        assertNotNull(intent);
        assertFalse(intent.isEmpty());
    }
    
    @Test
    public void testUpdateConversation() {
        chatbotAI.updateConversation("user123", testMessage);
        
        verify(chatbotAI, times(1)).processMessage(testMessage);
    }
    
    @Test
    public void testGetConversationHistory() {
        List<String> history = chatbotAI.getConversationHistory("user123");
        
        assertNotNull(history);
    }
    
    @Test
    public void testAnalyzeSentiment() {
        double sentiment = chatbotAI.analyzeSentiment(testMessage);
        
        assertTrue(sentiment >= -1 && sentiment <= 1);
    }
    
    @Test
    public void testGetUserMetrics() {
        Map<String, Double> metrics = chatbotAI.getUserMetrics("user123");
        
        assertNotNull(metrics);
        assertTrue(metrics.containsKey("engagementRate"));
        assertTrue(metrics.containsKey("responseTime"));
        assertTrue(metrics.containsKey("satisfactionScore"));
    }
    
    @Test
    public void testCalculateMetrics() {
        double rate = chatbotAI.calculateEngagementRate("user123");
        double time = chatbotAI.calculateResponseTime("user123");
        double score = chatbotAI.calculateSatisfactionScore("user123");
        
        assertTrue(rate >= 0);
        assertTrue(time >= 0);
        assertTrue(score >= 0);
    }
}
