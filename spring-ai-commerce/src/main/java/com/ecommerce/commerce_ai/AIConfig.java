package com.ecommerce.commerce_ai;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AIConfig {
    
    @Bean
    public MarketAI marketAI() {
        return new MarketAI();
    }
    
    @Bean
    public InsuranceAI insuranceAI() {
        return new InsuranceAI();
    }
    
    @Bean
    public ContractAI contractAI() {
        return new ContractAI();
    }
    
    @Bean
    public ConsumerAI consumerAI() {
        return new ConsumerAI();
    }
    
    @Bean
    public BusinessAI businessAI() {
        return new BusinessAI();
    }
    
    @Bean
    public AIUtil aiUtil(MarketAI marketAI, InsuranceAI insuranceAI,
                        ContractAI contractAI, ConsumerAI consumerAI,
                        BusinessAI businessAI) {
        return new AIUtil(marketAI, insuranceAI, contractAI, consumerAI, businessAI);
    }
}
