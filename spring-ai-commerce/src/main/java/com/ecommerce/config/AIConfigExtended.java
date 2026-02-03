package com.ecommerce.config;

import com.ecommerce.commerce_ai.MarketAI;
import com.ecommerce.commerce_ai.InsuranceAI;
import com.ecommerce.commerce_ai.ContractAI;
import com.ecommerce.commerce_ai.ConsumerAI;
import com.ecommerce.commerce_ai.BusinessAI;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AIConfigExtended {
    
    // Market AI Configuration
    @Value("${ai.market.model.path:models/market}")
    private String marketModelPath;
    
    @Value("${ai.market.max.request.size:1048576}")
    private long marketMaxRequestSize;
    
    @Value("${ai.market.processing.timeout:30000}")
    private int marketTimeout;
    
    @Value("${ai.market.memory.limit:512}")
    private int marketMemoryLimit;
    
    // Insurance AI Configuration
    @Value("${ai.insurance.model.path:models/insurance}")
    private String insuranceModelPath;
    
    @Value("${ai.insurance.max.request.size:524288}")
    private long insuranceMaxRequestSize;
    
    @Value("${ai.insurance.processing.timeout:10000}")
    private int insuranceTimeout;
    
    @Value("${ai.insurance.memory.limit:256}")
    private int insuranceMemoryLimit;
    
    // Contract AI Configuration
    @Value("${ai.contract.model.path:models/contract}")
    private String contractModelPath;
    
    @Value("${ai.contract.max.request.size:2097152}")
    private long contractMaxRequestSize;
    
    @Value("${ai.contract.processing.timeout:60000}")
    private int contractTimeout;
    
    @Value("${ai.contract.memory.limit:1024}")
    private int contractMemoryLimit;
    
    // Consumer AI Configuration
    @Value("${ai.consumer.model.path:models/consumer}")
    private String consumerModelPath;
    
    @Value("${ai.consumer.max.request.size:1048576}")
    private long consumerMaxRequestSize;
    
    @Value("${ai.consumer.processing.timeout:5000}")
    private int consumerTimeout;
    
    @Value("${ai.consumer.memory.limit:512}")
    private int consumerMemoryLimit;
    
    // Business AI Configuration
    @Value("${ai.business.model.path:models/business}")
    private String businessModelPath;
    
    @Value("${ai.business.max.request.size:2097152}")
    private long businessMaxRequestSize;
    
    @Value("${ai.business.processing.timeout:60000}")
    private int businessTimeout;
    
    @Value("${ai.business.memory.limit:1024}")
    private int businessMemoryLimit;
    
    @Bean
    public MarketAI marketAI() {
        MarketAI ai = new MarketAI();
        ai.setModelPath(marketModelPath);
        ai.setMaxRequestSize(marketMaxRequestSize);
        ai.setTimeout(marketTimeout);
        ai.setMemoryLimit(marketMemoryLimit);
        return ai;
    }
    
    @Bean
    public InsuranceAI insuranceAI() {
        InsuranceAI ai = new InsuranceAI();
        ai.setModelPath(insuranceModelPath);
        ai.setMaxRequestSize(insuranceMaxRequestSize);
        ai.setTimeout(insuranceTimeout);
        ai.setMemoryLimit(insuranceMemoryLimit);
        return ai;
    }
    
    @Bean
    public ContractAI contractAI() {
        ContractAI ai = new ContractAI();
        ai.setModelPath(contractModelPath);
        ai.setMaxRequestSize(contractMaxRequestSize);
        ai.setTimeout(contractTimeout);
        ai.setMemoryLimit(contractMemoryLimit);
        return ai;
    }
    
    @Bean
    public ConsumerAI consumerAI() {
        ConsumerAI ai = new ConsumerAI();
        ai.setModelPath(consumerModelPath);
        ai.setMaxRequestSize(consumerMaxRequestSize);
        ai.setTimeout(consumerTimeout);
        ai.setMemoryLimit(consumerMemoryLimit);
        return ai;
    }
    
    @Bean
    public BusinessAI businessAI() {
        BusinessAI ai = new BusinessAI();
        ai.setModelPath(businessModelPath);
        ai.setMaxRequestSize(businessMaxRequestSize);
        ai.setTimeout(businessTimeout);
        ai.setMemoryLimit(businessMemoryLimit);
        return ai;
    }
    
    @Bean
    public void initializeAIComponents() {
        // Initialize AI models
        marketAI().initialize();
        insuranceAI().initialize();
        contractAI().initialize();
        consumerAI().initialize();
        businessAI().initialize();
    }
}
