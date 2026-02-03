package com.ecommerce.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
public class ChatbotAIIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    private static final String TEST_TOKEN = "Bearer test-token";
    private static final String TEST_USER_ID = "user123";
    private static final String TEST_MESSAGE = "Hello, I need help with my order";
    
    @Test
    public void testSendMessage() throws Exception {
        String json = "{\"message\":\"" + TEST_MESSAGE + "\",\"userId\":\"" + TEST_USER_ID + "\"}";
        
        mockMvc.perform(post("/api/ai/chatbot/send")
                .header("Authorization", TEST_TOKEN)
                .contentType("application/json")
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("response").exists());
    }
    
    @Test
    public void testGetConversation() throws Exception {
        mockMvc.perform(get("/api/ai/chatbot/conversation")
                .header("Authorization", TEST_TOKEN)
                .param("userId", TEST_USER_ID))
            .andExpect(status().isOk())
            .andExpect(jsonPath("[0].message").exists());
    }
    
    @Test
    public void testGetContext() throws Exception {
        mockMvc.perform(get("/api/ai/chatbot/context")
                .header("Authorization", TEST_TOKEN)
                .param("userId", TEST_USER_ID))
            .andExpect(status().isOk())
            .andExpect(jsonPath("context").exists());
    }
    
    @Test
    public void testUpdateContext() throws Exception {
        String json = "{\"context\":{\"orderNumber\":\"123\",\"productCategory\":\"Electronics\"}}";
        
        mockMvc.perform(post("/api/ai/chatbot/context")
                .header("Authorization", TEST_TOKEN)
                .contentType("application/json")
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("message").value("Context updated successfully"));
    }
    
    @Test
    public void testGetIntent() throws Exception {
        mockMvc.perform(get("/api/ai/chatbot/intent")
                .header("Authorization", TEST_TOKEN)
                .param("message", TEST_MESSAGE))
            .andExpect(status().isOk())
            .andExpect(jsonPath("intent").exists());
    }
    
    @Test
    public void testGetEntities() throws Exception {
        mockMvc.perform(get("/api/ai/chatbot/entities")
                .header("Authorization", TEST_TOKEN)
                .param("message", TEST_MESSAGE))
            .andExpect(status().isOk())
            .andExpect(jsonPath("entities").isArray());
    }
    
    @Test
    public void testGetSentiment() throws Exception {
        mockMvc.perform(get("/api/ai/chatbot/sentiment")
                .header("Authorization", TEST_TOKEN)
                .param("message", TEST_MESSAGE))
            .andExpect(status().isOk())
            .andExpect(jsonPath("sentiment").exists());
    }
    
    @Test
    public void testGetKnowledgeBase() throws Exception {
        mockMvc.perform(get("/api/ai/chatbot/knowledge")
                .header("Authorization", TEST_TOKEN)
                .param("query", "shipping policy"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("[0].answer").exists());
    }
    
    @Test
    public void testGetHistory() throws Exception {
        mockMvc.perform(get("/api/ai/chatbot/history")
                .header("Authorization", TEST_TOKEN)
                .param("userId", TEST_USER_ID))
            .andExpect(status().isOk())
            .andExpect(jsonPath("[0].timestamp").exists());
    }
    
    @Test
    public void testGetAnalytics() throws Exception {
        mockMvc.perform(get("/api/ai/chatbot/analytics")
                .header("Authorization", TEST_TOKEN)
                .param("userId", TEST_USER_ID))
            .andExpect(status().isOk())
            .andExpect(jsonPath("interactionCount").exists())
            .andExpect(jsonPath("satisfactionScore").exists());
    }
    
    @Test
    public void testGetFeedback() throws Exception {
        mockMvc.perform(get("/api/ai/chatbot/feedback")
                .header("Authorization", TEST_TOKEN)
                .param("userId", TEST_USER_ID))
            .andExpect(status().isOk())
            .andExpect(jsonPath("[0].rating").exists());
    }
    
    @Test
    public void testGetPerformance() throws Exception {
        mockMvc.perform(get("/api/ai/chatbot/performance")
                .header("Authorization", TEST_TOKEN))
            .andExpect(status().isOk())
            .andExpect(jsonPath("responseTime").exists())
            .andExpect(jsonPath("accuracy").exists());
    }
}
