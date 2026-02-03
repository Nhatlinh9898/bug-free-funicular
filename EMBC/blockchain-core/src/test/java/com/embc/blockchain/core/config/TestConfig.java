package com.embc.blockchain.core.config;

import com.embc.blockchain.core.service.BlockchainService;
import com.embc.blockchain.monitoring.MonitoringService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;

@Profile("test")
@Configuration
public class TestConfig {
    
    @Bean
    @Primary
    public BlockchainService blockchainService() {
        return new BlockchainService();
    }
    
    @Bean
    @Primary
    public MonitoringService monitoringService() {
        return new MonitoringService();
    }
}
