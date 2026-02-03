package com.ecommerce.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.ecommerce.commerce_ai.RecommendationAI;
import com.ecommerce.commerce_ai.FraudDetectionAI;
import com.ecommerce.commerce_ai.LogisticsAI;
import com.ecommerce.commerce_ai.ChatbotAI;
import com.ecommerce.utils.AIUtil;

@Configuration
public class AIConfig {
    
    // Recommendation AI Configuration
    @Value("${ai.recommendation.model.path:models/recommendation}")
    private String recommendationModelPath;
    
    @Value("${ai.recommendation.max.request.size:1048576}")
    private long recommendationMaxRequestSize;
    
    @Value("${ai.recommendation.processing.timeout:30000}")
    private int recommendationTimeout;
    
    @Value("${ai.recommendation.memory.limit:512}")
    private int recommendationMemoryLimit;
    
    @Value("${ai.recommendation.update.interval:3600000}")
    private int recommendationUpdateInterval;
    
    // Fraud Detection AI Configuration
    @Value("${ai.fraud.model.path:models/fraud}")
    private String fraudModelPath;
    
    @Value("${ai.fraud.max.request.size:524288}")
    private long fraudMaxRequestSize;
    
    @Value("${ai.fraud.processing.timeout:10000}")
    private int fraudTimeout;
    
    @Value("${ai.fraud.memory.limit:256}")
    private int fraudMemoryLimit;
    
    @Value("${ai.fraud.update.interval:1800000}")
    private int fraudUpdateInterval;
    
    // Logistics AI Configuration
    @Value("${ai.logistics.model.path:models/logistics}")
    private String logisticsModelPath;
    
    @Value("${ai.logistics.max.request.size:2097152}")
    private long logisticsMaxRequestSize;
    
    @Value("${ai.logistics.processing.timeout:60000}")
    private int logisticsTimeout;
    
    @Value("${ai.logistics.memory.limit:1024}")
    private int logisticsMemoryLimit;
    
    @Value("${ai.logistics.update.interval:7200000}")
    private int logisticsUpdateInterval;
    
    // Chatbot AI Configuration
    @Value("${ai.chatbot.model.path:models/chatbot}")
    private String chatbotModelPath;
    
    @Value("${ai.chatbot.max.request.size:1048576}")
    private long chatbotMaxRequestSize;
    
    @Value("${ai.chatbot.processing.timeout:5000}")
    private int chatbotTimeout;
    
    @Value("${ai.chatbot.memory.limit:512}")
    private int chatbotMemoryLimit;
    
    @Value("${ai.chatbot.update.interval:300000}")
    private int chatbotUpdateInterval;
    
    @Bean
    public RecommendationAI recommendationAI() {
        RecommendationAI ai = new RecommendationAI();
        ai.setModelPath(recommendationModelPath);
        ai.setMaxRequestSize(recommendationMaxRequestSize);
        ai.setTimeout(recommendationTimeout);
        ai.setMemoryLimit(recommendationMemoryLimit);
        ai.setUpdateInterval(recommendationUpdateInterval);
        return ai;
    }

    @Bean
    public FraudDetectionAI fraudDetectionAI() {
        FraudDetectionAI ai = new FraudDetectionAI();
        ai.setModelPath(fraudModelPath);
        ai.setMaxRequestSize(fraudMaxRequestSize);
        ai.setTimeout(fraudTimeout);
        ai.setMemoryLimit(fraudMemoryLimit);
        ai.setUpdateInterval(fraudUpdateInterval);
        return ai;
    }

    @Bean
    public LogisticsAI logisticsAI() {
        LogisticsAI ai = new LogisticsAI();
        ai.setModelPath(logisticsModelPath);
        ai.setMaxRequestSize(logisticsMaxRequestSize);
        ai.setTimeout(logisticsTimeout);
        ai.setMemoryLimit(logisticsMemoryLimit);
        ai.setUpdateInterval(logisticsUpdateInterval);
        return ai;
    }

    @Bean
    public ChatbotAI chatbotAI() {
        ChatbotAI ai = new ChatbotAI();
        ai.setModelPath(chatbotModelPath);
        ai.setMaxRequestSize(chatbotMaxRequestSize);
        ai.setTimeout(chatbotTimeout);
        ai.setMemoryLimit(chatbotMemoryLimit);
        ai.setUpdateInterval(chatbotUpdateInterval);
        return ai;
    }

    @Bean
    public AIUtil aiUtil() {
        return new AIUtil();
    }

    @Bean
    public void initializeAI() {
        // Initialize AI models
        recommendationAI().initialize();
        fraudDetectionAI().initialize();
        logisticsAI().initialize();
        chatbotAI().initialize();
    }

    @Bean
    public void scheduleAIUpdates() {
        // Schedule model updates
        recommendationAI().scheduleUpdates();
        fraudDetectionAI().scheduleUpdates();
        logisticsAI().scheduleUpdates();
        chatbotAI().scheduleUpdates();
    }
}
        ai.setMemoryLimit(memoryLimit);
        return ai;
    }

    @Bean
    public ChatbotAI chatbotAI() {
        ChatbotAI ai = new ChatbotAI();
        ai.setModelPath(modelPath + "/chatbot");
        ai.setMaxRequestSize(maxRequestSize);
        ai.setTimeout(processingTimeout);
        ai.setMemoryLimit(memoryLimit);
        return ai;
    }
}
